package com.techsupply.erp.compras.api.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record DetalleRecepcionResponse(
        UUID id,
        UUID detalleOrdenCompraId,
        Integer cantidadRecibida,
        Integer cantidadAceptada,
        Integer cantidadRechazada,
        BigDecimal precioVerificado,
        String estadoCalidad
) {}
