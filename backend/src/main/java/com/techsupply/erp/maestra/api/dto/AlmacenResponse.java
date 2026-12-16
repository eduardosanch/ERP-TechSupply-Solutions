package com.techsupply.erp.maestra.api.dto;

import java.util.UUID;

public record AlmacenResponse(UUID id, UUID sedeId, String codigo, String nombre, String direccion, boolean activo) {}
