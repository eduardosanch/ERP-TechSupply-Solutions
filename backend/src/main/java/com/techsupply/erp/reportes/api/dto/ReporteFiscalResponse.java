package com.techsupply.erp.reportes.api.dto;

import java.math.BigDecimal;

public record ReporteFiscalResponse(
        Integer anio,
        Integer mes,
        BigDecimal ingresosGravados,
        BigDecimal ivaTrasladado,
        BigDecimal retencionesNomina,
        BigDecimal totalObligacionesFiscales
) {
}
