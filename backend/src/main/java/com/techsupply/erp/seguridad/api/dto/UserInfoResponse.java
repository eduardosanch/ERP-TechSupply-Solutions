package com.techsupply.erp.seguridad.api.dto;

import java.util.Set;
import java.util.UUID;

public record UserInfoResponse(
        UUID id,
        String username,
        String email,
        UUID sedeId,
        Set<String> roles,
        Set<String> permisos
) {}
