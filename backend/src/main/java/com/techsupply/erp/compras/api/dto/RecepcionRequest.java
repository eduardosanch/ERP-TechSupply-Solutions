package com.techsupply.erp.compras.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record RecepcionRequest(
        @NotNull UUID ordenCompraId,
        @NotNull UUID almacenId,
        @NotBlank @Size(max = 100) String idempotencyKey,
        String observaciones,
        @NotEmpty @Valid List<DetalleRecepcionRequest> detalles
) {}
