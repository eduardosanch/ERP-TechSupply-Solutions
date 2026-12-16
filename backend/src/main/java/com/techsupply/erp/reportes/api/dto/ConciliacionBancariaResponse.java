package com.techsupply.erp.reportes.api.dto;

import java.math.BigDecimal;

public record ConciliacionBancariaResponse(
        String tipoConciliacion,
        BigDecimal saldoContableBancos,
        BigDecimal totalCobrosClientes,
        BigDecimal totalPagosProveedores,
        BigDecimal totalPagosNomina,
        BigDecimal flujoNetoTesorerias,
        BigDecimal saldoEstadoCuentaExterno,
        BigDecimal diferenciaInterna,
        BigDecimal diferenciaExterna,
        boolean conciliado
) {
}
