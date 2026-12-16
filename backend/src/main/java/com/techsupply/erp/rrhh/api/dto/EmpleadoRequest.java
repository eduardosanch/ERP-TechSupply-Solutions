package com.techsupply.erp.rrhh.api.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record EmpleadoRequest(
        @NotBlank @Size(max = 30) String numeroEmpleado,
        @NotBlank @Size(max = 160) String nombreCompleto,
        @NotNull UUID departamentoId,
        @NotNull LocalDate fechaIngreso,
        @NotNull @Min(0) Integer diasVacacionesDisponibles,
        @NotBlank @Size(max = 100) String puesto,
        @NotBlank @Size(max = 50) String tipoContrato,
        @NotNull @DecimalMin("0.01") BigDecimal salarioBase
) {
}
