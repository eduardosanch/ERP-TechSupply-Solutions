package com.techsupply.erp.shared.security;

import java.util.Set;
import java.util.UUID;

public record AuthenticatedUser(
        UUID id,
        String username,
        String email,
        UUID empleadoId,
        UUID clienteId,
        UUID sedeId,
        Set<String> roles,
        Set<String> permisos
) {
    public boolean hasRole(String rol) {
        return roles != null && roles.contains(rol);
    }

    public boolean hasPermission(String permiso) {
        return permisos != null && permisos.contains(permiso);
    }
}
