package com.techsupply.erp.ventas.api.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PagoClienteResponse(
        UUID id,
        UUID facturaId,
        UUID usuarioId,
        OffsetDateTime fechaPago,
        BigDecimal monto,
        String metodoPago,
        String referencia
) {}
