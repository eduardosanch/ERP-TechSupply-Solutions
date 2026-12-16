package com.techsupply.erp.inventario.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ConteoRequest(
        @NotNull UUID almacenId,
        @NotNull LocalDate fechaProgramada,
        @NotEmpty @Valid List<DetalleConteoRequest> detalles
) {}
