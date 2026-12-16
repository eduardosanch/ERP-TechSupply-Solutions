package com.techsupply.erp.compras.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record OrdenCompraResponse(
        UUID id,
        String folio,
        UUID requisicionId,
        UUID proveedorId,
        UUID compradorId,
        Instant fechaEmision,
        LocalDate fechaEntregaEsperada,
        BigDecimal total,
        String estado,
        List<DetalleOrdenCompraResponse> detalles
) {}
