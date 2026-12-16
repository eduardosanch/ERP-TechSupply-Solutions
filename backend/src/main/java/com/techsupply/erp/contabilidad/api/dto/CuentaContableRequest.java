package com.techsupply.erp.contabilidad.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public record CuentaContableRequest(
        @NotBlank String codigo,
        @NotBlank String nombre,
        @NotBlank String tipo,
        @NotBlank String naturaleza,
        @Min(1) @Max(5) int nivel,
        UUID cuentaPadreId
) {}
