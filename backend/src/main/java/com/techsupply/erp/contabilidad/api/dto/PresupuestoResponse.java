package com.techsupply.erp.contabilidad.api.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PresupuestoResponse(
        UUID id,
        UUID departamentoId,
        int anio,
        int mes,
        BigDecimal montoAsignado,
        BigDecimal montoComprometido,
        BigDecimal montoEjercido,
        BigDecimal disponible
) {}
