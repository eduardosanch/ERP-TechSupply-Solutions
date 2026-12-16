package com.techsupply.erp.ventas.service;

import com.techsupply.erp.inventario.domain.StockAlmacen;
import com.techsupply.erp.inventario.repository.StockAlmacenRepository;
import com.techsupply.erp.maestra.domain.Almacen;
import com.techsupply.erp.maestra.domain.Cliente;
import com.techsupply.erp.maestra.domain.Producto;
import com.techsupply.erp.maestra.repository.AlmacenRepository;
import com.techsupply.erp.maestra.repository.ClienteRepository;
import com.techsupply.erp.maestra.repository.ProductoRepository;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.crud.CrudSupport;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.exception.ResourceNotFoundException;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.web.PageResponse;
import com.techsupply.erp.ventas.api.dto.*;
import com.techsupply.erp.ventas.domain.*;
import com.techsupply.erp.ventas.repository.*;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.Year;
import java.time.ZoneOffset;
import java.util.*;

@Service
public class OrdenVentaService {

    private static final BigDecimal TASA_IVA = new BigDecimal("0.16");
    private static final BigDecimal TASA_COMISION = new BigDecimal("0.03");

    private final OrdenVentaRepository ordenRepo;
    private final DetalleOrdenVentaRepository detalleRepo;
    private final ReservaInventarioRepository reservaRepo;
    private final CotizacionRepository cotizacionRepo;
    private final DetalleCotizacionRepository detCotRepo;
    private final ClienteRepository clienteRepo;
    private final AlmacenRepository almacenRepo;
    private final ProductoRepository productoRepo;
    private final StockAlmacenRepository stockRepo;
    private final AuthPort authPort;
    private final CrudSupport crudSupport;
    private final AuditLoggerPort auditLogger;

    public OrdenVentaService(OrdenVentaRepository ordenRepo,
                             DetalleOrdenVentaRepository detalleRepo,
                             ReservaInventarioRepository reservaRepo,
                             CotizacionRepository cotizacionRepo,
                             DetalleCotizacionRepository detCotRepo,
                             ClienteRepository clienteRepo,
                             AlmacenRepository almacenRepo,
                             ProductoRepository productoRepo,
                             StockAlmacenRepository stockRepo,
                             AuthPort authPort,
                             CrudSupport crudSupport,
                             AuditLoggerPort auditLogger) {
        this.ordenRepo = ordenRepo;
        this.detalleRepo = detalleRepo;
        this.reservaRepo = reservaRepo;
        this.cotizacionRepo = cotizacionRepo;
        this.detCotRepo = detCotRepo;
        this.clienteRepo = clienteRepo;
        this.almacenRepo = almacenRepo;
        this.productoRepo = productoRepo;
        this.stockRepo = stockRepo;
        this.authPort = authPort;
        this.crudSupport = crudSupport;
        this.auditLogger = auditLogger;
    }

    @Transactional(readOnly = true)
    public PageResponse<OrdenVentaResponse> listar(int page, int size, UUID clienteId, String estado) {
        authPort.requirePermission("VENTAS:ORDEN:READ");
        Specification<OrdenVenta> spec = Specification.where((root, q, cb) -> cb.conjunction());
        UUID userClienteId = authPort.getCurrentUser().clienteId();
        if (!authPort.hasGlobalSedeAccess()) {
            if (userClienteId != null) {
                spec = spec.and((root, q, cb) -> cb.equal(root.get("clienteId"), userClienteId));
            } else {
                UUID sedeId = authPort.getCurrentUser().sedeId();
                if (sedeId == null) {
                    spec = spec.and((root, q, cb) -> cb.disjunction());
                } else {
                    spec = spec.and((root, q, cb) -> {
                        var sub = q.subquery(UUID.class);
                        var alm = sub.from(Almacen.class);
                        sub.select(alm.get("id")).where(cb.equal(alm.get("sedeId"), sedeId));
                        return root.get("almacenId").in(sub);
                    });
                }
            }
        }
        if (clienteId != null && (authPort.hasGlobalSedeAccess() || userClienteId == null)) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("clienteId"), clienteId));
        }
        if (estado != null && !estado.isBlank()) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("estado"), estado.trim()));
        }
        return crudSupport.listarPaginado(ordenRepo, spec, page, size, Sort.by("fecha").descending(), this::toResponse);
    }

    @Transactional
    public OrdenVentaResponse crear(OrdenVentaRequest req, String ip) {
        authPort.requirePermission("VENTAS:ORDEN:CREATE");
        authPort.requireClienteAccess(req.clienteId());

        String canal = req.canal().trim();
        if (!"PORTAL_WEB".equals(canal) && !"OFICINA_COMERCIAL".equals(canal)) {
            throw new BusinessException("Canal de venta inválido: " + canal);
        }
        String condicion = req.condicionPago().trim();
        if (!"CONTADO".equals(condicion) && !"CREDITO".equals(condicion)) {
            throw new BusinessException("Condición de pago inválida: " + condicion);
        }

        BigDecimal descuentoReq = req.descuentoTotal() != null ? req.descuentoTotal() : BigDecimal.ZERO;
        String hash = calcularRequestHash(req, canal, condicion, descuentoReq);

        Optional<OrdenVenta> existente = ordenRepo.findByIdempotencyKey(req.idempotencyKey().trim());
        if (existente.isPresent()) {
            OrdenVenta ov = existente.get();
            if (!hash.equals(ov.getRequestHash())) {
                throw new BusinessException("La idempotencyKey ya fue utilizada con un payload distinto");
            }
            return toResponse(ov);
        }

        Almacen almacen = almacenRepo.findById(req.almacenId())
                .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + req.almacenId()));
        if (!almacen.isActivo()) {
            throw new BusinessException("El almacén está inactivo");
        }
        if (authPort.getCurrentUser().clienteId() == null) {
            authPort.requireSedeAccess(almacen.getSedeId());
        }

        Map<UUID, BigDecimal> preciosCotizados = new HashMap<>();
        BigDecimal descuentoCotizado = BigDecimal.ZERO;
        if (req.cotizacionId() != null) {
            Cotizacion cot = cotizacionRepo.findByIdForUpdate(req.cotizacionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Cotización no encontrada: " + req.cotizacionId()));
            if (!cot.getClienteId().equals(req.clienteId())) {
                throw new BusinessException("La cotización no pertenece al cliente indicado");
            }
            if (!"VIGENTE".equals(cot.getEstado()) || cot.getVigencia().isBefore(LocalDate.now())) {
                throw new BusinessException("La cotización no está vigente");
            }
            List<DetalleCotizacion> detsCot = detCotRepo.findByCotizacionId(cot.getId());
            if (detsCot.size() != req.detalles().size()) {
                throw new BusinessException("Los productos de la orden deben coincidir exactamente con la cotización");
            }
            Map<UUID, Integer> cantCotizada = new HashMap<>();
            for (DetalleCotizacion dc : detsCot) {
                cantCotizada.put(dc.getProductoId(), dc.getCantidad());
                preciosCotizados.put(dc.getProductoId(), dc.getPrecioUnitario());
                if (dc.getDescuento() != null) {
                    descuentoCotizado = descuentoCotizado.add(dc.getDescuento());
                }
            }
            for (DetalleOrdenVentaRequest d : req.detalles()) {
                Integer c = cantCotizada.get(d.productoId());
                if (c == null || c != d.cantidad()) {
                    throw new BusinessException("Producto o cantidad no coincide con la cotización: " + d.productoId());
                }
            }
            cot.setEstado("CONVERTIDA");
            cotizacionRepo.save(cot);
        }

        Set<UUID> vistos = new HashSet<>();
        List<DetalleOrdenVentaRequest> ordenados = new ArrayList<>(req.detalles());
        ordenados.sort(Comparator.comparing(DetalleOrdenVentaRequest::productoId));

        Map<UUID, Producto> productos = new HashMap<>();
        Map<UUID, BigDecimal> preciosUnitarios = new HashMap<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (DetalleOrdenVentaRequest d : ordenados) {
            if (!vistos.add(d.productoId())) {
                throw new BusinessException("Producto duplicado en la orden: " + d.productoId());
            }
            Producto p = productoRepo.findById(d.productoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + d.productoId()));
            if (!p.isActivo()) {
                throw new BusinessException("El producto está inactivo: " + p.getSku());
            }
            BigDecimal precioUnit = preciosCotizados.getOrDefault(p.getId(), p.getPrecioVenta());
            productos.put(p.getId(), p);
            preciosUnitarios.put(p.getId(), precioUnit);
            subtotal = subtotal.add(precioUnit.multiply(BigDecimal.valueOf(d.cantidad())));
        }

        BigDecimal descuento = req.descuentoTotal() != null ? req.descuentoTotal() : descuentoCotizado;
        if (descuento.compareTo(subtotal) > 0) {
            throw new BusinessException("El descuento total no puede exceder el subtotal");
        }
        BigDecimal baseGravable = subtotal.subtract(descuento);
        BigDecimal iva = baseGravable.multiply(TASA_IVA).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = baseGravable.add(iva);
        BigDecimal comision = "OFICINA_COMERCIAL".equals(canal)
                ? baseGravable.multiply(TASA_COMISION).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // Orden consistente de bloqueos (ADR): 1) stock_almacen, 2) cliente
        Map<UUID, StockAlmacen> stocksBloqueados = new LinkedHashMap<>();
        for (DetalleOrdenVentaRequest d : ordenados) {
            Producto p = productos.get(d.productoId());
            stockRepo.asegurarFilaStock(p.getId(), almacen.getId());
            StockAlmacen stk = stockRepo.findByProductoIdAndAlmacenIdForUpdate(p.getId(), almacen.getId())
                    .orElseThrow(() -> new BusinessException("Stock no disponible para " + p.getSku()));
            int disponible = stk.getCantidadFisica() - stk.getCantidadReservada();
            if (disponible < d.cantidad()) {
                throw new BusinessException("Stock insuficiente para " + p.getSku() + " (disponible: " + disponible + ")");
            }
            stk.reservar(d.cantidad());
            stocksBloqueados.put(p.getId(), stockRepo.save(stk));
        }

        Cliente cliente = clienteRepo.findByIdForUpdate(req.clienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado: " + req.clienteId()));
        if (!cliente.isActivo()) {
            throw new BusinessException("El cliente está inactivo");
        }

        if ("CREDITO".equals(condicion)) {
            if (cliente.getDiasCredito() == null || cliente.getDiasCredito() <= 0) {
                throw new BusinessException("El cliente no tiene días de crédito habilitados");
            }
            BigDecimal exposicion = cliente.getSaldoActual().add(cliente.getCreditoComprometido()).add(total);
            if (exposicion.compareTo(cliente.getLimiteCredito()) > 0) {
                throw new BusinessException("Límite de crédito excedido para el cliente");
            }
            cliente.setCreditoComprometido(cliente.getCreditoComprometido().add(total));
            clienteRepo.save(cliente);
        }

        OrdenVenta ov = new OrdenVenta();
        ov.setFolio(generarFolio());
        ov.setCotizacionId(req.cotizacionId());
        ov.setClienteId(cliente.getId());
        ov.setAlmacenId(almacen.getId());
        ov.setVendedorId("OFICINA_COMERCIAL".equals(canal) ? authPort.getCurrentUser().id() : null);
        ov.setCanal(canal);
        ov.setIdempotencyKey(req.idempotencyKey().trim());
        ov.setSubtotal(subtotal);
        ov.setImpuestosIva(iva);
        ov.setDescuentoTotal(descuento);
        ov.setComisionVendedor(comision);
        ov.setTotal(total);
        ov.setEstado("CONFIRMADA");
        ov.setRequestHash(hash);
        ov.setCondicionPago(condicion);

        OrdenVenta savedOv = ordenRepo.save(ov);

        for (DetalleOrdenVentaRequest d : ordenados) {
            StockAlmacen stk = stocksBloqueados.get(d.productoId());
            DetalleOrdenVenta det = new DetalleOrdenVenta();
            det.setOrdenVentaId(savedOv.getId());
            det.setProductoId(d.productoId());
            det.setCantidad(d.cantidad());
            det.setPrecioUnitario(preciosUnitarios.get(d.productoId()));
            DetalleOrdenVenta savedDet = detalleRepo.save(det);

            ReservaInventario res = new ReservaInventario();
            res.setStockAlmacenId(stk.getId());
            res.setDetalleOrdenVentaId(savedDet.getId());
            res.setCantidad(d.cantidad());
            res.setEstado("ACTIVA");
            reservaRepo.save(res);
        }

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "ORDEN_VENTA",
                savedOv.getId(),
                "CREATE",
                null,
                Map.of("folio", savedOv.getFolio(), "clienteId", savedOv.getClienteId(), "total", savedOv.getTotal()),
                ip
        );
        return toResponse(savedOv);
    }

    @Transactional
    public OrdenVentaResponse cancelar(UUID id, String ip) {
        authPort.requirePermission("VENTAS:ORDEN:DELETE");
        OrdenVenta ov = ordenRepo.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden de venta no encontrada: " + id));
        authPort.requireClienteAccess(ov.getClienteId());
        if (authPort.getCurrentUser().clienteId() == null) {
            Almacen alm = almacenRepo.findById(ov.getAlmacenId())
                    .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + ov.getAlmacenId()));
            authPort.requireSedeAccess(alm.getSedeId());
        }
        if (!"CONFIRMADA".equals(ov.getEstado())) {
            throw new BusinessException("Solo se pueden cancelar órdenes en estado CONFIRMADA");
        }

        List<DetalleOrdenVenta> detalles = detalleRepo.findByOrdenVentaId(ov.getId()).stream()
                .sorted(Comparator.comparing(DetalleOrdenVenta::getProductoId))
                .toList();
        for (DetalleOrdenVenta det : detalles) {
            reservaRepo.findByDetalleOrdenVentaId(det.getId()).ifPresent(res -> {
                if ("ACTIVA".equals(res.getEstado())) {
                    StockAlmacen stk = stockRepo.findByProductoIdAndAlmacenIdForUpdate(det.getProductoId(), ov.getAlmacenId())
                            .orElseThrow(() -> new BusinessException("Stock no encontrado para liberar reserva"));
                    if (stk.getCantidadReservada() < res.getCantidad()) {
                        throw new BusinessException("Inconsistencia en cantidad reservada al cancelar");
                    }
                    stk.liberar(res.getCantidad());
                    stockRepo.save(stk);
                    res.setEstado("LIBERADA");
                    reservaRepo.save(res);
                }
            });
        }

        if ("CREDITO".equals(ov.getCondicionPago())) {
            Cliente c = clienteRepo.findByIdForUpdate(ov.getClienteId())
                    .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado: " + ov.getClienteId()));
            c.setCreditoComprometido(c.getCreditoComprometido().subtract(ov.getTotal()).max(BigDecimal.ZERO));
            clienteRepo.save(c);
        }

        String anterior = ov.getEstado();
        ov.setEstado("CANCELADA");
        OrdenVenta saved = ordenRepo.save(ov);

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "ORDEN_VENTA",
                saved.getId(),
                "CANCEL",
                Map.of("estado", anterior),
                Map.of("estado", saved.getEstado()),
                ip
        );
        return toResponse(saved);
    }

    private String generarFolio() {
        String prefix = "OV-" + Year.now().getValue() + "-";
        String folio;
        do {
            folio = prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (ordenRepo.existsByFolio(folio));
        return folio;
    }

    private String calcularRequestHash(OrdenVentaRequest req, String canal, String condicion, BigDecimal descuento) {
        StringBuilder sb = new StringBuilder();
        sb.append(req.cotizacionId()).append('|')
                .append(req.clienteId()).append('|')
                .append(req.almacenId()).append('|')
                .append(canal).append('|')
                .append(condicion).append('|')
                .append(descuento.setScale(2, RoundingMode.HALF_UP));
        req.detalles().stream()
                .sorted(Comparator.comparing(DetalleOrdenVentaRequest::productoId))
                .forEach(d -> sb.append('|').append(d.productoId()).append(':').append(d.cantidad()));
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(sb.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    private OrdenVentaResponse toResponse(OrdenVenta ov) {
        List<DetalleOrdenVentaResponse> dets = detalleRepo.findByOrdenVentaId(ov.getId()).stream()
                .map(d -> new DetalleOrdenVentaResponse(d.getId(), d.getProductoId(), d.getCantidad(), d.getPrecioUnitario()))
                .toList();
        return new OrdenVentaResponse(
                ov.getId(),
                ov.getFolio(),
                ov.getCotizacionId(),
                ov.getClienteId(),
                ov.getAlmacenId(),
                ov.getVendedorId(),
                ov.getCanal(),
                ov.getFecha() != null ? ov.getFecha().atOffset(ZoneOffset.UTC) : null,
                ov.getSubtotal(),
                ov.getImpuestosIva(),
                ov.getDescuentoTotal(),
                ov.getComisionVendedor(),
                ov.getTotal(),
                ov.getEstado(),
                ov.getCondicionPago(),
                dets
        );
    }
}
