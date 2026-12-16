package com.techsupply.erp.contabilidad.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public record AsientoContableRequest(
        @NotNull UUID periodoId,
        @NotBlank String concepto,
        UUID documentoOrigenId,
        @NotEmpty @Valid List<DetalleAsientoRequest> detalles
) {}
