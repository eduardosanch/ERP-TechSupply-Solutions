package com.techsupply.erp.rrhh.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record HistorialLaboralResponse(
        UUID id,
        UUID empleadoId,
        UUID departamentoId,
        String puesto,
        String tipoContrato,
        BigDecimal salarioBase,
        LocalDate fechaInicioVigencia,
        LocalDate fechaFinVigencia
) {
}
