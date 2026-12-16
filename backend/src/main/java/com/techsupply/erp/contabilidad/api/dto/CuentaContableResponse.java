package com.techsupply.erp.contabilidad.api.dto;

import java.util.UUID;

public record CuentaContableResponse(
        UUID id,
        String codigo,
        String nombre,
        String tipo,
        String naturaleza,
        int nivel,
        UUID cuentaPadreId,
        boolean activo
) {}
