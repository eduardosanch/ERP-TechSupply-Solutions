package com.techsupply.erp.inventario.api.dto;

import java.time.Instant;
import java.util.UUID;

public record StockResponse(
        UUID id,
        UUID productoId,
        UUID almacenId,
        Integer cantidadFisica,
        Integer cantidadReservada,
        Integer disponible,
        Instant ultimaActualizacion
) {}
