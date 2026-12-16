package com.techsupply.erp.seguridad.api.dto;

import java.util.Set;
import java.util.UUID;

public record RolResponse(
        UUID id,
        String nombre,
        String descripcion,
        boolean activo,
        Set<String> permisos
) {}
