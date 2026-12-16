package com.techsupply.erp.ventas.api.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record RemisionResponse(
        UUID id,
        String folio,
        UUID ordenVentaId,
        UUID rutaEntregaId,
        OffsetDateTime fechaDespacho
) {}
