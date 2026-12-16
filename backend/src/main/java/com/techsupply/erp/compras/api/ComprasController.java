package com.techsupply.erp.compras.api;

import com.techsupply.erp.compras.api.dto.*;
import com.techsupply.erp.compras.domain.HistorialPrecioProveedor;
import com.techsupply.erp.compras.service.OrdenCompraService;
import com.techsupply.erp.compras.service.RecepcionService;
import com.techsupply.erp.compras.service.RequisicionService;
import com.techsupply.erp.shared.web.PageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/compras")
@Tag(name = "Gestión de Compras (M3)")
public class ComprasController {

    private final RequisicionService requisicionService;
    private final OrdenCompraService ordenService;
    private final RecepcionService recepcionService;

    public ComprasController(RequisicionService requisicionService,
                             OrdenCompraService ordenService,
                             RecepcionService recepcionService) {
        this.requisicionService = requisicionService;
        this.ordenService = ordenService;
        this.recepcionService = recepcionService;
    }

    // --- REQUISICIONES ---
    @GetMapping("/requisiciones")
    public PageResponse<RequisicionResponse> listarRequisiciones(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String estado) {
        return requisicionService.listar(page, size, search, estado);
    }

    @GetMapping("/requisiciones/{id}")
    public RequisicionResponse obtenerRequisicion(@PathVariable UUID id) {
        return requisicionService.obtener(id);
    }

    @PostMapping("/requisiciones")
    @ResponseStatus(HttpStatus.CREATED)
    public RequisicionResponse crearRequisicion(@Valid @RequestBody RequisicionRequest req, HttpServletRequest http) {
        return requisicionService.crear(req, http.getRemoteAddr());
    }

    @PostMapping("/requisiciones/{id}/aprobar")
    public RequisicionResponse aprobarRequisicion(@PathVariable UUID id, HttpServletRequest http) {
        return requisicionService.aprobar(id, http.getRemoteAddr());
    }

    @PostMapping("/requisiciones/{id}/rechazar")
    public RequisicionResponse rechazarRequisicion(@PathVariable UUID id, @Valid @RequestBody RechazarRequisicionRequest req, HttpServletRequest http) {
        return requisicionService.rechazar(id, req, http.getRemoteAddr());
    }

    // --- ÓRDENES DE COMPRA ---
    @GetMapping("/ordenes")
    public PageResponse<OrdenCompraResponse> listarOrdenes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String estado) {
        return ordenService.listar(page, size, search, estado);
    }

    @GetMapping("/ordenes/{id}")
    public OrdenCompraResponse obtenerOrden(@PathVariable UUID id) {
        return ordenService.obtener(id);
    }

    @PostMapping("/ordenes")
    @ResponseStatus(HttpStatus.CREATED)
    public OrdenCompraResponse crearOrden(@Valid @RequestBody OrdenCompraRequest req, HttpServletRequest http) {
        return ordenService.crear(req, http.getRemoteAddr());
    }

    @DeleteMapping("/ordenes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelarOrden(@PathVariable UUID id, HttpServletRequest http) {
        ordenService.cancelar(id, http.getRemoteAddr());
    }

    @GetMapping("/historial-precios")
    public List<HistorialPrecioProveedor> consultarHistorialPrecios(
            @RequestParam UUID proveedorId,
            @RequestParam UUID productoId) {
        return ordenService.consultarHistorialPrecios(proveedorId, productoId);
    }

    // --- RECEPCIONES Y CXP ---
    @GetMapping("/recepciones")
    public PageResponse<RecepcionResponse> listarRecepciones(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search) {
        return recepcionService.listarRecepciones(page, size, search);
    }

    @PostMapping("/recepciones")
    @ResponseStatus(HttpStatus.CREATED)
    public RecepcionResponse registrarRecepcion(@Valid @RequestBody RecepcionRequest req, HttpServletRequest http) {
        return recepcionService.registrarRecepcion(req, http.getRemoteAddr());
    }

    @GetMapping("/cxp")
    public PageResponse<CuentaPorPagarResponse> listarCuentasPorPagar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String estado) {
        return recepcionService.listarCuentasPorPagar(page, size, estado);
    }
}
