package com.techsupply.erp.rrhh.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PagarNominaRequest(
        @Size(max = 100) String referencia,
        @NotBlank @Size(max = 100) String idempotencyKey
) {
}
