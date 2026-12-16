package com.techsupply.erp.rrhh.api.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record AsistenciaResponse(
        UUID id,
        UUID empleadoId,
        LocalDate fecha,
        LocalTime horaEntrada,
        LocalTime horaSalida,
        String tipoIncidencia
) {
}
