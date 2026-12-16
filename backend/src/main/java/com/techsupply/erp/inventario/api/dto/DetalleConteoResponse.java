package com.techsupply.erp.inventario.api.dto;

import java.util.UUID;

public record DetalleConteoResponse(
        UUID id,
        UUID productoId,
        Integer stockTeorico,
        Integer stockFisico,
        Integer diferencia
) {}
