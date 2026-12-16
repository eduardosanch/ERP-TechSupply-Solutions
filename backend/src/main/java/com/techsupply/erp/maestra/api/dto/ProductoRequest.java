package com.techsupply.erp.maestra.api.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

public record ProductoRequest(
        @NotNull UUID categoriaId,
        @NotNull UUID proveedorId,
        @NotBlank @Size(max = 60) String sku,
        @Size(max = 80) String codigoBarras,
        @NotBlank @Size(max = 180) String nombre,
        @NotNull @DecimalMin("0.00") @Digits(integer = 12, fraction = 2) BigDecimal precioCompraBase,
        @NotNull @DecimalMin("0.00") @Digits(integer = 12, fraction = 2) BigDecimal precioVenta,
        @NotNull @Min(0) Integer stockMinimo,
        @NotNull @Min(1) Integer diasObsolescencia
) {}
