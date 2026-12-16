package com.techsupply.erp.rrhh.api.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record DetalleNominaResponse(
        UUID id,
        UUID nominaId,
        UUID empleadoId,
        UUID departamentoId,
        BigDecimal sueldoBruto,
        BigDecimal deducciones,
        BigDecimal netoAPagar
) {
}
