package com.techsupply.erp.maestra.api.dto;

import java.time.Instant;
import java.util.UUID;

public record SedeResponse(UUID id, String nombre, String tipo, String direccion, boolean activo, Instant creadoEn) {}
