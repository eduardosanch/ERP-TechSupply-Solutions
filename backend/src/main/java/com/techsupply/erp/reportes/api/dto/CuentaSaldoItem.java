package com.techsupply.erp.reportes.api.dto;

import java.math.BigDecimal;

public record CuentaSaldoItem(
        String codigo,
        String nombre,
        BigDecimal saldo
) {
}
