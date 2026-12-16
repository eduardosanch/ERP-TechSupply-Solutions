package com.techsupply.erp.seguridad.service;

import com.techsupply.erp.seguridad.api.dto.PermisoResponse;
import com.techsupply.erp.seguridad.api.dto.RolResponse;
import com.techsupply.erp.seguridad.api.dto.UpdateRolPermisosRequest;
import com.techsupply.erp.seguridad.domain.Permiso;
import com.techsupply.erp.seguridad.domain.Rol;
import com.techsupply.erp.seguridad.repository.PermisoRepository;
import com.techsupply.erp.seguridad.repository.RolRepository;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.exception.ForbiddenException;
import com.techsupply.erp.shared.exception.ResourceNotFoundException;
import com.techsupply.erp.shared.security.AuthPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RolService {

    private final RolRepository rolRepository;
    private final PermisoRepository permisoRepository;
    private final AuthPort authPort;
    private final AuditLoggerPort auditLogger;

    public RolService(RolRepository rolRepository,
                      PermisoRepository permisoRepository,
                      AuthPort authPort,
                      AuditLoggerPort auditLogger) {
        this.rolRepository = rolRepository;
        this.permisoRepository = permisoRepository;
        this.authPort = authPort;
        this.auditLogger = auditLogger;
    }

    @Transactional(readOnly = true)
    public List<RolResponse> listarRoles() {
        authPort.requirePermission("SEGURIDAD:ROL:READ");
        return rolRepository.findAllByOrderByNombreAsc().stream()
                .map(this::toRolResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PermisoResponse> listarPermisos() {
        authPort.requirePermission("SEGURIDAD:ROL:READ");
        return permisoRepository.findAllByOrderByModuloAscRecursoAscAccionAsc().stream()
                .map(p -> new PermisoResponse(p.getId(), p.getModulo(), p.getRecurso(), p.getAccion(), p.getCodigo()))
                .toList();
    }

    @Transactional
    public RolResponse actualizarPermisos(UUID rolId, UpdateRolPermisosRequest req, String ip) {
        authPort.requirePermission("SEGURIDAD:ROL:UPDATE");

        Rol rol = rolRepository.findWithPermisosById(rolId)
                .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado: " + rolId));

        Set<Permiso> nuevosPermisos = new HashSet<>(permisoRepository.findAllById(req.permisosIds()));
        if (nuevosPermisos.size() != req.permisosIds().size()) {
            throw new BusinessException("Uno o más permisosIds no existen");
        }

        boolean esRolAdmin = "ADMIN".equals(rol.getNombre());
        boolean incluyePermisosSeguridad = nuevosPermisos.stream()
                .anyMatch(p -> "SEGURIDAD".equals(p.getModulo()) || p.getCodigo().startsWith("SEGURIDAD:"));
        boolean tienePermisosSeguridadPrevios = rol.getPermisos().stream()
                .anyMatch(p -> "SEGURIDAD".equals(p.getModulo()) || p.getCodigo().startsWith("SEGURIDAD:"));

        if ((esRolAdmin || incluyePermisosSeguridad || tienePermisosSeguridadPrevios)
                && !authPort.getCurrentUser().roles().contains("ADMIN")) {
            auditLogger.registrar(
                    authPort.getCurrentUser().id(),
                    "ROL",
                    rol.getId(),
                    "ACCESS_DENIED",
                    null,
                    Map.of("rol", rol.getNombre(), "motivo", "Intento de modificar rol o permisos de seguridad sin rol ADMIN"),
                    ip
            );
            throw new ForbiddenException("Solo un administrador puede modificar el rol ADMIN o permisos de seguridad");
        }

        Set<String> nuevosCodigos = nuevosPermisos.stream().map(Permiso::getCodigo).collect(Collectors.toSet());
        if (esRolAdmin && (!nuevosCodigos.contains("SEGURIDAD:ROL:UPDATE") || !nuevosCodigos.contains("SEGURIDAD:USUARIO:UPDATE"))) {
            throw new BusinessException("No se pueden retirar los permisos críticos de administración al rol ADMIN");
        }

        Set<String> anteriores = rol.getPermisos().stream().map(Permiso::getCodigo).collect(Collectors.toSet());
        rol.setPermisos(nuevosPermisos);
        Rol saved = rolRepository.save(rol);

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "ROL",
                saved.getId(),
                "UPDATE_PERMISOS",
                Map.of("permisos", anteriores),
                Map.of("permisos", nuevosCodigos),
                ip
        );
        return toRolResponse(saved);
    }

    private RolResponse toRolResponse(Rol r) {
        Set<String> codigos = r.getPermisos().stream()
                .map(Permiso::getCodigo)
                .collect(Collectors.toSet());
        return new RolResponse(r.getId(), r.getNombre(), r.getDescripcion(), r.isActivo(), codigos);
    }
}
