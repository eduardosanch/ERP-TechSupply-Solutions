package com.techsupply.erp.rrhh.api.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PagoNominaResponse(
        UUID id,
        UUID nominaId,
        UUID usuarioId,
        BigDecimal monto,
        OffsetDateTime fechaPago,
        String referencia
) {
}
