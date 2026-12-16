package com.techsupply.erp.maestra.api.dto;

import java.util.UUID;

public record DepartamentoResponse(UUID id, UUID sedeId, String nombre, boolean activo) {}
