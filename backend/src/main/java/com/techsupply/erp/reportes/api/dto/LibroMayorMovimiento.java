package com.techsupply.erp.reportes.api.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record LibroMayorMovimiento(
        UUID asientoId,
        String numeroPoliza,
        OffsetDateTime fecha,
        String concepto,
        BigDecimal debe,
        BigDecimal haber,
        BigDecimal saldoAcumulado
) {
}
