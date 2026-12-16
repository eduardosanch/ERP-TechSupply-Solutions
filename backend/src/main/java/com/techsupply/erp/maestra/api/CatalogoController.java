package com.techsupply.erp.maestra.api;

import com.techsupply.erp.maestra.api.dto.*;
import com.techsupply.erp.maestra.service.CatalogoService;
import com.techsupply.erp.shared.web.PageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Catálogos Comerciales (M2)")
public class CatalogoController {

    private final CatalogoService service;

    public CatalogoController(CatalogoService service) {
        this.service = service;
    }

    @GetMapping("/categorias")
    public PageResponse<CategoriaResponse> listarCategorias(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean soloActivos) {
        return service.listarCategorias(page, size, search, soloActivos);
    }

    @GetMapping("/categorias/{id}")
    public CategoriaResponse obtenerCategoria(@PathVariable UUID id) {
        return service.obtenerCategoria(id);
    }

    @PostMapping("/categorias")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse crearCategoria(@Valid @RequestBody CategoriaRequest req, HttpServletRequest http) {
        return service.crearCategoria(req, http.getRemoteAddr());
    }

    @PutMapping("/categorias/{id}")
    public CategoriaResponse actualizarCategoria(@PathVariable UUID id, @Valid @RequestBody CategoriaRequest req, HttpServletRequest http) {
        return service.actualizarCategoria(id, req, http.getRemoteAddr());
    }

    @DeleteMapping("/categorias/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivarCategoria(@PathVariable UUID id, HttpServletRequest http) {
        service.desactivarCategoria(id, http.getRemoteAddr());
    }

    @GetMapping("/proveedores")
    public PageResponse<ProveedorResponse> listarProveedores(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean soloActivos) {
        return service.listarProveedores(page, size, search, soloActivos);
    }

    @GetMapping("/proveedores/{id}")
    public ProveedorResponse obtenerProveedor(@PathVariable UUID id) {
        return service.obtenerProveedor(id);
    }

    @PostMapping("/proveedores")
    @ResponseStatus(HttpStatus.CREATED)
    public ProveedorResponse crearProveedor(@Valid @RequestBody ProveedorRequest req, HttpServletRequest http) {
        return service.crearProveedor(req, http.getRemoteAddr());
    }

    @PutMapping("/proveedores/{id}")
    public ProveedorResponse actualizarProveedor(@PathVariable UUID id, @Valid @RequestBody ProveedorRequest req, HttpServletRequest http) {
        return service.actualizarProveedor(id, req, http.getRemoteAddr());
    }

    @DeleteMapping("/proveedores/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivarProveedor(@PathVariable UUID id, HttpServletRequest http) {
        service.desactivarProveedor(id, http.getRemoteAddr());
    }

    @GetMapping("/productos")
    public PageResponse<ProductoResponse> listarProductos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean soloActivos) {
        return service.listarProductos(page, size, search, soloActivos);
    }

    @GetMapping("/productos/{id}")
    public ProductoResponse obtenerProducto(@PathVariable UUID id) {
        return service.obtenerProducto(id);
    }

    @PostMapping("/productos")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse crearProducto(@Valid @RequestBody ProductoRequest req, HttpServletRequest http) {
        return service.crearProducto(req, http.getRemoteAddr());
    }

    @PutMapping("/productos/{id}")
    public ProductoResponse actualizarProducto(@PathVariable UUID id, @Valid @RequestBody ProductoRequest req, HttpServletRequest http) {
        return service.actualizarProducto(id, req, http.getRemoteAddr());
    }

    @DeleteMapping("/productos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivarProducto(@PathVariable UUID id, HttpServletRequest http) {
        service.desactivarProducto(id, http.getRemoteAddr());
    }

    @GetMapping("/clientes")
    public PageResponse<ClienteResponse> listarClientes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean soloActivos) {
        return service.listarClientes(page, size, search, soloActivos);
    }

    @GetMapping("/clientes/{id}")
    public ClienteResponse obtenerCliente(@PathVariable UUID id) {
        return service.obtenerCliente(id);
    }

    @PostMapping("/clientes")
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteResponse crearCliente(@Valid @RequestBody ClienteRequest req, HttpServletRequest http) {
        return service.crearCliente(req, http.getRemoteAddr());
    }

    @PutMapping("/clientes/{id}")
    public ClienteResponse actualizarCliente(@PathVariable UUID id, @Valid @RequestBody ClienteRequest req, HttpServletRequest http) {
        return service.actualizarCliente(id, req, http.getRemoteAddr());
    }

    @DeleteMapping("/clientes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivarCliente(@PathVariable UUID id, HttpServletRequest http) {
        service.desactivarCliente(id, http.getRemoteAddr());
    }
}
