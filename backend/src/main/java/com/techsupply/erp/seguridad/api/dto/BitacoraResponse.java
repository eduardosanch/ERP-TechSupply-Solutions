package com.techsupply.erp.seguridad.api.dto;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record BitacoraResponse(
        UUID id,
        UUID usuarioId,
        String entidad,
        UUID entidadId,
        String accion,
        Map<String, Object> valorAnterior,
        Map<String, Object> valorNuevo,
        String ipOrigen,
        Instant fechaHora
) {}
