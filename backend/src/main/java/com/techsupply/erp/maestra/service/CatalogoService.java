package com.techsupply.erp.maestra.service;

import com.techsupply.erp.maestra.api.dto.*;
import com.techsupply.erp.maestra.domain.*;
import com.techsupply.erp.maestra.repository.*;
import com.techsupply.erp.shared.crud.CrudSupport;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.exception.ResourceNotFoundException;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.web.PageResponse;
import com.techsupply.erp.shared.web.SearchSpecification;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
public class CatalogoService {

    private final CategoriaProductoRepository categoriaRepo;
    private final ProveedorRepository proveedorRepo;
    private final ProductoRepository productoRepo;
    private final ClienteRepository clienteRepo;
    private final AuthPort authPort;
    private final CrudSupport crudSupport;

    public CatalogoService(CategoriaProductoRepository categoriaRepo,
                           ProveedorRepository proveedorRepo,
                           ProductoRepository productoRepo,
                           ClienteRepository clienteRepo,
                           AuthPort authPort,
                           CrudSupport crudSupport) {
        this.categoriaRepo = categoriaRepo;
        this.proveedorRepo = proveedorRepo;
        this.productoRepo = productoRepo;
        this.clienteRepo = clienteRepo;
        this.authPort = authPort;
        this.crudSupport = crudSupport;
    }

    // --- CATEGORIAS ---
    @Transactional(readOnly = true)
    public PageResponse<CategoriaResponse> listarCategorias(int page, int size, String search, Boolean soloActivos) {
        authPort.requirePermission("MAESTRA:CATEGORIA:READ");
        Specification<CategoriaProducto> spec = Specification
                .where(SearchSpecification.<CategoriaProducto>textSearch(search, "nombre"))
                .and(SearchSpecification.isTrue("activo", soloActivos));
        return crudSupport.listarPaginado(categoriaRepo, spec, page, size, Sort.by("nivel").ascending().and(Sort.by("nombre").ascending()), this::toCategoriaResponse);
    }

    @Transactional(readOnly = true)
    public CategoriaResponse obtenerCategoria(UUID id) {
        authPort.requirePermission("MAESTRA:CATEGORIA:READ");
        return crudSupport.obtenerPorId(categoriaRepo, id, "Categoría no encontrada: " + id, this::toCategoriaResponse);
    }

    @Transactional
    public CategoriaResponse crearCategoria(CategoriaRequest req, String ip) {
        authPort.requirePermission("MAESTRA:CATEGORIA:CREATE");
        int nivel = resolverNivelCategoria(null, req.categoriaPadreId());
        CategoriaProducto c = new CategoriaProducto();
        c.setNombre(req.nombre().trim());
        c.setCategoriaPadreId(req.categoriaPadreId());
        c.setNivel(nivel);
        return crudSupport.guardarYAuditar(
                categoriaRepo, c, CategoriaProducto::getId, "CATEGORIA", "CREATE",
                null, Map.of("nombre", c.getNombre(), "nivel", nivel), ip, this::toCategoriaResponse
        );
    }

    @Transactional
    public CategoriaResponse actualizarCategoria(UUID id, CategoriaRequest req, String ip) {
        authPort.requirePermission("MAESTRA:CATEGORIA:UPDATE");
        CategoriaProducto c = categoriaRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada: " + id));
        int nivel = resolverNivelCategoria(id, req.categoriaPadreId());
        Map<String, Object> anterior = Map.of("nombre", c.getNombre(), "nivel", c.getNivel());
        c.setNombre(req.nombre().trim());
        c.setCategoriaPadreId(req.categoriaPadreId());
        c.setNivel(nivel);
        return crudSupport.guardarYAuditar(
                categoriaRepo, c, CategoriaProducto::getId, "CATEGORIA", "UPDATE",
                anterior, Map.of("nombre", c.getNombre(), "nivel", nivel), ip, this::toCategoriaResponse
        );
    }

    @Transactional
    public void desactivarCategoria(UUID id, String ip) {
        authPort.requirePermission("MAESTRA:CATEGORIA:DELETE");
        crudSupport.bajaLogica(
                categoriaRepo, id, "Categoría no encontrada: " + id,
                CategoriaProducto::isActivo, c -> c.setActivo(false), "CATEGORIA", ip
        );
    }

    private int resolverNivelCategoria(UUID selfId, UUID padreId) {
        if (padreId == null) {
            return 1;
        }
        if (selfId != null && selfId.equals(padreId)) {
            throw new BusinessException("Una categoría no puede ser su propia categoría padre");
        }
        CategoriaProducto padre = categoriaRepo.findById(padreId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría padre no encontrada: " + padreId));
        if (!padre.isActivo()) {
            throw new BusinessException("La categoría padre seleccionada está inactiva");
        }
        int nivel = padre.getNivel() + 1;
        if (nivel > 5) {
            throw new BusinessException("La jerarquía máxima permitida es de 5 niveles");
        }
        return nivel;
    }

    // --- PROVEEDORES ---
    @Transactional(readOnly = true)
    public PageResponse<ProveedorResponse> listarProveedores(int page, int size, String search, Boolean soloActivos) {
        authPort.requirePermission("MAESTRA:PROVEEDOR:READ");
        Specification<Proveedor> spec = Specification
                .where(SearchSpecification.<Proveedor>textSearch(search, "rfc", "razonSocial", "contacto", "email"))
                .and(SearchSpecification.isTrue("activo", soloActivos));
        return crudSupport.listarPaginado(proveedorRepo, spec, page, size, Sort.by("razonSocial").ascending(), this::toProveedorResponse);
    }

    @Transactional(readOnly = true)
    public ProveedorResponse obtenerProveedor(UUID id) {
        authPort.requirePermission("MAESTRA:PROVEEDOR:READ");
        return crudSupport.obtenerPorId(proveedorRepo, id, "Proveedor no encontrado: " + id, this::toProveedorResponse);
    }

    @Transactional
    public ProveedorResponse crearProveedor(ProveedorRequest req, String ip) {
        authPort.requirePermission("MAESTRA:PROVEEDOR:CREATE");
        String rfc = req.rfc().trim().toUpperCase();
        if (proveedorRepo.existsByRfc(rfc)) {
            throw new BusinessException("Ya existe un proveedor con el RFC: " + rfc);
        }
        Proveedor p = new Proveedor();
        p.setRfc(rfc);
        p.setRazonSocial(req.razonSocial().trim());
        p.setContacto(req.contacto());
        p.setTelefono(req.telefono());
        p.setEmail(req.email());
        p.setCalificacion(req.calificacion());
        p.setTiempoEntregaPromDias(req.tiempoEntregaPromDias());
        return crudSupport.guardarYAuditar(
                proveedorRepo, p, Proveedor::getId, "PROVEEDOR", "CREATE",
                null, Map.of("rfc", rfc, "razonSocial", p.getRazonSocial()), ip, this::toProveedorResponse
        );
    }

    @Transactional
    public ProveedorResponse actualizarProveedor(UUID id, ProveedorRequest req, String ip) {
        authPort.requirePermission("MAESTRA:PROVEEDOR:UPDATE");
        Proveedor p = proveedorRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado: " + id));
        String rfc = req.rfc().trim().toUpperCase();
        if (proveedorRepo.existsByRfcAndIdNot(rfc, id)) {
            throw new BusinessException("Ya existe otro proveedor con el RFC: " + rfc);
        }
        Map<String, Object> anterior = Map.of("rfc", p.getRfc(), "razonSocial", p.getRazonSocial());
        p.setRfc(rfc);
        p.setRazonSocial(req.razonSocial().trim());
        p.setContacto(req.contacto());
        p.setTelefono(req.telefono());
        p.setEmail(req.email());
        p.setCalificacion(req.calificacion());
        p.setTiempoEntregaPromDias(req.tiempoEntregaPromDias());
        return crudSupport.guardarYAuditar(
                proveedorRepo, p, Proveedor::getId, "PROVEEDOR", "UPDATE",
                anterior, Map.of("rfc", rfc, "razonSocial", p.getRazonSocial()), ip, this::toProveedorResponse
        );
    }

    @Transactional
    public void desactivarProveedor(UUID id, String ip) {
        authPort.requirePermission("MAESTRA:PROVEEDOR:DELETE");
        crudSupport.bajaLogica(
                proveedorRepo, id, "Proveedor no encontrado: " + id,
                Proveedor::isActivo, p -> p.setActivo(false), "PROVEEDOR", ip
        );
    }

    // --- PRODUCTOS ---
    @Transactional(readOnly = true)
    public PageResponse<ProductoResponse> listarProductos(int page, int size, String search, Boolean soloActivos) {
        authPort.requirePermission("MAESTRA:PRODUCTO:READ");
        Specification<Producto> spec = Specification
                .where(SearchSpecification.<Producto>textSearch(search, "sku", "codigoBarras", "nombre"))
                .and(SearchSpecification.isTrue("activo", soloActivos));
        return crudSupport.listarPaginado(productoRepo, spec, page, size, Sort.by("nombre").ascending(), this::toProductoResponse);
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtenerProducto(UUID id) {
        authPort.requirePermission("MAESTRA:PRODUCTO:READ");
        return crudSupport.obtenerPorId(productoRepo, id, "Producto no encontrado: " + id, this::toProductoResponse);
    }

    @Transactional
    public ProductoResponse crearProducto(ProductoRequest req, String ip) {
        authPort.requirePermission("MAESTRA:PRODUCTO:CREATE");
        validarReferenciasProducto(req);
        String sku = req.sku().trim().toUpperCase();
        if (productoRepo.existsBySku(sku)) {
            throw new BusinessException("Ya existe un producto con el SKU: " + sku);
        }
        String barras = (req.codigoBarras() != null && !req.codigoBarras().isBlank()) ? req.codigoBarras().trim() : null;
        if (barras != null && productoRepo.existsByCodigoBarras(barras)) {
            throw new BusinessException("Ya existe un producto con el código de barras: " + barras);
        }
        if (req.precioVenta().compareTo(req.precioCompraBase()) < 0) {
            throw new BusinessException("El precio de venta no puede ser menor al precio de compra base");
        }

        Producto p = new Producto();
        aplicarDatosProducto(p, req, sku, barras);
        return crudSupport.guardarYAuditar(
                productoRepo, p, Producto::getId, "PRODUCTO", "CREATE",
                null, Map.of("sku", sku, "nombre", p.getNombre()), ip, this::toProductoResponse
        );
    }

    @Transactional
    public ProductoResponse actualizarProducto(UUID id, ProductoRequest req, String ip) {
        authPort.requirePermission("MAESTRA:PRODUCTO:UPDATE");
        Producto p = productoRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + id));
        validarReferenciasProducto(req);
        String sku = req.sku().trim().toUpperCase();
        if (productoRepo.existsBySkuAndIdNot(sku, id)) {
            throw new BusinessException("Ya existe otro producto con el SKU: " + sku);
        }
        String barras = (req.codigoBarras() != null && !req.codigoBarras().isBlank()) ? req.codigoBarras().trim() : null;
        if (barras != null && productoRepo.existsByCodigoBarrasAndIdNot(barras, id)) {
            throw new BusinessException("Ya existe otro producto con el código de barras: " + barras);
        }
        if (req.precioVenta().compareTo(req.precioCompraBase()) < 0) {
            throw new BusinessException("El precio de venta no puede ser menor al precio de compra base");
        }

        Map<String, Object> anterior = Map.of("sku", p.getSku(), "nombre", p.getNombre(), "precioVenta", p.getPrecioVenta());
        aplicarDatosProducto(p, req, sku, barras);
        return crudSupport.guardarYAuditar(
                productoRepo, p, Producto::getId, "PRODUCTO", "UPDATE",
                anterior, Map.of("sku", sku, "nombre", p.getNombre(), "precioVenta", p.getPrecioVenta()), ip, this::toProductoResponse
        );
    }

    @Transactional
    public void desactivarProducto(UUID id, String ip) {
        authPort.requirePermission("MAESTRA:PRODUCTO:DELETE");
        crudSupport.bajaLogica(
                productoRepo, id, "Producto no encontrado: " + id,
                Producto::isActivo, p -> p.setActivo(false), "PRODUCTO", ip
        );
    }

    private void validarReferenciasProducto(ProductoRequest req) {
        CategoriaProducto cat = categoriaRepo.findById(req.categoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada: " + req.categoriaId()));
        if (!cat.isActivo()) {
            throw new BusinessException("La categoría seleccionada está inactiva");
        }
        Proveedor prov = proveedorRepo.findById(req.proveedorId())
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado: " + req.proveedorId()));
        if (!prov.isActivo()) {
            throw new BusinessException("El proveedor seleccionado está inactivo");
        }
    }

    private void aplicarDatosProducto(Producto p, ProductoRequest req, String sku, String barras) {
        p.setCategoriaId(req.categoriaId());
        p.setProveedorId(req.proveedorId());
        p.setSku(sku);
        p.setCodigoBarras(barras);
        p.setNombre(req.nombre().trim());
        p.setPrecioCompraBase(req.precioCompraBase());
        p.setPrecioVenta(req.precioVenta());
        p.setStockMinimo(req.stockMinimo());
        p.setDiasObsolescencia(req.diasObsolescencia());
    }

    // --- CLIENTES ---
    @Transactional(readOnly = true)
    public PageResponse<ClienteResponse> listarClientes(int page, int size, String search, Boolean soloActivos) {
        authPort.requirePermission("MAESTRA:CLIENTE:READ");
        Specification<Cliente> spec = Specification
                .where(SearchSpecification.<Cliente>textSearch(search, "rfc", "razonSocial", "email"))
                .and(SearchSpecification.isTrue("activo", soloActivos));
        return crudSupport.listarPaginado(clienteRepo, spec, page, size, Sort.by("razonSocial").ascending(), this::toClienteResponse);
    }

    @Transactional(readOnly = true)
    public ClienteResponse obtenerCliente(UUID id) {
        authPort.requirePermission("MAESTRA:CLIENTE:READ");
        return crudSupport.obtenerPorId(clienteRepo, id, "Cliente no encontrado: " + id, this::toClienteResponse);
    }

    @Transactional
    public ClienteResponse crearCliente(ClienteRequest req, String ip) {
        authPort.requirePermission("MAESTRA:CLIENTE:CREATE");
        String rfc = req.rfc().trim().toUpperCase();
        if (clienteRepo.existsByRfc(rfc)) {
            throw new BusinessException("Ya existe un cliente con el RFC: " + rfc);
        }
        Cliente c = new Cliente();
        c.setRfc(rfc);
        c.setRazonSocial(req.razonSocial().trim());
        c.setEmail(req.email().trim().toLowerCase());
        c.setDireccionEntrega(req.direccionEntrega().trim());
        c.setLimiteCredito(req.limiteCredito());
        c.setDiasCredito(req.diasCredito());
        return crudSupport.guardarYAuditar(
                clienteRepo, c, Cliente::getId, "CLIENTE", "CREATE",
                null, Map.of("rfc", rfc, "razonSocial", c.getRazonSocial()), ip, this::toClienteResponse
        );
    }

    @Transactional
    public ClienteResponse actualizarCliente(UUID id, ClienteRequest req, String ip) {
        authPort.requirePermission("MAESTRA:CLIENTE:UPDATE");
        Cliente c = clienteRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado: " + id));
        String rfc = req.rfc().trim().toUpperCase();
        if (clienteRepo.existsByRfcAndIdNot(rfc, id)) {
            throw new BusinessException("Ya existe otro cliente con el RFC: " + rfc);
        }
        Map<String, Object> anterior = Map.of("rfc", c.getRfc(), "razonSocial", c.getRazonSocial(), "limiteCredito", c.getLimiteCredito());
        c.setRfc(rfc);
        c.setRazonSocial(req.razonSocial().trim());
        c.setEmail(req.email().trim().toLowerCase());
        c.setDireccionEntrega(req.direccionEntrega().trim());
        c.setLimiteCredito(req.limiteCredito());
        c.setDiasCredito(req.diasCredito());
        return crudSupport.guardarYAuditar(
                clienteRepo, c, Cliente::getId, "CLIENTE", "UPDATE",
                anterior, Map.of("rfc", rfc, "razonSocial", c.getRazonSocial()), ip, this::toClienteResponse
        );
    }

    @Transactional
    public void desactivarCliente(UUID id, String ip) {
        authPort.requirePermission("MAESTRA:CLIENTE:DELETE");
        crudSupport.bajaLogica(
                clienteRepo, id, "Cliente no encontrado: " + id,
                Cliente::isActivo, c -> c.setActivo(false), "CLIENTE", ip
        );
    }

    private CategoriaResponse toCategoriaResponse(CategoriaProducto c) {
        return new CategoriaResponse(c.getId(), c.getNombre(), c.getNivel(), c.getCategoriaPadreId(), c.isActivo());
    }

    private ProveedorResponse toProveedorResponse(Proveedor p) {
        return new ProveedorResponse(
                p.getId(), p.getRfc(), p.getRazonSocial(), p.getContacto(),
                p.getTelefono(), p.getEmail(), p.getCalificacion(),
                p.getTiempoEntregaPromDias(), p.isActivo(), p.getCreadoEn()
        );
    }

    private ProductoResponse toProductoResponse(Producto p) {
        return new ProductoResponse(
                p.getId(), p.getCategoriaId(), p.getProveedorId(), p.getSku(),
                p.getCodigoBarras(), p.getNombre(), p.getPrecioCompraBase(),
                p.getPrecioVenta(), p.getStockMinimo(), p.getDiasObsolescencia(),
                p.isActivo(), p.getCreadoEn()
        );
    }

    private ClienteResponse toClienteResponse(Cliente c) {
        return new ClienteResponse(
                c.getId(), c.getRfc(), c.getRazonSocial(), c.getEmail(),
                c.getDireccionEntrega(), c.getLimiteCredito(), c.getSaldoActual(),
                c.getCreditoComprometido(), c.getDiasCredito(), c.isActivo(), c.getCreadoEn()
        );
    }
}
