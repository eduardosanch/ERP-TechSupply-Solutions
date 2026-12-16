package com.techsupply.erp.maestra.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record DepartamentoRequest(
        @NotNull UUID sedeId,
        @NotBlank @Size(max = 100) String nombre
) {}
