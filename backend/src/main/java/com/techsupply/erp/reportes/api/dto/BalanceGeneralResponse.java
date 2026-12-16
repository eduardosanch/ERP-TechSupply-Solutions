package com.techsupply.erp.reportes.api.dto;

import java.math.BigDecimal;
import java.util.List;

public record BalanceGeneralResponse(
        List<CuentaSaldoItem> activos,
        List<CuentaSaldoItem> pasivos,
        List<CuentaSaldoItem> capital,
        BigDecimal utilidadPeriodo,
        BigDecimal totalActivos,
        BigDecimal totalPasivos,
        BigDecimal totalCapital,
        boolean cuadrado
) {
}
