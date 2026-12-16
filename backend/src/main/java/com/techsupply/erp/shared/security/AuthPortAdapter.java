package com.techsupply.erp.shared.security;

import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.exception.ForbiddenException;
import com.techsupply.erp.shared.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Map;
import java.util.UUID;

@Component
public class AuthPortAdapter implements AuthPort {

    private final AuditLoggerPort auditLogger;

    public AuthPortAdapter(AuditLoggerPort auditLogger) {
        this.auditLogger = auditLogger;
    }

    @Override
    public AuthenticatedUser getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new UnauthorizedException("No hay sesión autenticada");
        }
        return user;
    }

    @Override
    public void requirePermission(String permiso) {
        AuthenticatedUser user = getCurrentUser();
        if (!user.hasPermission(permiso)) {
            auditLogger.registrarEventoSeguridad(
                    user.id(),
                    "ACCESS_DENIED",
                    Map.of("permisoRequerido", permiso, "username", user.username()),
                    resolveClientIp()
            );
            throw new ForbiddenException("Permiso insuficiente: " + permiso);
        }
    }

    @Override
    public void requireClienteAccess(UUID clienteId) {
        AuthenticatedUser user = getCurrentUser();
        if (user.hasRole("ADMIN") || user.hasRole("VENTAS")) {
            return;
        }
        if (user.clienteId() == null || !user.clienteId().equals(clienteId)) {
            auditLogger.registrarEventoSeguridad(
                    user.id(),
                    "ACCESS_DENIED",
                    Map.of("recurso", "CLIENTE", "clienteIdSolicitado", String.valueOf(clienteId)),
                    resolveClientIp()
            );
            throw new ForbiddenException("No tienes acceso a los datos de este cliente");
        }
    }

    @Override
    public void requireEmpleadoAccess(UUID empleadoId) {
        AuthenticatedUser user = getCurrentUser();
        if (user.hasRole("ADMIN") || user.hasRole("RRHH")) {
            return;
        }
        if (user.empleadoId() == null || !user.empleadoId().equals(empleadoId)) {
            auditLogger.registrarEventoSeguridad(
                    user.id(),
                    "ACCESS_DENIED",
                    Map.of("recurso", "EMPLEADO", "empleadoIdSolicitado", String.valueOf(empleadoId)),
                    resolveClientIp()
            );
            throw new ForbiddenException("No tienes acceso a los datos de este empleado");
        }
    }

    @Override
    public void requireSedeAccess(UUID sedeId) {
        AuthenticatedUser user = getCurrentUser();
        if (user.hasRole("ADMIN") || user.hasRole("DIRECCION")) {
            return;
        }
        if (user.sedeId() == null || !user.sedeId().equals(sedeId)) {
            auditLogger.registrarEventoSeguridad(
                    user.id(),
                    "ACCESS_DENIED",
                    Map.of("recurso", "SEDE", "sedeIdSolicitada", String.valueOf(sedeId)),
                    resolveClientIp()
            );
            throw new ForbiddenException("No tienes acceso a esta sede");
        }
    }

    private String resolveClientIp() {
        var attrs = RequestContextHolder.getRequestAttributes();
        if (attrs instanceof ServletRequestAttributes servletAttrs) {
            HttpServletRequest req = servletAttrs.getRequest();
            String forwarded = req.getHeader("X-Forwarded-For");
            return (forwarded != null && !forwarded.isBlank()) ? forwarded.split(",")[0].trim() : req.getRemoteAddr();
        }
        return "unknown";
    }
}
