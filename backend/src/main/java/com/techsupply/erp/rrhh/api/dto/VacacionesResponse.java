package com.techsupply.erp.rrhh.api.dto;

import java.time.LocalDate;
import java.util.UUID;

public record VacacionesResponse(
        UUID id,
        UUID empleadoId,
        UUID aprobadorId,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        Integer diasSolicitados,
        String estado
) {
}
