package com.techsupply.erp.inventario.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ClasificacionAbcResponse(
        UUID id,
        UUID productoId,
        String categoriaAbc,
        BigDecimal valorConsumoAnual,
        BigDecimal indiceRotacion,
        Instant actualizadoEn
) {}
