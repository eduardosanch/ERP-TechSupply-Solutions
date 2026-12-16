package com.techsupply.erp.contabilidad.api.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record BalanzaLineaResponse(
        UUID cuentaId,
        String codigo,
        String nombre,
        String tipo,
        String naturaleza,
        BigDecimal totalDebe,
        BigDecimal totalHaber,
        BigDecimal saldo
) {}
