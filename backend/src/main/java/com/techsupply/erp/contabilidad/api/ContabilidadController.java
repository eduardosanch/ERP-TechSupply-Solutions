package com.techsupply.erp.contabilidad.api;

import com.techsupply.erp.compras.domain.CuentaPorPagar;
import com.techsupply.erp.contabilidad.api.dto.*;
import com.techsupply.erp.contabilidad.service.AsientoContableService;
import com.techsupply.erp.contabilidad.service.CatalogoContableService;
import com.techsupply.erp.contabilidad.service.TesoreriaContableService;
import com.techsupply.erp.shared.web.PageResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/contabilidad")
public class ContabilidadController {

    private final CatalogoContableService catalogoService;
    private final AsientoContableService asientoService;
    private final TesoreriaContableService tesoreriaService;

    public ContabilidadController(CatalogoContableService catalogoService,
                                  AsientoContableService asientoService,
                                  TesoreriaContableService tesoreriaService) {
        this.catalogoService = catalogoService;
        this.asientoService = asientoService;
        this.tesoreriaService = tesoreriaService;
    }

    @GetMapping("/cuentas")
    public PageResponse<CuentaContableResponse> listarCuentas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String tipo) {
        return catalogoService.listarCuentas(page, size, tipo);
    }

    @PostMapping("/cuentas")
    public ResponseEntity<CuentaContableResponse> crearCuenta(
            @Valid @RequestBody CuentaContableRequest req,
            HttpServletRequest http) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogoService.crearCuenta(req, http.getRemoteAddr()));
    }

    @GetMapping("/periodos")
    public PageResponse<PeriodoContableResponse> listarPeriodos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return catalogoService.listarPeriodos(page, size);
    }

    @PostMapping("/periodos")
    public ResponseEntity<PeriodoContableResponse> abrirPeriodo(
            @Valid @RequestBody PeriodoContableRequest req,
            HttpServletRequest http) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogoService.abrirPeriodo(req, http.getRemoteAddr()));
    }

    @PostMapping("/periodos/{id}/cerrar")
    public PeriodoContableResponse cerrarPeriodo(@PathVariable UUID id, HttpServletRequest http) {
        return catalogoService.cerrarPeriodo(id, http.getRemoteAddr());
    }

    @GetMapping("/presupuestos")
    public PageResponse<PresupuestoResponse> listarPresupuestos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer anio,
            @RequestParam(required = false) Integer mes) {
        return catalogoService.listarPresupuestos(page, size, anio, mes);
    }

    @PostMapping("/presupuestos")
    public PresupuestoResponse asignarPresupuesto(
            @Valid @RequestBody PresupuestoRequest req,
            HttpServletRequest http) {
        return catalogoService.asignarPresupuesto(req, http.getRemoteAddr());
    }

    @GetMapping("/asientos")
    public PageResponse<AsientoContableResponse> listarAsientos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) UUID periodoId) {
        return asientoService.listarAsientos(page, size, periodoId);
    }

    @PostMapping("/asientos")
    public ResponseEntity<AsientoContableResponse> crearAsientoManual(
            @Valid @RequestBody AsientoContableRequest req,
            HttpServletRequest http) {
        return ResponseEntity.status(HttpStatus.CREATED).body(asientoService.crearAsientoManual(req, http.getRemoteAddr()));
    }

    @GetMapping("/balanza")
    public List<BalanzaLineaResponse> balanzaComprobacion(@RequestParam(required = false) UUID periodoId) {
        return asientoService.balanzaComprobacion(periodoId);
    }

    @GetMapping("/cxp")
    public PageResponse<CuentaPorPagar> listarCuentasPorPagar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String estado) {
        return tesoreriaService.listarCuentasPorPagar(page, size, estado);
    }

    @GetMapping("/pagos-proveedor")
    public PageResponse<PagoProveedorResponse> listarPagosProveedor(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) UUID cuentaPorPagarId) {
        return tesoreriaService.listarPagosProveedor(page, size, cuentaPorPagarId);
    }

    @PostMapping("/pagos-proveedor")
    public ResponseEntity<PagoProveedorResponse> pagarProveedor(
            @Valid @RequestBody PagoProveedorRequest req,
            HttpServletRequest http) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tesoreriaService.pagarProveedor(req, http.getRemoteAddr()));
    }
}
