package com.techsupply.erp.contabilidad.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record DetalleAsientoRequest(
        @NotNull UUID cuentaId,
        @NotNull @DecimalMin("0.00") BigDecimal debe,
        @NotNull @DecimalMin("0.00") BigDecimal haber,
        String descripcion
) {}
