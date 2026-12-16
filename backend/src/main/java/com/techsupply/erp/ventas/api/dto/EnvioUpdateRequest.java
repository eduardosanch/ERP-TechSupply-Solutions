package com.techsupply.erp.ventas.api.dto;

import jakarta.validation.constraints.NotBlank;

public record EnvioUpdateRequest(
        String numeroGuia,
        @NotBlank String estatus
) {}
