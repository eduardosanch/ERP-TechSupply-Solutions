package com.techsupply.erp.contabilidad.api.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PagoProveedorResponse(
        UUID id,
        UUID cuentaPorPagarId,
        UUID usuarioId,
        BigDecimal monto,
        String metodoPago,
        String referencia,
        OffsetDateTime fechaPago
) {}
