package com.techsupply.erp.maestra.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProductoResponse(
        UUID id,
        UUID categoriaId,
        UUID proveedorId,
        String sku,
        String codigoBarras,
        String nombre,
        BigDecimal precioCompraBase,
        BigDecimal precioVenta,
        Integer stockMinimo,
        Integer diasObsolescencia,
        boolean activo,
        Instant creadoEn
) {}
