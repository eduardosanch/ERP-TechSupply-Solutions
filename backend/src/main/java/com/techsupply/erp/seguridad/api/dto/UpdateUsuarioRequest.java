package com.techsupply.erp.seguridad.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.Set;
import java.util.UUID;

public record UpdateUsuarioRequest(
        @NotBlank @Email @Size(max = 150) String email,
        UUID sedeId,
        boolean activo,
        @NotEmpty Set<UUID> rolesIds
) {}
