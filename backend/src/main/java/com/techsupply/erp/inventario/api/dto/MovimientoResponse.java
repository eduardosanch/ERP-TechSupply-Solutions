package com.techsupply.erp.inventario.api.dto;

import java.time.Instant;
import java.util.UUID;

public record MovimientoResponse(
        UUID id,
        UUID stockAlmacenId,
        String tipo,
        Integer cantidad,
        String motivo,
        UUID documentoOrigenId,
        UUID usuarioId,
        Instant fechaMovimiento
) {}
