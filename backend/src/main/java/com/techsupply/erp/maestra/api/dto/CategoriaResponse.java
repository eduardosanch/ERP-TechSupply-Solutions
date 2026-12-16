package com.techsupply.erp.maestra.api.dto;

import java.util.UUID;

public record CategoriaResponse(UUID id, String nombre, Integer nivel, UUID categoriaPadreId, boolean activo) {}
