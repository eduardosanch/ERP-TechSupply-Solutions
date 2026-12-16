package com.techsupply.erp.contabilidad.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record PresupuestoRequest(
        @NotNull UUID departamentoId,
        @Min(2020) int anio,
        @Min(1) @Max(12) int mes,
        @NotNull @DecimalMin("0.00") BigDecimal montoAsignado
) {}
