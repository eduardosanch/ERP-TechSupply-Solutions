package com.techsupply.erp.contabilidad.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record PagoProveedorRequest(
        @NotNull UUID cuentaPorPagarId,
        @NotNull @DecimalMin("0.01") BigDecimal monto,
        @NotBlank String metodoPago,
        String referencia,
        @NotBlank String idempotencyKey
) {}
