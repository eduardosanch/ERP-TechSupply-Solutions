package com.techsupply.erp.reportes.api.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record LibroMayorCuentaResponse(
        UUID cuentaId,
        String codigo,
        String nombre,
        String tipo,
        String naturaleza,
        BigDecimal saldoInicial,
        BigDecimal totalDebe,
        BigDecimal totalHaber,
        BigDecimal saldoFinal,
        List<LibroMayorMovimiento> movimientos
) {
}
