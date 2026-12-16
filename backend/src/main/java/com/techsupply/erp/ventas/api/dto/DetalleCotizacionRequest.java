package com.techsupply.erp.ventas.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record DetalleCotizacionRequest(
        @NotNull UUID productoId,
        @Min(1) int cantidad,
        @DecimalMin("0.00") BigDecimal descuento
) {}
