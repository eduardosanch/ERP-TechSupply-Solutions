package com.techsupply.erp.ventas.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record DetalleOrdenVentaRequest(
        @NotNull UUID productoId,
        @Min(1) int cantidad
) {}
