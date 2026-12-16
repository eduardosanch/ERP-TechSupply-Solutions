package com.techsupply.erp.maestra.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProveedorResponse(
        UUID id,
        String rfc,
        String razonSocial,
        String contacto,
        String telefono,
        String email,
        BigDecimal calificacion,
        Integer tiempoEntregaPromDias,
        boolean activo,
        Instant creadoEn
) {}
