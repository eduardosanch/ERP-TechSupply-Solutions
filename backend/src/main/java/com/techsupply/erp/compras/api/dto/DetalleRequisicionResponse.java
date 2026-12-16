package com.techsupply.erp.compras.api.dto;

import java.util.UUID;

public record DetalleRequisicionResponse(UUID id, UUID productoId, Integer cantidadSolicitada) {}
