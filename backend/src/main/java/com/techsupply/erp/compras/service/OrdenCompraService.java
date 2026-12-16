package com.techsupply.erp.compras.service;

import com.techsupply.erp.compras.api.dto.*;
import com.techsupply.erp.compras.domain.DetalleOrdenCompra;
import com.techsupply.erp.compras.domain.DetalleRequisicion;
import com.techsupply.erp.compras.domain.HistorialPrecioProveedor;
import com.techsupply.erp.compras.domain.OrdenCompra;
import com.techsupply.erp.compras.domain.RequisicionCompra;
import com.techsupply.erp.compras.repository.DetalleOrdenCompraRepository;
import com.techsupply.erp.compras.repository.DetalleRequisicionRepository;
import com.techsupply.erp.compras.repository.HistorialPrecioProveedorRepository;
import com.techsupply.erp.compras.repository.OrdenCompraRepository;
import com.techsupply.erp.compras.repository.RequisicionAutomaticaActivaRepository;
import com.techsupply.erp.compras.repository.RequisicionCompraRepository;
import com.techsupply.erp.contabilidad.service.ContabilidadIntegracionService;
import com.techsupply.erp.maestra.domain.Departamento;
import com.techsupply.erp.maestra.domain.Producto;
import com.techsupply.erp.maestra.domain.Proveedor;
import com.techsupply.erp.maestra.repository.DepartamentoRepository;
import com.techsupply.erp.maestra.repository.ProductoRepository;
import com.techsupply.erp.maestra.repository.ProveedorRepository;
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
import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.*;

@Service
public class OrdenCompraService {

    private final OrdenCompraRepository ocRepo;
    private final DetalleOrdenCompraRepository detalleRepo;
    private final RequisicionCompraRepository reqRepo;
    private final DetalleRequisicionRepository detReqRepo;
    private final DepartamentoRepository deptoRepo;
    private final ProveedorRepository proveedorRepo;
    private final ProductoRepository productoRepo;
    private final HistorialPrecioProveedorRepository historialRepo;
    private final RequisicionAutomaticaActivaRepository autoReqRepo;
    private final ContabilidadIntegracionService integracionContable;
    private final AuthPort authPort;
    private final CrudSupport crudSupport;
    private final AuditLoggerPort auditLogger;

    public OrdenCompraService(OrdenCompraRepository ocRepo,
                              DetalleOrdenCompraRepository detalleRepo,
                              RequisicionCompraRepository reqRepo,
                              DetalleRequisicionRepository detReqRepo,
                              DepartamentoRepository deptoRepo,
                              ProveedorRepository proveedorRepo,
                              ProductoRepository productoRepo,
                              HistorialPrecioProveedorRepository historialRepo,
                              RequisicionAutomaticaActivaRepository autoReqRepo,
                              ContabilidadIntegracionService integracionContable,
                              AuthPort authPort,
                              CrudSupport crudSupport,
                              AuditLoggerPort auditLogger) {
        this.ocRepo = ocRepo;
        this.detalleRepo = detalleRepo;
        this.reqRepo = reqRepo;
        this.detReqRepo = detReqRepo;
        this.deptoRepo = deptoRepo;
        this.proveedorRepo = proveedorRepo;
        this.productoRepo = productoRepo;
        this.historialRepo = historialRepo;
        this.autoReqRepo = autoReqRepo;
        this.integracionContable = integracionContable;
        this.authPort = authPort;
        this.crudSupport = crudSupport;
        this.auditLogger = auditLogger;
    }

    @Transactional(readOnly = true)
    public PageResponse<OrdenCompraResponse> listar(int page, int size, String search, String estado) {
        authPort.requirePermission("COMPRAS:ORDEN:READ");
        Specification<OrdenCompra> spec = Specification
                .where(SearchSpecification.<OrdenCompra>textSearch(search, "folio", "estado"));
        if (estado != null && !estado.isBlank()) {
            String est = estado.trim().toUpperCase();
            spec = spec.and((root, q, cb) -> cb.equal(root.get("estado"), est));
        }
        if (!authPort.hasGlobalSedeAccess()) {
            UUID sedeId = authPort.getCurrentUser().sedeId();
            if (sedeId == null) {
                spec = spec.and((root, q, cb) -> cb.disjunction());
            } else {
                List<UUID> deptIds = deptoRepo.findBySedeId(sedeId).stream()
                        .map(Departamento::getId)
                        .toList();
                if (deptIds.isEmpty()) {
                    spec = spec.and((root, q, cb) -> cb.disjunction());
                } else {
                    spec = spec.and((root, q, cb) -> {
                        var sub = q.subquery(UUID.class);
                        var rqRoot = sub.from(RequisicionCompra.class);
                        sub.select(rqRoot.get("id")).where(rqRoot.get("departamentoId").in(deptIds));
                        return root.get("requisicionId").in(sub);
                    });
                }
            }
        }
        return crudSupport.listarPaginado(ocRepo, spec, page, size, Sort.by("fechaEmision").descending(), this::toResponse);
    }

    @Transactional(readOnly = true)
    public OrdenCompraResponse obtener(UUID id) {
        authPort.requirePermission("COMPRAS:ORDEN:READ");
        OrdenCompra oc = ocRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden de compra no encontrada: " + id));
        validarAccesoSede(oc);
        return toResponse(oc);
    }

    @Transactional(readOnly = true)
    public List<HistorialPrecioProveedor> consultarHistorialPrecios(UUID proveedorId, UUID productoId) {
        authPort.requirePermission("COMPRAS:ORDEN:READ");
        return historialRepo.findByProveedorIdAndProductoIdOrderByFechaVigenciaDesc(proveedorId, productoId);
    }

    @Transactional
    public OrdenCompraResponse crear(OrdenCompraRequest req, String ip) {
        authPort.requirePermission("COMPRAS:ORDEN:CREATE");

        if (req.requisicionId() == null) {
            throw new BusinessException("Toda orden de compra debe originarse de una requisición aprobada");
        }

        Proveedor proveedor = proveedorRepo.findById(req.proveedorId())
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado: " + req.proveedorId()));
        if (!proveedor.isActivo()) {
            throw new BusinessException("El proveedor seleccionado está inactivo");
        }
        if (req.fechaEntregaEsperada().isBefore(LocalDate.now())) {
            throw new BusinessException("La fecha de entrega esperada no puede estar en el pasado");
        }

        RequisicionCompra rq = reqRepo.findById(req.requisicionId())
                .orElseThrow(() -> new ResourceNotFoundException("Requisición no encontrada: " + req.requisicionId()));
        Departamento depto = deptoRepo.findById(rq.getDepartamentoId())
                .orElseThrow(() -> new ResourceNotFoundException("Departamento no encontrado: " + rq.getDepartamentoId()));
        authPort.requireSedeAccess(depto.getSedeId());
        if (!"APROBADA".equals(rq.getEstado())) {
            throw new BusinessException("La requisición debe estar en estado APROBADA para convertirse en OC");
        }

        Map<UUID, Integer> reqCantidades = new HashMap<>();
        BigDecimal estimadoPrevio = BigDecimal.ZERO;
        for (DetalleRequisicion dr : detReqRepo.findByRequisicionId(rq.getId())) {
            reqCantidades.put(dr.getProductoId(), dr.getCantidadSolicitada());
        }

        Set<UUID> productosVistos = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;
        for (DetalleOrdenCompraRequest d : req.detalles()) {
            if (!productosVistos.add(d.productoId())) {
                throw new BusinessException("Producto duplicado en la orden de compra: " + d.productoId());
            }
            Integer maxSolicitado = reqCantidades.get(d.productoId());
            if (maxSolicitado == null) {
                throw new BusinessException("El producto no pertenece a la requisición aprobada: " + d.productoId());
            }
            if (d.cantidad() > maxSolicitado) {
                throw new BusinessException("La cantidad ordenada excede la solicitada en la requisición para el producto: " + d.productoId());
            }
            Producto p = productoRepo.findById(d.productoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + d.productoId()));
            if (!p.isActivo()) {
                throw new BusinessException("El producto está inactivo: " + p.getSku());
            }
            if (p.getPrecioCompraBase() != null) {
                estimadoPrevio = estimadoPrevio.add(
                        p.getPrecioCompraBase().multiply(BigDecimal.valueOf(maxSolicitado)));
            }
            total = total.add(d.precioUnitario().multiply(BigDecimal.valueOf(d.cantidad())));
        }

        integracionContable.ajustarCompromiso(
                rq.getDepartamentoId(), estimadoPrevio, total, YearMonth.now(ZoneOffset.UTC));

        rq.setEstado("CONVERTIDA");
        reqRepo.save(rq);
        autoReqRepo.deleteByRequisicionId(rq.getId());

        OrdenCompra oc = new OrdenCompra();
        oc.setFolio(generarFolio());
        oc.setRequisicionId(req.requisicionId());
        oc.setProveedorId(req.proveedorId());
        oc.setCompradorId(authPort.getCurrentUser().id());
        oc.setFechaEntregaEsperada(req.fechaEntregaEsperada());
        oc.setTotal(total);
        oc.setEstado("EMITIDA");

        OrdenCompra saved = ocRepo.save(oc);
        for (DetalleOrdenCompraRequest d : req.detalles()) {
            DetalleOrdenCompra det = new DetalleOrdenCompra();
            det.setOrdenCompraId(saved.getId());
            det.setProductoId(d.productoId());
            det.setCantidad(d.cantidad());
            det.setPrecioUnitario(d.precioUnitario());
            det.setSubtotal(d.precioUnitario().multiply(BigDecimal.valueOf(d.cantidad())));
            detalleRepo.save(det);

            HistorialPrecioProveedor hist = new HistorialPrecioProveedor();
            hist.setProveedorId(req.proveedorId());
            hist.setProductoId(d.productoId());
            hist.setPrecio(d.precioUnitario());
            hist.setFechaVigencia(LocalDate.now());
            historialRepo.save(hist);
        }

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "ORDEN_COMPRA",
                saved.getId(),
                "CREATE",
                null,
                Map.of("folio", saved.getFolio(), "total", saved.getTotal(), "estado", saved.getEstado()),
                ip
        );
        return toResponse(saved);
    }

    @Transactional
    public void cancelar(UUID id, String ip) {
        authPort.requirePermission("COMPRAS:ORDEN:DELETE");
        OrdenCompra oc = ocRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden de compra no encontrada: " + id));
        validarAccesoSede(oc);
        if (!"EMITIDA".equals(oc.getEstado())) {
            throw new BusinessException("Solo se pueden cancelar órdenes en estado EMITIDA");
        }
        if (oc.getRequisicionId() != null) {
            reqRepo.findById(oc.getRequisicionId()).ifPresent(rq ->
                    integracionContable.liberarCompromiso(
                            rq.getDepartamentoId(), oc.getTotal(), YearMonth.now(ZoneOffset.UTC)));
        }
        oc.setEstado("CANCELADA");
        ocRepo.save(oc);
        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "ORDEN_COMPRA",
                oc.getId(),
                "CANCEL",
                Map.of("estado", "EMITIDA"),
                Map.of("estado", "CANCELADA"),
                ip
        );
    }

    private void validarAccesoSede(OrdenCompra oc) {
        if (oc.getRequisicionId() == null) {
            if (!authPort.hasGlobalSedeAccess()) {
                throw new BusinessException("Acceso restringido a órdenes sin requisición asociada");
            }
            return;
        }
        RequisicionCompra rq = reqRepo.findById(oc.getRequisicionId())
                .orElseThrow(() -> new ResourceNotFoundException("Requisición no encontrada: " + oc.getRequisicionId()));
        Departamento depto = deptoRepo.findById(rq.getDepartamentoId())
                .orElseThrow(() -> new ResourceNotFoundException("Departamento no encontrado: " + rq.getDepartamentoId()));
        authPort.requireSedeAccess(depto.getSedeId());
    }

    private String generarFolio() {
        String prefix = "OC-" + Year.now().getValue() + "-";
        String folio;
        do {
            String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
            folio = prefix + suffix;
        } while (ocRepo.existsByFolio(folio));
        return folio;
    }

    private OrdenCompraResponse toResponse(OrdenCompra oc) {
        List<DetalleOrdenCompraResponse> detalles = detalleRepo.findByOrdenCompraId(oc.getId()).stream()
                .map(d -> new DetalleOrdenCompraResponse(d.getId(), d.getProductoId(), d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal()))
                .toList();
        return new OrdenCompraResponse(
                oc.getId(), oc.getFolio(), oc.getRequisicionId(), oc.getProveedorId(),
                oc.getCompradorId(), oc.getFechaEmision(), oc.getFechaEntregaEsperada(),
                oc.getTotal(), oc.getEstado(), detalles
        );
    }
}
