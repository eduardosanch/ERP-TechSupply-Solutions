package com.techsupply.erp.rrhh.api.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record GenerarNominaRequest(
        @NotNull LocalDate periodoInicio,
        @NotNull LocalDate periodoFin,
        LocalDate fechaPagoPrevista
) {
}
