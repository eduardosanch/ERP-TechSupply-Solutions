package com.techsupply.erp.ventas.api.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record OrdenVentaResponse(
        UUID id,
        String folio,
        UUID cotizacionId,
        UUID clienteId,
        UUID almacenId,
        UUID vendedorId,
        String canal,
        OffsetDateTime fecha,
        BigDecimal subtotal,
        BigDecimal impuestosIva,
        BigDecimal descuentoTotal,
        BigDecimal comisionVendedor,
        BigDecimal total,
        String estado,
        String condicionPago,
        List<DetalleOrdenVentaResponse> detalles
) {}
