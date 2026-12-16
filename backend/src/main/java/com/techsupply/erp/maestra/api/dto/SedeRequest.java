package com.techsupply.erp.maestra.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SedeRequest(
        @NotBlank @Size(max = 120) String nombre,
        @NotBlank @Pattern(regexp = "ADMINISTRATIVA|ALMACEN|COMERCIAL", message = "tipo debe ser ADMINISTRATIVA, ALMACEN o COMERCIAL") String tipo,
        @NotBlank String direccion
) {}
