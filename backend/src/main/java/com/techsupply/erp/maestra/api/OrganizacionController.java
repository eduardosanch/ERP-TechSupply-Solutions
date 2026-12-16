package com.techsupply.erp.maestra.api;

import com.techsupply.erp.maestra.api.dto.*;
import com.techsupply.erp.maestra.service.OrganizacionService;
import com.techsupply.erp.shared.web.PageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Estructura Organizacional (M2)")
public class OrganizacionController {

    private final OrganizacionService service;

    public OrganizacionController(OrganizacionService service) {
        this.service = service;
    }

    @GetMapping("/sedes")
    public PageResponse<SedeResponse> listarSedes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean soloActivos) {
        return service.listarSedes(page, size, search, soloActivos);
    }

    @GetMapping("/sedes/{id}")
    public SedeResponse obtenerSede(@PathVariable UUID id) {
        return service.obtenerSede(id);
    }

    @PostMapping("/sedes")
    @ResponseStatus(HttpStatus.CREATED)
    public SedeResponse crearSede(@Valid @RequestBody SedeRequest req, HttpServletRequest http) {
        return service.crearSede(req, http.getRemoteAddr());
    }

    @PutMapping("/sedes/{id}")
    public SedeResponse actualizarSede(@PathVariable UUID id, @Valid @RequestBody SedeRequest req, HttpServletRequest http) {
        return service.actualizarSede(id, req, http.getRemoteAddr());
    }

    @DeleteMapping("/sedes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivarSede(@PathVariable UUID id, HttpServletRequest http) {
        service.desactivarSede(id, http.getRemoteAddr());
    }

    @GetMapping("/departamentos")
    public PageResponse<DepartamentoResponse> listarDepartamentos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean soloActivos) {
        return service.listarDepartamentos(page, size, search, soloActivos);
    }

    @GetMapping("/departamentos/{id}")
    public DepartamentoResponse obtenerDepartamento(@PathVariable UUID id) {
        return service.obtenerDepartamento(id);
    }

    @PostMapping("/departamentos")
    @ResponseStatus(HttpStatus.CREATED)
    public DepartamentoResponse crearDepartamento(@Valid @RequestBody DepartamentoRequest req, HttpServletRequest http) {
        return service.crearDepartamento(req, http.getRemoteAddr());
    }

    @PutMapping("/departamentos/{id}")
    public DepartamentoResponse actualizarDepartamento(@PathVariable UUID id, @Valid @RequestBody DepartamentoRequest req, HttpServletRequest http) {
        return service.actualizarDepartamento(id, req, http.getRemoteAddr());
    }

    @DeleteMapping("/departamentos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivarDepartamento(@PathVariable UUID id, HttpServletRequest http) {
        service.desactivarDepartamento(id, http.getRemoteAddr());
    }

    @GetMapping("/almacenes")
    public PageResponse<AlmacenResponse> listarAlmacenes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean soloActivos) {
        return service.listarAlmacenes(page, size, search, soloActivos);
    }

    @GetMapping("/almacenes/{id}")
    public AlmacenResponse obtenerAlmacen(@PathVariable UUID id) {
        return service.obtenerAlmacen(id);
    }

    @PostMapping("/almacenes")
    @ResponseStatus(HttpStatus.CREATED)
    public AlmacenResponse crearAlmacen(@Valid @RequestBody AlmacenRequest req, HttpServletRequest http) {
        return service.crearAlmacen(req, http.getRemoteAddr());
    }

    @PutMapping("/almacenes/{id}")
    public AlmacenResponse actualizarAlmacen(@PathVariable UUID id, @Valid @RequestBody AlmacenRequest req, HttpServletRequest http) {
        return service.actualizarAlmacen(id, req, http.getRemoteAddr());
    }

    @DeleteMapping("/almacenes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivarAlmacen(@PathVariable UUID id, HttpServletRequest http) {
        service.desactivarAlmacen(id, http.getRemoteAddr());
    }

    @GetMapping("/rutas")
    public PageResponse<RutaEntregaResponse> listarRutas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean soloActivos) {
        return service.listarRutas(page, size, search, soloActivos);
    }

    @GetMapping("/rutas/{id}")
    public RutaEntregaResponse obtenerRuta(@PathVariable UUID id) {
        return service.obtenerRuta(id);
    }

    @PostMapping("/rutas")
    @ResponseStatus(HttpStatus.CREATED)
    public RutaEntregaResponse crearRuta(@Valid @RequestBody RutaEntregaRequest req, HttpServletRequest http) {
        return service.crearRuta(req, http.getRemoteAddr());
    }

    @PutMapping("/rutas/{id}")
    public RutaEntregaResponse actualizarRuta(@PathVariable UUID id, @Valid @RequestBody RutaEntregaRequest req, HttpServletRequest http) {
        return service.actualizarRuta(id, req, http.getRemoteAddr());
    }

    @DeleteMapping("/rutas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivarRuta(@PathVariable UUID id, HttpServletRequest http) {
        service.desactivarRuta(id, http.getRemoteAddr());
    }
}
