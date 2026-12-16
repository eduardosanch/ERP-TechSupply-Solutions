package com.techsupply.erp.nexus.application;
import com.techsupply.erp.ventas.api.dto.RemisionRequest;
/** Puerto de entrada de la nueva operación comercial compuesta. */
public interface DespachoCompletoUseCase {
    DespachoCompletoResult despachar(RemisionRequest request, String ip);
}
