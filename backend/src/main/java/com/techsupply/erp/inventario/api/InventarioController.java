package com.techsupply.erp.inventario.api;

import com.techsupply.erp.inventario.api.dto.*;
import com.techsupply.erp.inventario.service.ConteoAbcService;
import com.techsupply.erp.inventario.service.StockService;
import com.techsupply.erp.shared.web.PageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventario")
@Tag(name = "Gestión de Inventario (M4)")
public class InventarioController {

    private final StockService stockService;
    private final ConteoAbcService conteoAbcService;

    public InventarioController(StockService stockService, ConteoAbcService conteoAbcService) {
        this.stockService = stockService;
        this.conteoAbcService = conteoAbcService;
    }

    @GetMapping("/stock")
    public PageResponse<StockResponse> listarStock(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) UUID almacenId,
            @RequestParam(required = false) UUID productoId) {
        return stockService.listarStock(page, size, almacenId, productoId);
    }

    @GetMapping("/movimientos")
    public PageResponse<MovimientoResponse> listarMovimientos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) UUID stockAlmacenId,
            @RequestParam(required = false) String tipo) {
        return stockService.listarMovimientos(page, size, stockAlmacenId, tipo);
    }

    @PostMapping("/movimientos")
    @ResponseStatus(HttpStatus.CREATED)
    public MovimientoResponse registrarMovimiento(@Valid @RequestBody MovimientoRequest req, HttpServletRequest http) {
        return stockService.registrarMovimiento(req, http.getRemoteAddr());
    }

    @GetMapping("/conteos")
    public PageResponse<ConteoResponse> listarConteos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) UUID almacenId,
            @RequestParam(required = false) String estado) {
        return conteoAbcService.listarConteos(page, size, almacenId, estado);
    }

    @PostMapping("/conteos")
    @ResponseStatus(HttpStatus.CREATED)
    public ConteoResponse crearConteo(@Valid @RequestBody ConteoRequest req, HttpServletRequest http) {
        return conteoAbcService.crearConteo(req, http.getRemoteAddr());
    }

    @PostMapping("/conteos/{id}/ajustar")
    public ConteoResponse aplicarAjusteConteo(@PathVariable UUID id, HttpServletRequest http) {
        return conteoAbcService.aplicarAjusteConteo(id, http.getRemoteAddr());
    }

    @GetMapping("/alertas")
    public PageResponse<AlertaStockResponse> listarAlertas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Boolean atendida) {
        return stockService.listarAlertas(page, size, atendida);
    }

    @PatchMapping("/alertas/{id}/atender")
    public AlertaStockResponse atenderAlerta(@PathVariable UUID id, HttpServletRequest http) {
        return stockService.atenderAlerta(id, http.getRemoteAddr());
    }

    @GetMapping("/abc")
    public PageResponse<ClasificacionAbcResponse> listarClasificacionAbc(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String categoria) {
        return conteoAbcService.listarClasificacionAbc(page, size, categoria);
    }

    @PostMapping("/abc/recalcular")
    public List<ClasificacionAbcResponse> recalcularAbc(HttpServletRequest http) {
        return conteoAbcService.recalcularClasificacionAbc(http.getRemoteAddr());
    }
}
