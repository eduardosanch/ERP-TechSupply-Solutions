package com.techsupply.erp.ventas.service;

import com.techsupply.erp.contabilidad.service.ContabilidadIntegracionService;
import com.techsupply.erp.inventario.service.StockService;
import com.techsupply.erp.maestra.domain.Almacen;
import com.techsupply.erp.maestra.domain.Cliente;
import com.techsupply.erp.maestra.repository.AlmacenRepository;
import com.techsupply.erp.maestra.repository.ClienteRepository;
import com.techsupply.erp.maestra.repository.ProductoRepository;
import com.techsupply.erp.maestra.repository.RutaEntregaRepository;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.crud.CrudSupport;
import com.techsupply.erp.shared.document.DocumentoOrigenService;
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
import java.time.Year;
import java.time.ZoneOffset;
import java.util.*;

@Service
public class DespachoFacturacionService {

    private final OrdenVentaRepository ordenRepo;
    private final DetalleOrdenVentaRepository detalleOrdenRepo;
    private final ReservaInventarioRepository reservaRepo;
    private final RemisionRepository remisionRepo;
    private final EnvioTransportistaRepository envioRepo;
    private final FacturaRepository facturaRepo;
    private final PagoClienteRepository pagoRepo;
    private final StockService stockService;
    private final AlmacenRepository almacenRepo;
    private final ClienteRepository clienteRepo;
    private final ProductoRepository productoRepo;
    private final RutaEntregaRepository rutaRepo;
    private final DocumentoOrigenService docOrigenService;
    private final ContabilidadIntegracionService integracionContable;
    private final AuthPort authPort;
    private final CrudSupport crudSupport;
    private final AuditLoggerPort auditLogger;

    public DespachoFacturacionService(OrdenVentaRepository ordenRepo,
                                     DetalleOrdenVentaRepository detalleOrdenRepo,
                                     ReservaInventarioRepository reservaRepo,
                                     RemisionRepository remisionRepo,
                                     EnvioTransportistaRepository envioRepo,
                                     FacturaRepository facturaRepo,
                                     PagoClienteRepository pagoRepo,
                                     StockService stockService,
                                     AlmacenRepository almacenRepo,
                                     ClienteRepository clienteRepo,
                                     ProductoRepository productoRepo,
                                     RutaEntregaRepository rutaRepo,
                                     DocumentoOrigenService docOrigenService,
                                     ContabilidadIntegracionService integracionContable,
                                     AuthPort authPort,
                                     CrudSupport crudSupport,
                                     AuditLoggerPort auditLogger) {
        this.ordenRepo = ordenRepo;
        this.detalleOrdenRepo = detalleOrdenRepo;
        this.reservaRepo = reservaRepo;
        this.remisionRepo = remisionRepo;
        this.envioRepo = envioRepo;
        this.facturaRepo = facturaRepo;
        this.pagoRepo = pagoRepo;
        this.stockService = stockService;
        this.almacenRepo = almacenRepo;
        this.clienteRepo = clienteRepo;
        this.productoRepo = productoRepo;
        this.rutaRepo = rutaRepo;
        this.docOrigenService = docOrigenService;
        this.integracionContable = integracionContable;
        this.authPort = authPort;
        this.crudSupport = crudSupport;
        this.auditLogger = auditLogger;
    }

    @Transactional(readOnly = true)
    public PageResponse<RemisionResponse> listarRemisiones(int page, int size) {
        authPort.requirePermission("VENTAS:REMISION:READ");
        Specification<Remision> spec = Specification.where((root, q, cb) -> cb.conjunction());
        if (!authPort.hasGlobalSedeAccess()) {
            UUID userClienteId = authPort.getCurrentUser().clienteId();
            if (userClienteId != null) {
                spec = spec.and((root, q, cb) -> {
                    var sub = q.subquery(UUID.class);
                    var ov = sub.from(OrdenVenta.class);
                    sub.select(ov.get("id")).where(cb.equal(ov.get("clienteId"), userClienteId));
                    return root.get("ordenVentaId").in(sub);
                });
            } else {
                UUID sedeId = authPort.getCurrentUser().sedeId();
                if (sedeId == null) {
                    spec = spec.and((root, q, cb) -> cb.disjunction());
                } else {
                    spec = spec.and((root, q, cb) -> {
                        var sub = q.subquery(UUID.class);
                        var ov = sub.from(OrdenVenta.class);
                        var alm = sub.from(Almacen.class);
                        sub.select(ov.get("id")).where(
                                cb.equal(ov.get("almacenId"), alm.get("id")),
                                cb.equal(alm.get("sedeId"), sedeId)
                        );
                        return root.get("ordenVentaId").in(sub);
                    });
                }
            }
        }
        return crudSupport.listarPaginado(remisionRepo, spec, page, size, Sort.by("fechaDespacho").descending(), this::toRemisionResponse);
    }

    @Transactional
    public RemisionResponse crearRemision(RemisionRequest req, String ip) {
        authPort.requirePermission("VENTAS:REMISION:CREATE");
        OrdenVenta ov = ordenRepo.findByIdForUpdate(req.ordenVentaId())
                .orElseThrow(() -> new ResourceNotFoundException("Orden de venta no encontrada: " + req.ordenVentaId()));
        if (!"CONFIRMADA".equals(ov.getEstado())) {
            throw new BusinessException("Solo se puede remitir una orden en estado CONFIRMADA");
        }
        if (remisionRepo.findByOrdenVentaId(ov.getId()).isPresent()) {
            throw new BusinessException("La orden ya cuenta con una remisión");
        }
        Almacen alm = almacenRepo.findById(ov.getAlmacenId())
                .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + ov.getAlmacenId()));
        authPort.requireSedeAccess(alm.getSedeId());

        if (req.rutaEntregaId() != null && !rutaRepo.existsById(req.rutaEntregaId())) {
            throw new ResourceNotFoundException("Ruta de entrega no encontrada: " + req.rutaEntregaId());
        }

        Remision rem = new Remision();
        rem.setFolio(generarFolioRemision());
        rem.setOrdenVentaId(ov.getId());
        rem.setRutaEntregaId(req.rutaEntregaId());
        Remision savedRem = remisionRepo.save(rem);

        EnvioTransportista envio = new EnvioTransportista();
        envio.setRemisionId(savedRem.getId());
        envio.setTransportista(req.transportista().trim());
        String guia = req.numeroGuia() != null && !req.numeroGuia().isBlank() ? req.numeroGuia().trim() : null;
        envio.setNumeroGuia(guia);
        envio.setEstatus(guia != null ? "EN_TRANSITO" : "PENDIENTE_GUIA");
        envioRepo.save(envio);

        List<DetalleOrdenVenta> detalles = detalleOrdenRepo.findByOrdenVentaId(ov.getId()).stream()
                .sorted(Comparator.comparing(DetalleOrdenVenta::getProductoId))
                .toList();
        for (DetalleOrdenVenta det : detalles) {
            ReservaInventario res = reservaRepo.findByDetalleOrdenVentaId(det.getId())
                    .orElseThrow(() -> new BusinessException("Reserva no encontrada para detalle " + det.getId()));
            if (!"ACTIVA".equals(res.getEstado()) || !res.getCantidad().equals(det.getCantidad())) {
                throw new BusinessException("Reserva inconsistente para detalle " + det.getId());
            }
            stockService.despacharReserva(
                    det.getProductoId(),
                    ov.getAlmacenId(),
                    det.getCantidad(),
                    null,
                    "Despacho remisión " + savedRem.getFolio(),
                    ip
            );
            res.setEstado("DESPACHADA");
            reservaRepo.save(res);
        }

        ov.setEstado("DESPACHADA");
        ordenRepo.save(ov);

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "REMISION",
                savedRem.getId(),
                "CREATE",
                null,
                Map.of("folio", savedRem.getFolio(), "ordenVentaId", ov.getId()),
                ip
        );
        return toRemisionResponse(savedRem);
    }

    @Transactional(readOnly = true)
    public PageResponse<EnvioResponse> listarEnvios(int page, int size, String estatus) {
        authPort.requirePermission("VENTAS:ENVIO:READ");
        Specification<EnvioTransportista> spec = Specification.where((root, q, cb) -> cb.conjunction());
        if (!authPort.hasGlobalSedeAccess()) {
            UUID userClienteId = authPort.getCurrentUser().clienteId();
            if (userClienteId != null) {
                spec = spec.and((root, q, cb) -> {
                    var sub = q.subquery(UUID.class);
                    var rem = sub.from(Remision.class);
                    var ov = sub.from(OrdenVenta.class);
                    sub.select(rem.get("id")).where(
                            cb.equal(rem.get("ordenVentaId"), ov.get("id")),
                            cb.equal(ov.get("clienteId"), userClienteId)
                    );
                    return root.get("remisionId").in(sub);
                });
            } else {
                UUID sedeId = authPort.getCurrentUser().sedeId();
                if (sedeId == null) {
                    spec = spec.and((root, q, cb) -> cb.disjunction());
                } else {
                    spec = spec.and((root, q, cb) -> {
                        var sub = q.subquery(UUID.class);
                        var rem = sub.from(Remision.class);
                        var ov = sub.from(OrdenVenta.class);
                        var alm = sub.from(Almacen.class);
                        sub.select(rem.get("id")).where(
                                cb.equal(rem.get("ordenVentaId"), ov.get("id")),
                                cb.equal(ov.get("almacenId"), alm.get("id")),
                                cb.equal(alm.get("sedeId"), sedeId)
                        );
                        return root.get("remisionId").in(sub);
                    });
                }
            }
        }
        if (estatus != null && !estatus.isBlank()) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("estatus"), estatus.trim()));
        }
        return crudSupport.listarPaginado(envioRepo, spec, page, size, Sort.by("ultimaActualizacion").descending(), this::toEnvioResponse);
    }

    @Transactional
    public EnvioResponse actualizarEnvio(UUID id, EnvioUpdateRequest req, String ip) {
        authPort.requirePermission("VENTAS:ENVIO:UPDATE");
        EnvioTransportista envio = envioRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Envío no encontrado: " + id));
        Remision rem = remisionRepo.findById(envio.getRemisionId())
                .orElseThrow(() -> new ResourceNotFoundException("Remisión no encontrada: " + envio.getRemisionId()));
        OrdenVenta ov = ordenRepo.findById(rem.getOrdenVentaId())
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada: " + rem.getOrdenVentaId()));
        Almacen alm = almacenRepo.findById(ov.getAlmacenId())
                .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + ov.getAlmacenId()));
        authPort.requireSedeAccess(alm.getSedeId());

        String anterior = envio.getEstatus();
        if (req.numeroGuia() != null && !req.numeroGuia().isBlank()) {
            envio.setNumeroGuia(req.numeroGuia().trim());
        }
        envio.setEstatus(req.estatus().trim());
        EnvioTransportista saved = envioRepo.save(envio);

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "ENVIO_TRANSPORTISTA",
                saved.getId(),
                "UPDATE",
                Map.of("estatus", anterior),
                Map.of("estatus", saved.getEstatus()),
                ip
        );
        return toEnvioResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<FacturaResponse> listarFacturas(int page, int size, UUID clienteId, String estadoPago) {
        authPort.requirePermission("VENTAS:FACTURA:READ");
        Specification<Factura> spec = Specification.where((root, q, cb) -> cb.conjunction());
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
                        var ov = sub.from(OrdenVenta.class);
                        var alm = sub.from(Almacen.class);
                        sub.select(ov.get("id")).where(
                                cb.equal(ov.get("almacenId"), alm.get("id")),
                                cb.equal(alm.get("sedeId"), sedeId)
                        );
                        return root.get("ordenVentaId").in(sub);
                    });
                }
            }
        }
        if (clienteId != null && (authPort.hasGlobalSedeAccess() || userClienteId == null)) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("clienteId"), clienteId));
        }
        if (estadoPago != null && !estadoPago.isBlank()) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("estadoPago"), estadoPago.trim()));
        }
        return crudSupport.listarPaginado(facturaRepo, spec, page, size, Sort.by("fechaEmision").descending(), this::toFacturaResponse);
    }

    @Transactional
    public FacturaResponse emitirFactura(FacturaRequest req, String ip) {
        authPort.requirePermission("VENTAS:FACTURA:CREATE");
        OrdenVenta ov = ordenRepo.findByIdForUpdate(req.ordenVentaId())
                .orElseThrow(() -> new ResourceNotFoundException("Orden de venta no encontrada: " + req.ordenVentaId()));
        if (!"DESPACHADA".equals(ov.getEstado())) {
            throw new BusinessException("La orden debe estar DESPACHADA antes de emitir factura");
        }
        if (facturaRepo.findByOrdenVentaId(ov.getId()).isPresent()) {
            throw new BusinessException("La orden ya tiene una factura emitida");
        }
        Almacen alm = almacenRepo.findById(ov.getAlmacenId())
                .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + ov.getAlmacenId()));
        authPort.requireSedeAccess(alm.getSedeId());

        Factura fac = new Factura();
        fac.setFolioInterno(generarFolioFactura());
        fac.setOrdenVentaId(ov.getId());
        fac.setClienteId(ov.getClienteId());
        fac.setSubtotal(ov.getSubtotal().subtract(ov.getDescuentoTotal()));
        fac.setIva(ov.getImpuestosIva());
        fac.setTotal(ov.getTotal());
        fac.setEstadoPago("PENDIENTE");
        Factura saved = facturaRepo.save(fac);

        docOrigenService.registrarOEncontrar("FACTURA_VENTA", saved.getId(), saved.getFolioInterno());

        if ("CREDITO".equals(ov.getCondicionPago())) {
            Cliente c = clienteRepo.findByIdForUpdate(ov.getClienteId())
                    .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado: " + ov.getClienteId()));
            c.setCreditoComprometido(c.getCreditoComprometido().subtract(ov.getTotal()).max(BigDecimal.ZERO));
            c.setSaldoActual(c.getSaldoActual().add(ov.getTotal()));
            clienteRepo.save(c);
        }

        BigDecimal costoVentas = BigDecimal.ZERO;
        for (DetalleOrdenVenta det : detalleOrdenRepo.findByOrdenVentaId(ov.getId())) {
            BigDecimal costoUnit = productoRepo.findById(det.getProductoId())
                    .map(p -> p.getPrecioCompraBase() != null ? p.getPrecioCompraBase() : BigDecimal.ZERO)
                    .orElse(BigDecimal.ZERO);
            costoVentas = costoVentas.add(costoUnit.multiply(BigDecimal.valueOf(det.getCantidad())));
        }
        integracionContable.contabilizarFacturaVenta(
                saved.getId(), saved.getFolioInterno(),
                saved.getSubtotal(), saved.getIva(), saved.getTotal(), costoVentas, ip
        );

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "FACTURA",
                saved.getId(),
                "CREATE",
                null,
                Map.of("folioInterno", saved.getFolioInterno(), "total", saved.getTotal()),
                ip
        );
        return toFacturaResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<PagoClienteResponse> listarPagos(int page, int size, UUID facturaId) {
        authPort.requirePermission("VENTAS:PAGO:READ");
        Specification<PagoCliente> spec = Specification.where((root, q, cb) -> cb.conjunction());
        if (facturaId != null) {
            Factura fac = facturaRepo.findById(facturaId)
                    .orElseThrow(() -> new ResourceNotFoundException("Factura no encontrada: " + facturaId));
            authPort.requireClienteAccess(fac.getClienteId());
            if (authPort.getCurrentUser().clienteId() == null) {
                OrdenVenta ov = ordenRepo.findById(fac.getOrdenVentaId())
                        .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada: " + fac.getOrdenVentaId()));
                Almacen alm = almacenRepo.findById(ov.getAlmacenId())
                        .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + ov.getAlmacenId()));
                authPort.requireSedeAccess(alm.getSedeId());
            }
            spec = spec.and((root, q, cb) -> cb.equal(root.get("facturaId"), facturaId));
        } else if (!authPort.hasGlobalSedeAccess()) {
            UUID userClienteId = authPort.getCurrentUser().clienteId();
            if (userClienteId != null) {
                spec = spec.and((root, q, cb) -> {
                    var sub = q.subquery(UUID.class);
                    var fac = sub.from(Factura.class);
                    sub.select(fac.get("id")).where(cb.equal(fac.get("clienteId"), userClienteId));
                    return root.get("facturaId").in(sub);
                });
            } else {
                UUID sedeId = authPort.getCurrentUser().sedeId();
                if (sedeId == null) {
                    spec = spec.and((root, q, cb) -> cb.disjunction());
                } else {
                    spec = spec.and((root, q, cb) -> {
                        var sub = q.subquery(UUID.class);
                        var fac = sub.from(Factura.class);
                        var ov = sub.from(OrdenVenta.class);
                        var alm = sub.from(Almacen.class);
                        sub.select(fac.get("id")).where(
                                cb.equal(fac.get("ordenVentaId"), ov.get("id")),
                                cb.equal(ov.get("almacenId"), alm.get("id")),
                                cb.equal(alm.get("sedeId"), sedeId)
                        );
                        return root.get("facturaId").in(sub);
                    });
                }
            }
        }
        return crudSupport.listarPaginado(pagoRepo, spec, page, size, Sort.by("fechaPago").descending(), this::toPagoResponse);
    }

    @Transactional
    public PagoClienteResponse registrarPago(PagoClienteRequest req, String ip) {
        authPort.requirePermission("VENTAS:PAGO:CREATE");
        String key = req.idempotencyKey().trim();
        String metodo = req.metodoPago().trim();
        String ref = req.referencia() != null ? req.referencia().trim() : null;

        Optional<PagoCliente> existente = pagoRepo.findByIdempotencyKey(key);
        if (existente.isPresent()) {
            PagoCliente p = existente.get();
            Factura facExistente = facturaRepo.findById(p.getFacturaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Factura no encontrada: " + p.getFacturaId()));
            authPort.requireClienteAccess(facExistente.getClienteId());
            if (!p.getFacturaId().equals(req.facturaId())
                    || p.getMonto().compareTo(req.monto()) != 0
                    || !Objects.equals(p.getMetodoPago(), metodo)
                    || !Objects.equals(p.getReferencia(), ref)) {
                throw new BusinessException("La idempotencyKey ya fue usada con otro pago");
            }
            return toPagoResponse(p);
        }

        Factura fac = facturaRepo.findByIdForUpdate(req.facturaId())
                .orElseThrow(() -> new ResourceNotFoundException("Factura no encontrada: " + req.facturaId()));
        authPort.requireClienteAccess(fac.getClienteId());
        if (authPort.getCurrentUser().clienteId() == null) {
            OrdenVenta ov = ordenRepo.findById(fac.getOrdenVentaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada: " + fac.getOrdenVentaId()));
            Almacen alm = almacenRepo.findById(ov.getAlmacenId())
                    .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + ov.getAlmacenId()));
            authPort.requireSedeAccess(alm.getSedeId());
        }
        if ("PAGADA".equals(fac.getEstadoPago())) {
            throw new BusinessException("La factura ya está pagada en su totalidad");
        }

        BigDecimal pagadoPrevio = pagoRepo.findByFacturaId(fac.getId()).stream()
                .map(PagoCliente::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal nuevoPagado = pagadoPrevio.add(req.monto());
        if (nuevoPagado.compareTo(fac.getTotal()) > 0) {
            throw new BusinessException("El monto excede el saldo pendiente de la factura");
        }

        PagoCliente pago = new PagoCliente();
        pago.setFacturaId(fac.getId());
        pago.setUsuarioId(authPort.getCurrentUser().id());
        pago.setMonto(req.monto());
        pago.setMetodoPago(metodo);
        pago.setReferencia(ref);
        pago.setIdempotencyKey(key);
        PagoCliente savedPago = pagoRepo.save(pago);

        String refDoc = savedPago.getReferencia() != null ? savedPago.getReferencia() : savedPago.getId().toString();
        docOrigenService.registrarOEncontrar("PAGO_CLIENTE", savedPago.getId(), refDoc);

        fac.setEstadoPago(nuevoPagado.compareTo(fac.getTotal()) == 0 ? "PAGADA" : "PARCIAL");
        facturaRepo.save(fac);

        ordenRepo.findById(fac.getOrdenVentaId()).ifPresent(ov -> {
            if ("CREDITO".equals(ov.getCondicionPago())) {
                Cliente c = clienteRepo.findByIdForUpdate(fac.getClienteId())
                        .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado: " + fac.getClienteId()));
                c.setSaldoActual(c.getSaldoActual().subtract(req.monto()).max(BigDecimal.ZERO));
                clienteRepo.save(c);
            }
        });

        integracionContable.contabilizarPagoCliente(savedPago.getId(), refDoc, savedPago.getMonto(), ip);

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "PAGO_CLIENTE",
                savedPago.getId(),
                "CREATE",
                null,
                Map.of("facturaId", fac.getId(), "monto", savedPago.getMonto(), "estadoPago", fac.getEstadoPago()),
                ip
        );
        return toPagoResponse(savedPago);
    }

    private String generarFolioRemision() {
        String prefix = "REM-" + Year.now().getValue() + "-";
        String folio;
        do {
            folio = prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (remisionRepo.existsByFolio(folio));
        return folio;
    }

    private String generarFolioFactura() {
        String prefix = "FAC-" + Year.now().getValue() + "-";
        String folio;
        do {
            folio = prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (facturaRepo.existsByFolioInterno(folio));
        return folio;
    }

    private RemisionResponse toRemisionResponse(Remision r) {
        return new RemisionResponse(
                r.getId(), r.getFolio(), r.getOrdenVentaId(), r.getRutaEntregaId(),
                r.getFechaDespacho() != null ? r.getFechaDespacho().atOffset(ZoneOffset.UTC) : null
        );
    }

    private EnvioResponse toEnvioResponse(EnvioTransportista e) {
        return new EnvioResponse(
                e.getId(), e.getRemisionId(), e.getNumeroGuia(), e.getTransportista(), e.getEstatus(),
                e.getUltimaActualizacion() != null ? e.getUltimaActualizacion().atOffset(ZoneOffset.UTC) : null
        );
    }

    private FacturaResponse toFacturaResponse(Factura f) {
        return new FacturaResponse(
                f.getId(), f.getFolioInterno(), f.getOrdenVentaId(), f.getClienteId(),
                f.getFechaEmision() != null ? f.getFechaEmision().atOffset(ZoneOffset.UTC) : null,
                f.getSubtotal(), f.getIva(), f.getTotal(), f.getEstadoPago()
        );
    }

    private PagoClienteResponse toPagoResponse(PagoCliente p) {
        return new PagoClienteResponse(
                p.getId(), p.getFacturaId(), p.getUsuarioId(),
                p.getFechaPago() != null ? p.getFechaPago().atOffset(ZoneOffset.UTC) : null,
                p.getMonto(), p.getMetodoPago(), p.getReferencia()
        );
    }
}
