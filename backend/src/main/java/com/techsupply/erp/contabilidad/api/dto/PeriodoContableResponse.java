package com.techsupply.erp.contabilidad.api.dto;

import java.util.UUID;

public record PeriodoContableResponse(
        UUID id,
        int anio,
        int mes,
        String estado
) {}
