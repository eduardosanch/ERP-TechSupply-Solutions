package com.techsupply.erp.contabilidad.api.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record DetalleAsientoResponse(
        UUID id,
        UUID cuentaId,
        BigDecimal debe,
        BigDecimal haber,
        String descripcion
) {}
