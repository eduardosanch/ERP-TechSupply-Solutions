package com.techsupply.erp.maestra.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ClienteResponse(
        UUID id,
        String rfc,
        String razonSocial,
        String email,
        String direccionEntrega,
        BigDecimal limiteCredito,
        BigDecimal saldoActual,
        BigDecimal creditoComprometido,
        Integer diasCredito,
        boolean activo,
        Instant creadoEn
) {}
