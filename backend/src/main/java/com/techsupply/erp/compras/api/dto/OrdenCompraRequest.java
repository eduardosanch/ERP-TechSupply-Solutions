package com.techsupply.erp.compras.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record OrdenCompraRequest(
        UUID requisicionId,
        @NotNull UUID proveedorId,
        @NotNull LocalDate fechaEntregaEsperada,
        @NotEmpty @Valid List<DetalleOrdenCompraRequest> detalles
) {}
