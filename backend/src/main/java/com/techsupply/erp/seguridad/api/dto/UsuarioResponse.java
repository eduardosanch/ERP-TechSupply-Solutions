package com.techsupply.erp.seguridad.api.dto;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record UsuarioResponse(
        UUID id,
        String username,
        String email,
        UUID sedeId,
        boolean activo,
        Instant ultimoAcceso,
        Instant creadoEn,
        Set<String> roles
) {}
