package com.techsupply.erp.maestra.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record RutaEntregaRequest(
        @NotNull UUID almacenId,
        @NotBlank @Size(max = 120) String nombre,
        @NotBlank @Size(max = 100) String zona,
        @NotNull @Min(1) Integer tiempoEstimadoHrs
) {}
