package com.techsupply.erp.seguridad.api.dto;

import java.util.UUID;

public record PermisoResponse(
        UUID id,
        String modulo,
        String recurso,
        String accion,
        String codigo
) {}
