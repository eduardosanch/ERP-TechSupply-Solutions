package com.techsupply.erp.reportes.api.dto;

import java.math.BigDecimal;
import java.util.List;

public record EstadoResultadosResponse(
        List<CuentaSaldoItem> ingresos,
        List<CuentaSaldoItem> egresos,
        BigDecimal totalIngresos,
        BigDecimal totalEgresos,
        BigDecimal utilidadNeta
) {
}
