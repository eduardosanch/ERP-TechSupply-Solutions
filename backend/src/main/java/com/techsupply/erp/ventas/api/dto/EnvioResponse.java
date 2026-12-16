package com.techsupply.erp.ventas.api.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record EnvioResponse(
        UUID id,
        UUID remisionId,
        String numeroGuia,
        String transportista,
        String estatus,
        OffsetDateTime ultimaActualizacion
) {}
