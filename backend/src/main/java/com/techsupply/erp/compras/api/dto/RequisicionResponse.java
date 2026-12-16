package com.techsupply.erp.compras.api.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RequisicionResponse(
        UUID id,
        String folio,
        UUID departamentoId,
        UUID solicitanteId,
        UUID almacenId,
        String origen,
        String estado,
        String justificacion,
        String motivoRechazo,
        Instant fecha,
        List<DetalleRequisicionResponse> detalles
) {}
