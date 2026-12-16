package com.techsupply.erp.maestra.api.dto;

import java.util.UUID;

public record RutaEntregaResponse(UUID id, UUID almacenId, String nombre, String zona, Integer tiempoEstimadoHrs, boolean activa) {}
