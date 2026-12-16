package com.techsupply.erp.maestra.api.dto;

import com.techsupply.erp.shared.validation.ValidRfc;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ClienteRequest(
        @NotBlank @ValidRfc String rfc,
        @NotBlank @Size(max = 180) String razonSocial,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank String direccionEntrega,
        @NotNull @DecimalMin("0.00") @Digits(integer = 12, fraction = 2) BigDecimal limiteCredito,
        @NotNull @Min(0) Integer diasCredito
) {}
