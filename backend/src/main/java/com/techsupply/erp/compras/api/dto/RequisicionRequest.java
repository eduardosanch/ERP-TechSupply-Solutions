package com.techsupply.erp.compras.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.List;
import java.util.UUID;

public record RequisicionRequest(
        @NotNull UUID departamentoId,
        UUID almacenId,
        @NotNull @Pattern(regexp = "MANUAL|AUTOMATICA") String origen,
        @NotBlank String justificacion,
        @NotEmpty @Valid List<DetalleRequisicionRequest> detalles
) {}
