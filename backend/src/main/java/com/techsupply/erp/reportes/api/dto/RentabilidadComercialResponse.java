package com.techsupply.erp.reportes.api.dto;

import java.util.List;

public record RentabilidadComercialResponse(
        List<RentabilidadItemResponse> porProducto,
        List<RentabilidadItemResponse> porCategoria,
        List<RentabilidadItemResponse> porCliente
) {
}
