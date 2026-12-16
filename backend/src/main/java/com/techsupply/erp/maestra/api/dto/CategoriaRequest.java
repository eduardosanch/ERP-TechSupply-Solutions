package com.techsupply.erp.maestra.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record CategoriaRequest(
        @NotBlank @Size(max = 100) String nombre,
        UUID categoriaPadreId
) {}
