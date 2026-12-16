package com.techsupply.erp.rrhh.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record NominaResponse(
        UUID id,
        LocalDate periodoInicio,
        LocalDate periodoFin,
        LocalDate fechaPagoPrevista,
        LocalDate fechaPago,
        BigDecimal totalPercepciones,
        BigDecimal totalDeducciones,
        BigDecimal totalNeto,
        String estado,
        UUID generadaPorId,
        List<DetalleNominaResponse> detalles
) {
}
