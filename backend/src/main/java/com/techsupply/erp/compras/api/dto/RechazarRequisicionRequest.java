package com.techsupply.erp.compras.api.dto;

import jakarta.validation.constraints.NotBlank;

public record RechazarRequisicionRequest(@NotBlank String motivoRechazo) {}
