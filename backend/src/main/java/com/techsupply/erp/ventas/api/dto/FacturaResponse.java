package com.techsupply.erp.ventas.api.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record FacturaResponse(
        UUID id,
        String folioInterno,
        UUID ordenVentaId,
        UUID clienteId,
        OffsetDateTime fechaEmision,
        BigDecimal subtotal,
        BigDecimal iva,
        BigDecimal total,
        String estadoPago
) {}
