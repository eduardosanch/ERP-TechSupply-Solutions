package com.techsupply.erp.seguridad.service;

import com.techsupply.erp.seguridad.api.dto.LoginRequest;
import com.techsupply.erp.seguridad.api.dto.LoginResponse;
import com.techsupply.erp.seguridad.api.dto.UserInfoResponse;
import com.techsupply.erp.seguridad.domain.Permiso;
import com.techsupply.erp.seguridad.domain.Rol;
import com.techsupply.erp.seguridad.domain.Usuario;
import com.techsupply.erp.seguridad.repository.UsuarioRepository;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.exception.UnauthorizedException;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.security.AuthenticatedUser;
import com.techsupply.erp.shared.security.JwtProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final AuditLoggerPort auditLogger;
    private final AuthPort authPort;

    public AuthService(UsuarioRepository usuarioRepository,
                       PasswordEncoder passwordEncoder,
                       JwtProvider jwtProvider,
                       AuditLoggerPort auditLogger,
                       AuthPort authPort) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider = jwtProvider;
        this.auditLogger = auditLogger;
        this.authPort = authPort;
    }

    @Transactional
    public LoginResponse login(LoginRequest req, String ipOrigen) {
        Usuario u = usuarioRepository.findWithRolesAndPermisosByUsername(req.username())
                .orElse(null);

        if (u == null) {
            auditLogger.registrarEventoSeguridad(
                    null, "LOGIN_FAIL",
                    Map.of("username", req.username(), "motivo", "USUARIO_NO_EXISTE"),
                    ipOrigen
            );
            throw new UnauthorizedException("Credenciales inválidas");
        }

        if (!u.isActivo()) {
            auditLogger.registrarEventoSeguridad(
                    u.getId(), "LOGIN_FAIL",
                    Map.of("username", req.username(), "motivo", "USUARIO_INACTIVO"),
                    ipOrigen
            );
            throw new UnauthorizedException("Usuario inactivo");
        }

        if (!passwordEncoder.matches(req.password(), u.getPasswordHash())) {
            auditLogger.registrarEventoSeguridad(
                    u.getId(), "LOGIN_FAIL",
                    Map.of("username", req.username(), "motivo", "PASSWORD_INCORRECTO"),
                    ipOrigen
            );
            throw new UnauthorizedException("Credenciales inválidas");
        }

        u.setUltimoAcceso(Instant.now());
        usuarioRepository.save(u);

        auditLogger.registrarEventoSeguridad(
                u.getId(), "LOGIN_OK",
                Map.of("username", u.getUsername()),
                ipOrigen
        );

        Set<String> roles = u.getRoles().stream()
                .filter(Rol::isActivo)
                .map(Rol::getNombre)
                .collect(Collectors.toSet());

        Set<String> permisos = u.getRoles().stream()
                .filter(Rol::isActivo)
                .flatMap(r -> r.getPermisos().stream())
                .map(Permiso::getCodigo)
                .collect(Collectors.toSet());

        String token = jwtProvider.generateToken(u.getId(), u.getUsername());
        UserInfoResponse userInfo = new UserInfoResponse(
                u.getId(), u.getUsername(), u.getEmail(), u.getSedeId(), roles, permisos
        );
        return new LoginResponse(token, "Bearer", jwtProvider.getExpirationSeconds(), userInfo);
    }

    public UserInfoResponse me() {
        AuthenticatedUser current = authPort.getCurrentUser();
        return new UserInfoResponse(
                current.id(),
                current.username(),
                current.email(),
                current.sedeId(),
                current.roles(),
                current.permisos()
        );
    }
}
