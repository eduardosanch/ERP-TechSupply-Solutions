package com.techsupply.erp.compras.api.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RecepcionResponse(
        UUID id,
        String folio,
        UUID ordenCompraId,
        UUID almacenId,
        UUID usuarioId,
        String idempotencyKey,
        String estadoCalidad,
        String observaciones,
        Instant fechaRecepcion,
        List<DetalleRecepcionResponse> detalles
) {}
