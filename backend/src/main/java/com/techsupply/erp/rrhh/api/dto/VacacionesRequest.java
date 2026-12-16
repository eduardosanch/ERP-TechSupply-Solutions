package com.techsupply.erp.rrhh.api.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

public record VacacionesRequest(
        @NotNull UUID empleadoId,
        @NotNull LocalDate fechaInicio,
        @NotNull LocalDate fechaFin
) {
}
