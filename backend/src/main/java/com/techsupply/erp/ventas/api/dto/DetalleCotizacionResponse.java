package com.techsupply.erp.ventas.api.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record DetalleCotizacionResponse(
        UUID id,
        UUID productoId,
        int cantidad,
        BigDecimal precioUnitario,
        BigDecimal descuento
) {}
