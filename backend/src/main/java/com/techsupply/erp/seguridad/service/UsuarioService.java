package com.techsupply.erp.seguridad.service;

import com.techsupply.erp.seguridad.api.dto.CreateUsuarioRequest;
import com.techsupply.erp.seguridad.api.dto.UpdateUsuarioRequest;
import com.techsupply.erp.seguridad.api.dto.UsuarioResponse;
import com.techsupply.erp.seguridad.domain.Rol;
import com.techsupply.erp.seguridad.domain.Usuario;
import com.techsupply.erp.seguridad.repository.RolRepository;
import com.techsupply.erp.seguridad.repository.UsuarioRepository;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.exception.ForbiddenException;
import com.techsupply.erp.shared.exception.ResourceNotFoundException;
import com.techsupply.erp.shared.security.AuthPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthPort authPort;
    private final AuditLoggerPort auditLogger;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          RolRepository rolRepository,
                          PasswordEncoder passwordEncoder,
                          AuthPort authPort,
                          AuditLoggerPort auditLogger) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.authPort = authPort;
        this.auditLogger = auditLogger;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        authPort.requirePermission("SEGURIDAD:USUARIO:READ");
        return usuarioRepository.findAllByOrderByCreadoEnDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public UsuarioResponse crear(CreateUsuarioRequest req, String ip) {
        authPort.requirePermission("SEGURIDAD:USUARIO:CREATE");

        String usernameNorm = req.username().trim();
        String emailNorm = req.email().trim().toLowerCase();

        if (usuarioRepository.existsByUsername(usernameNorm)) {
            throw new BusinessException("El username ya está en uso: " + usernameNorm);
        }
        if (usuarioRepository.existsByEmail(emailNorm)) {
            throw new BusinessException("El email ya está en uso: " + emailNorm);
        }

        Set<Rol> roles = new HashSet<>(rolRepository.findAllById(req.rolesIds()));
        if (roles.size() != req.rolesIds().size()) {
            throw new BusinessException("Uno o más rolesId no existen");
        }
        validarAsignacionRolesPrivilegiados(roles, ip);

        Usuario u = new Usuario();
        u.setUsername(usernameNorm);
        u.setEmail(emailNorm);
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        u.setSedeId(req.sedeId());
        u.setRoles(roles);

        Usuario saved = usuarioRepository.save(u);
        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "USUARIO",
                saved.getId(),
                "CREATE",
                null,
                Map.of(
                        "username", saved.getUsername(),
                        "email", saved.getEmail(),
                        "roles", roles.stream().map(Rol::getNombre).toList()
                ),
                ip
        );
        return toResponse(saved);
    }

    @Transactional
    public UsuarioResponse actualizar(UUID id, UpdateUsuarioRequest req, String ip) {
        authPort.requirePermission("SEGURIDAD:USUARIO:UPDATE");

        Usuario u = usuarioRepository.findWithRolesAndPermisosById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + id));

        validarProteccionCuentaAdmin(u, ip);

        Set<Rol> roles = new HashSet<>(rolRepository.findAllById(req.rolesIds()));
        if (roles.size() != req.rolesIds().size()) {
            throw new BusinessException("Uno o más rolesId no existen");
        }
        validarAsignacionRolesPrivilegiados(roles, ip);

        boolean eraAdminActivo = u.isActivo() && u.getRoles().stream().anyMatch(r -> "ADMIN".equals(r.getNombre()));
        boolean seguiraAdminActivo = req.activo() && roles.stream().anyMatch(r -> "ADMIN".equals(r.getNombre()));
        if (eraAdminActivo && !seguiraAdminActivo && usuarioRepository.countActiveAdmins() <= 1) {
            throw new BusinessException("No se puede desactivar ni quitar el rol ADMIN al último administrador activo");
        }

        Map<String, Object> anterior = Map.of(
                "email", u.getEmail(),
                "activo", u.isActivo(),
                "roles", u.getRoles().stream().map(Rol::getNombre).toList()
        );

        u.setEmail(req.email().trim().toLowerCase());
        u.setSedeId(req.sedeId());
        u.setActivo(req.activo());
        u.setRoles(roles);

        Usuario saved = usuarioRepository.save(u);
        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "USUARIO",
                saved.getId(),
                "UPDATE",
                anterior,
                Map.of(
                        "email", saved.getEmail(),
                        "activo", saved.isActivo(),
                        "roles", roles.stream().map(Rol::getNombre).toList()
                ),
                ip
        );
        return toResponse(saved);
    }

    @Transactional
    public void desactivar(UUID id, String ip) {
        authPort.requirePermission("SEGURIDAD:USUARIO:DELETE");

        Usuario u = usuarioRepository.findWithRolesAndPermisosById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + id));

        if (u.getId().equals(authPort.getCurrentUser().id())) {
            throw new BusinessException("No puedes desactivar tu propio usuario");
        }

        validarProteccionCuentaAdmin(u, ip);

        boolean esAdminActivo = u.isActivo() && u.getRoles().stream().anyMatch(r -> "ADMIN".equals(r.getNombre()));
        if (esAdminActivo && usuarioRepository.countActiveAdmins() <= 1) {
            throw new BusinessException("No se puede desactivar al último administrador activo");
        }

        boolean estadoAnterior = u.isActivo();
        u.setActivo(false);
        usuarioRepository.save(u);

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "USUARIO",
                u.getId(),
                "DEACTIVATE",
                Map.of("activo", estadoAnterior),
                Map.of("activo", false),
                ip
        );
    }

    private void validarProteccionCuentaAdmin(Usuario u, String ip) {
        boolean esCuentaAdmin = u.getRoles().stream().anyMatch(r -> "ADMIN".equals(r.getNombre()));
        if (esCuentaAdmin && !authPort.getCurrentUser().hasRole("ADMIN")) {
            auditLogger.registrarEventoSeguridad(
                    authPort.getCurrentUser().id(),
                    "ACCESS_DENIED",
                    Map.of("motivo", "MODIFICACION_CUENTA_ADMIN_NO_AUTORIZADA", "targetUserId", u.getId().toString()),
                    ip
            );
            throw new ForbiddenException("Solo un ADMIN puede modificar o desactivar cuentas administrativas");
        }
    }

    private void validarAsignacionRolesPrivilegiados(Set<Rol> roles, String ip) {
        boolean incluyeAdmin = roles.stream().anyMatch(r -> "ADMIN".equals(r.getNombre()));
        if (incluyeAdmin && !authPort.getCurrentUser().hasRole("ADMIN")) {
            auditLogger.registrarEventoSeguridad(
                    authPort.getCurrentUser().id(),
                    "ACCESS_DENIED",
                    Map.of("motivo", "ASIGNACION_ROL_ADMIN_NO_AUTORIZADA"),
                    ip
            );
            throw new ForbiddenException("Solo un ADMIN puede asignar el rol ADMIN");
        }
    }

    private UsuarioResponse toResponse(Usuario u) {
        Set<String> roleNames = u.getRoles().stream()
                .map(Rol::getNombre)
                .collect(Collectors.toSet());
        return new UsuarioResponse(
                u.getId(),
                u.getUsername(),
                u.getEmail(),
                u.getSedeId(),
                u.isActivo(),
                u.getUltimoAcceso(),
                u.getCreadoEn(),
                roleNames
        );
    }
}
