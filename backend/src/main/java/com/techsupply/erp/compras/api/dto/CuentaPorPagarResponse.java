package com.techsupply.erp.compras.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CuentaPorPagarResponse(
        UUID id,
        UUID recepcionId,
        UUID proveedorId,
        BigDecimal monto,
        BigDecimal saldoPendiente,
        LocalDate fechaVencimiento,
        String estado
) {}
