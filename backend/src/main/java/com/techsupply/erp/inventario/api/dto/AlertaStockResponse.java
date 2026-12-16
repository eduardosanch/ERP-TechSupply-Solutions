package com.techsupply.erp.inventario.api.dto;

import java.time.Instant;
import java.util.UUID;

public record AlertaStockResponse(
        UUID id,
        UUID productoId,
        UUID almacenId,
        String tipoAlerta,
        Instant fechaGeneracion,
        boolean atendida
) {}
