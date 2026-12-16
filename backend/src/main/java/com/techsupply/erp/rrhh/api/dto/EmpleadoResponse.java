package com.techsupply.erp.rrhh.api.dto;

import java.time.LocalDate;
import java.util.UUID;

public record EmpleadoResponse(
        UUID id,
        String numeroEmpleado,
        String nombreCompleto,
        UUID sedeId,
        UUID departamentoId,
        LocalDate fechaIngreso,
        Integer diasVacacionesDisponibles,
        boolean activo,
        HistorialLaboralResponse historialVigente
) {
}
