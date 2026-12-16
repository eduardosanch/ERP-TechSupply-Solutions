package com.techsupply.erp.ventas.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record PagoClienteRequest(
        @NotNull UUID facturaId,
        @NotNull @DecimalMin("0.01") BigDecimal monto,
        @NotBlank String metodoPago,
        String referencia,
        @NotBlank String idempotencyKey
) {}
