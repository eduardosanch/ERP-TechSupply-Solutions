package com.techsupply.erp.ventas.api;

import com.techsupply.erp.shared.web.PageResponse;
import com.techsupply.erp.ventas.api.dto.*;
import com.techsupply.erp.ventas.service.CotizacionService;
import com.techsupply.erp.ventas.service.DespachoFacturacionService;
import com.techsupply.erp.ventas.service.OrdenVentaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ventas")
public class VentasController {

    private final CotizacionService cotizacionService;
    private final OrdenVentaService ordenService;
    private final DespachoFacturacionService despachoService;

    public VentasController(CotizacionService cotizacionService,
                            OrdenVentaService ordenService,
                            DespachoFacturacionService despachoService) {
        this.cotizacionService = cotizacionService;
        this.ordenService = ordenService;
        this.despachoService = despachoService;
    }

    @GetMapping("/cotizaciones")
    public PageResponse<CotizacionResponse> listarCotizaciones(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) UUID clienteId,
            @RequestParam(required = false) String estado) {
        return cotizacionService.listar(page, size, clienteId, estado);
    }

    @PostMapping("/cotizaciones")
    public ResponseEntity<CotizacionResponse> crearCotizacion(
            @Valid @RequestBody CotizacionRequest req,
            HttpServletRequest http) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cotizacionService.crear(req, http.getRemoteAddr()));
    }

    @PostMapping("/cotizaciones/{id}/cancelar")
    public CotizacionResponse cancelarCotizacion(@PathVariable UUID id, HttpServletRequest http) {
        return cotizacionService.cancelar(id, http.getRemoteAddr());
    }

    @GetMapping("/ordenes")
    public PageResponse<OrdenVentaResponse> listarOrdenes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) UUID clienteId,
            @RequestParam(required = false) String estado) {
        return ordenService.listar(page, size, clienteId, estado);
    }

    @PostMapping("/ordenes")
    public ResponseEntity<OrdenVentaResponse> crearOrden(
            @Valid @RequestBody OrdenVentaRequest req,
            HttpServletRequest http) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ordenService.crear(req, http.getRemoteAddr()));
    }

    @PostMapping("/ordenes/{id}/cancelar")
    public OrdenVentaResponse cancelarOrden(@PathVariable UUID id, HttpServletRequest http) {
        return ordenService.cancelar(id, http.getRemoteAddr());
    }

    @GetMapping("/remisiones")
    public PageResponse<RemisionResponse> listarRemisiones(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return despachoService.listarRemisiones(page, size);
    }

    @PostMapping("/remisiones")
    public ResponseEntity<RemisionResponse> crearRemision(
            @Valid @RequestBody RemisionRequest req,
            HttpServletRequest http) {
        return ResponseEntity.status(HttpStatus.CREATED).body(despachoService.crearRemision(req, http.getRemoteAddr()));
    }

    @GetMapping("/envios")
    public PageResponse<EnvioResponse> listarEnvios(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String estatus) {
        return despachoService.listarEnvios(page, size, estatus);
    }

    @PatchMapping("/envios/{id}")
    public EnvioResponse actualizarEnvio(
            @PathVariable UUID id,
            @Valid @RequestBody EnvioUpdateRequest req,
            HttpServletRequest http) {
        return despachoService.actualizarEnvio(id, req, http.getRemoteAddr());
    }

    @GetMapping("/facturas")
    public PageResponse<FacturaResponse> listarFacturas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) UUID clienteId,
            @RequestParam(required = false) String estadoPago) {
        return despachoService.listarFacturas(page, size, clienteId, estadoPago);
    }

    @PostMapping("/facturas")
    public ResponseEntity<FacturaResponse> emitirFactura(
            @Valid @RequestBody FacturaRequest req,
            HttpServletRequest http) {
        return ResponseEntity.status(HttpStatus.CREATED).body(despachoService.emitirFactura(req, http.getRemoteAddr()));
    }

    @GetMapping("/pagos")
    public PageResponse<PagoClienteResponse> listarPagos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) UUID facturaId) {
        return despachoService.listarPagos(page, size, facturaId);
    }

    @PostMapping("/pagos")
    public ResponseEntity<PagoClienteResponse> registrarPago(
            @Valid @RequestBody PagoClienteRequest req,
            HttpServletRequest http) {
        return ResponseEntity.status(HttpStatus.CREATED).body(despachoService.registrarPago(req, http.getRemoteAddr()));
    }
}
