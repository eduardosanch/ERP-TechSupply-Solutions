package com.techsupply.erp.contabilidad.api.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record AsientoContableResponse(
        UUID id,
        String numeroPoliza,
        UUID periodoId,
        UUID documentoOrigenId,
        UUID usuarioId,
        OffsetDateTime fecha,
        String concepto,
        boolean esAutomatico,
        List<DetalleAsientoResponse> detalles
) {}
