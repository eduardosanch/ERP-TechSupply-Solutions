package com.techsupply.erp.compras.api.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record DetalleOrdenCompraResponse(
        UUID id,
        UUID productoId,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal
) {}
