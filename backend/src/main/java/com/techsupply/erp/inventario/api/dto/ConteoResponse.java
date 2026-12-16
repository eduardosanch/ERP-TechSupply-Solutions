package com.techsupply.erp.inventario.api.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ConteoResponse(
        UUID id,
        UUID almacenId,
        UUID usuarioId,
        LocalDate fechaProgramada,
        String estado,
        Instant creadoEn,
        List<DetalleConteoResponse> detalles
) {}
