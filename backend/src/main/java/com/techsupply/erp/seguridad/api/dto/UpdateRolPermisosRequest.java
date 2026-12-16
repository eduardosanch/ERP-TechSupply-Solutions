package com.techsupply.erp.seguridad.api.dto;

import jakarta.validation.constraints.NotNull;
import java.util.Set;
import java.util.UUID;

public record UpdateRolPermisosRequest(
        @NotNull Set<UUID> permisosIds
) {}
