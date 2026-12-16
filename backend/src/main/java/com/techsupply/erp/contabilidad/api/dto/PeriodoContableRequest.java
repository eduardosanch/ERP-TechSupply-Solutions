package com.techsupply.erp.contabilidad.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record PeriodoContableRequest(
        @Min(2020) int anio,
        @Min(1) @Max(12) int mes
) {}
