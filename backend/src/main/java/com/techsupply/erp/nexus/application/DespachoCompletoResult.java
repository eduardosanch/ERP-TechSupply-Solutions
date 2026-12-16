package com.techsupply.erp.nexus.application;
import com.techsupply.erp.ventas.api.dto.*;
public record DespachoCompletoResult(RemisionResponse remision, FacturaResponse factura, boolean recuperado) {}
