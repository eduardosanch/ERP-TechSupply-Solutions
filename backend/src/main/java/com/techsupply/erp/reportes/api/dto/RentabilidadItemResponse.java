package com.techsupply.erp.reportes.api.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record RentabilidadItemResponse(
        UUID id,
        String clave,
        String nombre,
        long volumen,
        BigDecimal ingresos,
        BigDecimal costo,
        BigDecimal utilidadBruta,
        BigDecimal margenPorcentaje
) {
}
