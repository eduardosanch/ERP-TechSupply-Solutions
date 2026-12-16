package com.techsupply.erp.compras.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record DetalleRequisicionRequest(
        @NotNull UUID productoId,
        @NotNull @Min(1) Integer cantidadSolicitada
) {}
