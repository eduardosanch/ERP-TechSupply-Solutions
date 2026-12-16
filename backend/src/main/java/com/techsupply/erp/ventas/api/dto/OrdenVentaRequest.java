package com.techsupply.erp.ventas.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record OrdenVentaRequest(
        UUID cotizacionId,
        @NotNull UUID clienteId,
        @NotNull UUID almacenId,
        @NotBlank String canal,
        @NotBlank String condicionPago,
        @DecimalMin("0.00") BigDecimal descuentoTotal,
        @NotBlank String idempotencyKey,
        @NotEmpty @Valid List<DetalleOrdenVentaRequest> detalles
) {}
