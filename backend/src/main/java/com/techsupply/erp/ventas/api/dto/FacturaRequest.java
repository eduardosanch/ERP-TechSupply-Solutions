package com.techsupply.erp.ventas.api.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record FacturaRequest(
        @NotNull UUID ordenVentaId
) {}
