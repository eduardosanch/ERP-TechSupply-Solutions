package com.techsupply.erp.compras.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record DetalleRecepcionRequest(
        @NotNull UUID detalleOrdenCompraId,
        @NotNull @Min(0) Integer cantidadAceptada,
        @NotNull @Min(0) Integer cantidadRechazada,
        @NotNull @DecimalMin("0.00") @Digits(integer = 12, fraction = 2) BigDecimal precioVerificado
) {}
