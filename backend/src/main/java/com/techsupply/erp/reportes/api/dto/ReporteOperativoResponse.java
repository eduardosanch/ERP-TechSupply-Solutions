package com.techsupply.erp.reportes.api.dto;

public record ReporteOperativoResponse(
        long totalRequisiciones,
        long totalOrdenesCompra,
        long totalRecepciones,
        long totalOrdenesVenta,
        long totalFacturas,
        long totalEmpleadosActivos,
        long totalNominasPagadas
) {
}
