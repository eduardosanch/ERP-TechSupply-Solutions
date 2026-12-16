package com.techsupply.erp.reportes.api.dto;

import java.math.BigDecimal;

public record DashboardKpiResponse(
        BigDecimal ventasTotales,
        BigDecimal comprasTotales,
        BigDecimal valorInventario,
        BigDecimal cxcPendiente,
        BigDecimal cxpPendiente,
        BigDecimal nominaPagada,
        long ordenesVentaActivas,
        long ordenesCompraActivas
) {
}
