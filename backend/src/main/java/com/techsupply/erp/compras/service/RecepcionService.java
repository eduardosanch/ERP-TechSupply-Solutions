package com.techsupply.erp.compras.service;

import com.techsupply.erp.compras.api.dto.*;
import com.techsupply.erp.compras.domain.*;
import com.techsupply.erp.compras.repository.*;
import com.techsupply.erp.contabilidad.service.ContabilidadIntegracionService;
import com.techsupply.erp.inventario.service.StockService;
import com.techsupply.erp.maestra.domain.Almacen;
import com.techsupply.erp.maestra.repository.AlmacenRepository;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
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

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.*;

@Service
public class RecepcionService {

    private final RecepcionBienesRepository recepcionRepo;
    private final DetalleRecepcionRepository detalleRecepcionRepo;
    private final OrdenCompraRepository ocRepo;
    private final DetalleOrdenCompraRepository detalleOcRepo;
    private final RequisicionCompraRepository reqRepo;
    private final CuentaPorPagarRepository cxpRepo;
    private final AlmacenRepository almacenRepo;
    private final StockService stockService;
    private final ContabilidadIntegracionService integracionContable;
    private final AuthPort authPort;
    private final CrudSupport crudSupport;
    private final AuditLoggerPort auditLogger;

    public RecepcionService(RecepcionBienesRepository recepcionRepo,
                            DetalleRecepcionRepository detalleRecepcionRepo,
                            OrdenCompraRepository ocRepo,
                            DetalleOrdenCompraRepository detalleOcRepo,
                            RequisicionCompraRepository reqRepo,
                            CuentaPorPagarRepository cxpRepo,
                            AlmacenRepository almacenRepo,
                            StockService stockService,
                            ContabilidadIntegracionService integracionContable,
                            AuthPort authPort,
                            CrudSupport crudSupport,
                            AuditLoggerPort auditLogger) {
        this.recepcionRepo = recepcionRepo;
        this.detalleRecepcionRepo = detalleRecepcionRepo;
        this.ocRepo = ocRepo;
        this.detalleOcRepo = detalleOcRepo;
        this.reqRepo = reqRepo;
        this.cxpRepo = cxpRepo;
        this.almacenRepo = almacenRepo;
        this.stockService = stockService;
        this.integracionContable = integracionContable;
        this.authPort = authPort;
        this.crudSupport = crudSupport;
        this.auditLogger = auditLogger;
    }

    @Transactional(readOnly = true)
    public PageResponse<RecepcionResponse> listarRecepciones(int page, int size, String search) {
        authPort.requirePermission("COMPRAS:RECEPCION:READ");
        Specification<RecepcionBienes> spec = Specification
                .where(SearchSpecification.<RecepcionBienes>textSearch(search, "folio", "estadoCalidad"));
        if (!authPort.hasGlobalSedeAccess()) {
            UUID sedeId = authPort.getCurrentUser().sedeId();
            if (sedeId == null) {
                spec = spec.and((root, q, cb) -> cb.disjunction());
            } else {
                spec = spec.and((root, q, cb) -> {
                    var sub = q.subquery(UUID.class);
                    var almRoot = sub.from(Almacen.class);
                    sub.select(almRoot.get("id")).where(cb.equal(almRoot.get("sedeId"), sedeId));
                    return root.get("almacenId").in(sub);
                });
            }
        }
        return crudSupport.listarPaginado(recepcionRepo, spec, page, size, Sort.by("fechaRecepcion").descending(), this::toResponse);
    }

    @Transactional(readOnly = true)
    public PageResponse<CuentaPorPagarResponse> listarCuentasPorPagar(int page, int size, String estado) {
        authPort.requirePermission("COMPRAS:CXP:READ");
        Specification<CuentaPorPagar> spec = Specification.where((root, q, cb) -> cb.conjunction());
        if (estado != null && !estado.isBlank()) {
            String est = estado.trim().toUpperCase();
            spec = spec.and((root, q, cb) -> cb.equal(root.get("estado"), est));
        }
        return crudSupport.listarPaginado(cxpRepo, spec, page, size, Sort.by("fechaVencimiento").ascending(), this::toCxpResponse);
    }

    @Transactional
    public RecepcionResponse registrarRecepcion(RecepcionRequest req, String ip) {
        authPort.requirePermission("COMPRAS:RECEPCION:CREATE");

        Almacen almacen = almacenRepo.findById(req.almacenId())
                .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + req.almacenId()));
        if (!almacen.isActivo()) {
            throw new BusinessException("El almacén seleccionado está inactivo");
        }
        authPort.requireSedeAccess(almacen.getSedeId());

        String key = req.idempotencyKey().trim();
        String hash = calcularRequestHash(req);

        Optional<RecepcionBienes> existente = recepcionRepo.findByIdempotencyKey(key);
        if (existente.isPresent()) {
            RecepcionBienes prev = existente.get();
            if (!prev.getRequestHash().equals(hash)) {
                throw new BusinessException("La clave de idempotencia ya fue usada con una petición diferente");
            }
            return toResponse(prev);
        }

        OrdenCompra oc = ocRepo.findByIdForUpdate(req.ordenCompraId())
                .orElseThrow(() -> new ResourceNotFoundException("Orden de compra no encontrada: " + req.ordenCompraId()));
        if ("CANCELADA".equals(oc.getEstado()) || "RECIBIDA".equals(oc.getEstado())) {
            throw new BusinessException("La orden de compra no admite recepciones en estado " + oc.getEstado());
        }

        Map<UUID, DetalleOrdenCompra> mapaDetallesOc = new HashMap<>();
        for (DetalleOrdenCompra detOc : detalleOcRepo.findByOrdenCompraId(oc.getId())) {
            mapaDetallesOc.put(detOc.getId(), detOc);
        }

        int totalAceptada = 0;
        int totalRechazada = 0;
        BigDecimal montoAceptado = BigDecimal.ZERO;
        Set<UUID> vistos = new HashSet<>();

        for (DetalleRecepcionRequest d : req.detalles()) {
            if (!vistos.add(d.detalleOrdenCompraId())) {
                throw new BusinessException("Detalle de orden duplicado en la recepción");
            }
            DetalleOrdenCompra detOc = mapaDetallesOc.get(d.detalleOrdenCompraId());
            if (detOc == null) {
                throw new BusinessException("El detalle no pertenece a la orden de compra: " + d.detalleOrdenCompraId());
            }
            int recibida = d.cantidadAceptada() + d.cantidadRechazada();
            if (recibida <= 0) {
                throw new BusinessException("La cantidad recibida debe ser mayor a cero");
            }
            if (d.cantidadAceptada() > 0 && d.precioVerificado().compareTo(detOc.getPrecioUnitario()) != 0) {
                throw new BusinessException("El precio verificado (" + d.precioVerificado()
                        + ") no coincide con el precio pactado en la OC (" + detOc.getPrecioUnitario() + ")");
            }
            int yaAceptada = detalleRecepcionRepo.findByDetalleOrdenCompraId(detOc.getId()).stream()
                    .mapToInt(DetalleRecepcion::getCantidadAceptada)
                    .sum();
            int pendiente = detOc.getCantidad() - yaAceptada;
            if (d.cantidadAceptada() > pendiente) {
                throw new BusinessException("La cantidad aceptada supera lo pendiente por recibir (" + pendiente + ")");
            }
            totalAceptada += d.cantidadAceptada();
            totalRechazada += d.cantidadRechazada();
            montoAceptado = montoAceptado.add(d.precioVerificado().multiply(BigDecimal.valueOf(d.cantidadAceptada())));
        }

        String estadoGlobal = resolverEstadoCalidad(totalAceptada, totalRechazada);

        RecepcionBienes rec = new RecepcionBienes();
        rec.setFolio(generarFolio());
        rec.setOrdenCompraId(oc.getId());
        rec.setAlmacenId(almacen.getId());
        rec.setUsuarioId(authPort.getCurrentUser().id());
        rec.setIdempotencyKey(key);
        rec.setEstadoCalidad(estadoGlobal);
        rec.setObservaciones(req.observaciones());
        rec.setRequestHash(hash);

        RecepcionBienes saved = recepcionRepo.save(rec);

        for (DetalleRecepcionRequest d : req.detalles()) {
            int recibida = d.cantidadAceptada() + d.cantidadRechazada();
            DetalleRecepcion det = new DetalleRecepcion();
            det.setRecepcionId(saved.getId());
            det.setDetalleOrdenCompraId(d.detalleOrdenCompraId());
            det.setCantidadRecibida(recibida);
            det.setCantidadAceptada(d.cantidadAceptada());
            det.setCantidadRechazada(d.cantidadRechazada());
            det.setPrecioVerificado(d.precioVerificado());
            det.setEstadoCalidad(resolverEstadoCalidad(d.cantidadAceptada(), d.cantidadRechazada()));
            detalleRecepcionRepo.save(det);

            if (d.cantidadAceptada() > 0) {
                DetalleOrdenCompra detOc = mapaDetallesOc.get(d.detalleOrdenCompraId());
                stockService.ingresarStockPorRecepcion(
                        detOc.getProductoId(),
                        almacen.getId(),
                        d.cantidadAceptada(),
                        saved.getId(), saved.getFolio(),
                        ip
                );
            }
        }

        boolean completa = true;
        boolean algunaAceptada = false;
        for (DetalleOrdenCompra detOc : mapaDetallesOc.values()) {
            int aceptadaAcum = detalleRecepcionRepo.findByDetalleOrdenCompraId(detOc.getId()).stream()
                    .mapToInt(DetalleRecepcion::getCantidadAceptada)
                    .sum();
            if (aceptadaAcum > 0) {
                algunaAceptada = true;
            }
            if (aceptadaAcum < detOc.getCantidad()) {
                completa = false;
            }
        }
        if (completa) {
            oc.setEstado("RECIBIDA");
        } else if (algunaAceptada) {
            oc.setEstado("PARCIALMENTE_RECIBIDA");
        }
        ocRepo.save(oc);

        if (montoAceptado.compareTo(BigDecimal.ZERO) > 0) {
            CuentaPorPagar cxp = new CuentaPorPagar();
            cxp.setRecepcionId(saved.getId());
            cxp.setProveedorId(oc.getProveedorId());
            cxp.setMonto(montoAceptado);
            cxp.setSaldoPendiente(montoAceptado);
            cxp.setFechaVencimiento(LocalDate.now().plusDays(30));
            cxp.setEstado("PENDIENTE");
            cxpRepo.save(cxp);

            final BigDecimal montoEjercer = montoAceptado;
            if (oc.getRequisicionId() != null) {
                reqRepo.findById(oc.getRequisicionId()).ifPresent(rq ->
                        integracionContable.ejercerPresupuesto(
                                rq.getDepartamentoId(), montoEjercer, YearMonth.now(ZoneOffset.UTC)));
            }
            integracionContable.contabilizarRecepcionCompra(saved.getId(), saved.getFolio(), montoAceptado, ip);
        }

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "RECEPCION_BIENES",
                saved.getId(),
                "CREATE",
                null,
                Map.of("folio", saved.getFolio(), "estadoCalidad", saved.getEstadoCalidad(), "oc", oc.getFolio()),
                ip
        );
        return toResponse(saved);
    }

    private String generarFolio() {
        String prefix = "REC-" + Year.now().getValue() + "-";
        String folio;
        do {
            String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
            folio = prefix + suffix;
        } while (recepcionRepo.existsByFolio(folio));
        return folio;
    }

    private String resolverEstadoCalidad(int aceptada, int rechazada) {
        if (rechazada == 0) {
            return "ACEPTADA";
        }
        if (aceptada == 0) {
            return "RECHAZADA_MUELLE";
        }
        return "PARCIAL";
    }

    private String calcularRequestHash(RecepcionRequest req) {
        StringBuilder sb = new StringBuilder();
        sb.append(req.ordenCompraId()).append('|')
                .append(req.almacenId()).append('|')
                .append(Objects.toString(req.observaciones(), "").trim()).append('|');
        req.detalles().stream()
                .sorted(Comparator.comparing(DetalleRecepcionRequest::detalleOrdenCompraId))
                .forEach(d -> sb.append(d.detalleOrdenCompraId())
                        .append(':').append(d.cantidadAceptada())
                        .append(':').append(d.cantidadRechazada())
                        .append(':').append(d.precioVerificado().stripTrailingZeros().toPlainString())
                        .append(';'));
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(sb.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(64);
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    private RecepcionResponse toResponse(RecepcionBienes r) {
        List<DetalleRecepcionResponse> detalles = detalleRecepcionRepo.findByRecepcionId(r.getId()).stream()
                .map(d -> new DetalleRecepcionResponse(
                        d.getId(), d.getDetalleOrdenCompraId(), d.getCantidadRecibida(),
                        d.getCantidadAceptada(), d.getCantidadRechazada(), d.getPrecioVerificado(), d.getEstadoCalidad()
                ))
                .toList();
        return new RecepcionResponse(
                r.getId(), r.getFolio(), r.getOrdenCompraId(), r.getAlmacenId(),
                r.getUsuarioId(), r.getIdempotencyKey(), r.getEstadoCalidad(),
                r.getObservaciones(), r.getFechaRecepcion(), detalles
        );
    }

    private CuentaPorPagarResponse toCxpResponse(CuentaPorPagar c) {
        return new CuentaPorPagarResponse(
                c.getId(), c.getRecepcionId(), c.getProveedorId(),
                c.getMonto(), c.getSaldoPendiente(), c.getFechaVencimiento(), c.getEstado()
        );
    }
}
