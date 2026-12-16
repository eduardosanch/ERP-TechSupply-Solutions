package com.techsupply.erp.inventario.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record DetalleConteoRequest(
        @NotNull UUID productoId,
        @NotNull @Min(0) Integer stockFisico
) {}
