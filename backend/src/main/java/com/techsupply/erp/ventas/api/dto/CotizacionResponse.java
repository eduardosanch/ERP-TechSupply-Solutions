package com.techsupply.erp.ventas.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record CotizacionResponse(
        UUID id,
        String folio,
        UUID clienteId,
        UUID vendedorId,
        OffsetDateTime fecha,
        LocalDate vigencia,
        BigDecimal total,
        String estado,
        List<DetalleCotizacionResponse> detalles
) {}
