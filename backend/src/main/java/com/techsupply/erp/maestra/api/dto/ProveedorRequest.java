package com.techsupply.erp.maestra.api.dto;

import com.techsupply.erp.shared.validation.ValidRfc;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProveedorRequest(
        @NotBlank @ValidRfc String rfc,
        @NotBlank @Size(max = 180) String razonSocial,
        @Size(max = 120) String contacto,
        @Size(max = 30) String telefono,
        @Email @Size(max = 150) String email,
        @DecimalMin("0.00") @DecimalMax("5.00") @Digits(integer = 1, fraction = 2) BigDecimal calificacion,
        @Min(0) Integer tiempoEntregaPromDias
) {}
