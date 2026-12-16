package com.techsupply.erp.inventario.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.UUID;

public record MovimientoRequest(
        @NotNull UUID productoId,
        @NotNull UUID almacenId,
        @NotBlank @Pattern(regexp = "ENTRADA|SALIDA|AJUSTE|SALIDA_DEVOLUCION") String tipo,
        @NotNull Integer cantidad,
        @NotBlank String motivo,
        UUID documentoOrigenId
) {}
