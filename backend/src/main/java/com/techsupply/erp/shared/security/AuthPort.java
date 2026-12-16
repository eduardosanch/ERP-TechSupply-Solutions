package com.techsupply.erp.shared.security;

import java.util.UUID;

public interface AuthPort {
    AuthenticatedUser getCurrentUser();
    void requirePermission(String permiso);
    void requireClienteAccess(UUID clienteId);
    void requireEmpleadoAccess(UUID empleadoId);
    void requireSedeAccess(UUID sedeId);

    default boolean hasGlobalSedeAccess() {
        AuthenticatedUser user = getCurrentUser();
        return user.hasRole("ADMIN") || user.hasRole("DIRECCION") || user.hasRole("CONTABILIDAD") || user.hasRole("RRHH");
    }
}
