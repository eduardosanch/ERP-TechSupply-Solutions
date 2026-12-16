package com.techsupply.erp.ventas.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record RemisionRequest(
        @NotNull UUID ordenVentaId,
        UUID rutaEntregaId,
        @NotBlank String transportista,
        String numeroGuia
) {}
