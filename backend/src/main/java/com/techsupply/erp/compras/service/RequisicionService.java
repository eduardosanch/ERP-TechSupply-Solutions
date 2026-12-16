package com.techsupply.erp.compras.service;

import com.techsupply.erp.compras.api.dto.*;
import com.techsupply.erp.compras.domain.DetalleRequisicion;
import com.techsupply.erp.compras.domain.RequisicionCompra;
import com.techsupply.erp.compras.repository.DetalleRequisicionRepository;
import com.techsupply.erp.compras.repository.RequisicionAutomaticaActivaRepository;
import com.techsupply.erp.compras.repository.RequisicionCompraRepository;
import com.techsupply.erp.contabilidad.service.ContabilidadIntegracionService;
import com.techsupply.erp.maestra.domain.Almacen;
import com.techsupply.erp.maestra.domain.Departamento;
import com.techsupply.erp.maestra.domain.Producto;
import com.techsupply.erp.maestra.repository.AlmacenRepository;
import com.techsupply.erp.maestra.repository.DepartamentoRepository;
import com.techsupply.erp.maestra.repository.ProductoRepository;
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
import java.time.Year;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.*;

@Service
public class RequisicionService {

    private final RequisicionCompraRepository reqRepo;
    private final DetalleRequisicionRepository detalleRepo;
    private final DepartamentoRepository deptoRepo;
    private final AlmacenRepository almacenRepo;
    private final ProductoRepository productoRepo;
    private final RequisicionAutomaticaActivaRepository autoReqRepo;
    private final ContabilidadIntegracionService integracionContable;
    private final AuthPort authPort;
    private final CrudSupport crudSupport;
    private final AuditLoggerPort auditLogger;

    public RequisicionService(RequisicionCompraRepository reqRepo,
                              DetalleRequisicionRepository detalleRepo,
                              DepartamentoRepository deptoRepo,
                              AlmacenRepository almacenRepo,
                              ProductoRepository productoRepo,
                              RequisicionAutomaticaActivaRepository autoReqRepo,
                              ContabilidadIntegracionService integracionContable,
                              AuthPort authPort,
                              CrudSupport crudSupport,
                              AuditLoggerPort auditLogger) {
        this.reqRepo = reqRepo;
        this.detalleRepo = detalleRepo;
        this.deptoRepo = deptoRepo;
        this.almacenRepo = almacenRepo;
        this.productoRepo = productoRepo;
        this.autoReqRepo = autoReqRepo;
        this.integracionContable = integracionContable;
        this.authPort = authPort;
        this.crudSupport = crudSupport;
        this.auditLogger = auditLogger;
    }

    @Transactional(readOnly = true)
    public PageResponse<RequisicionResponse> listar(int page, int size, String search, String estado) {
        authPort.requirePermission("COMPRAS:REQUISICION:READ");
        Specification<RequisicionCompra> spec = Specification
                .where(SearchSpecification.<RequisicionCompra>textSearch(search, "folio", "estado", "origen", "justificacion"));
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
                    spec = spec.and((root, q, cb) -> root.get("departamentoId").in(deptIds));
                }
            }
        }
        return crudSupport.listarPaginado(reqRepo, spec, page, size, Sort.by("fecha").descending(), this::toResponse);
    }

    @Transactional(readOnly = true)
    public RequisicionResponse obtener(UUID id) {
        authPort.requirePermission("COMPRAS:REQUISICION:READ");
        RequisicionCompra r = reqRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Requisición no encontrada: " + id));
        Departamento depto = deptoRepo.findById(r.getDepartamentoId())
                .orElseThrow(() -> new ResourceNotFoundException("Departamento no encontrado: " + r.getDepartamentoId()));
        authPort.requireSedeAccess(depto.getSedeId());
        return toResponse(r);
    }

    @Transactional
    public RequisicionResponse crear(RequisicionRequest req, String ip) {
        authPort.requirePermission("COMPRAS:REQUISICION:CREATE");

        Departamento depto = deptoRepo.findById(req.departamentoId())
                .orElseThrow(() -> new ResourceNotFoundException("Departamento no encontrado: " + req.departamentoId()));
        if (!depto.isActivo()) {
            throw new BusinessException("El departamento seleccionado está inactivo");
        }
        authPort.requireSedeAccess(depto.getSedeId());

        if ("AUTOMATICA".equals(req.origen()) && req.almacenId() == null) {
            throw new BusinessException("Una requisición AUTOMATICA requiere almacenId");
        }
        if (req.almacenId() != null) {
            Almacen alm = almacenRepo.findById(req.almacenId())
                    .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + req.almacenId()));
            if (!alm.isActivo()) {
                throw new BusinessException("El almacén seleccionado está inactivo");
            }
            authPort.requireSedeAccess(alm.getSedeId());
        }

        Set<UUID> productosVistos = new HashSet<>();
        for (DetalleRequisicionRequest d : req.detalles()) {
            if (!productosVistos.add(d.productoId())) {
                throw new BusinessException("Producto duplicado en la requisición: " + d.productoId());
            }
            Producto p = productoRepo.findById(d.productoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + d.productoId()));
            if (!p.isActivo()) {
                throw new BusinessException("El producto está inactivo: " + p.getSku());
            }
        }

        RequisicionCompra entity = new RequisicionCompra();
        entity.setFolio(generarFolio());
        entity.setDepartamentoId(req.departamentoId());
        entity.setSolicitanteId(authPort.getCurrentUser().id());
        entity.setAlmacenId(req.almacenId());
        entity.setOrigen(req.origen());
        entity.setEstado("PENDIENTE");
        entity.setJustificacion(req.justificacion().trim());

        RequisicionCompra saved = reqRepo.save(entity);
        for (DetalleRequisicionRequest d : req.detalles()) {
            DetalleRequisicion det = new DetalleRequisicion();
            det.setRequisicionId(saved.getId());
            det.setProductoId(d.productoId());
            det.setCantidadSolicitada(d.cantidadSolicitada());
            detalleRepo.save(det);
        }

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "REQUISICION_COMPRA",
                saved.getId(),
                "CREATE",
                null,
                Map.of("folio", saved.getFolio(), "estado", saved.getEstado()),
                ip
        );
        return toResponse(saved);
    }

    @Transactional
    public RequisicionResponse aprobar(UUID id, String ip) {
        authPort.requirePermission("COMPRAS:REQUISICION:APPROVE");
        RequisicionCompra r = reqRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Requisición no encontrada: " + id));
        Departamento depto = deptoRepo.findById(r.getDepartamentoId())
                .orElseThrow(() -> new ResourceNotFoundException("Departamento no encontrado: " + r.getDepartamentoId()));
        authPort.requireSedeAccess(depto.getSedeId());
        if (!"PENDIENTE".equals(r.getEstado())) {
            throw new BusinessException("Solo se pueden aprobar requisiciones en estado PENDIENTE");
        }

        BigDecimal montoEstimado = BigDecimal.ZERO;
        for (DetalleRequisicion det : detalleRepo.findByRequisicionId(r.getId())) {
            Producto p = productoRepo.findById(det.getProductoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + det.getProductoId()));
            if (p.getPrecioCompraBase() != null) {
                montoEstimado = montoEstimado.add(
                        p.getPrecioCompraBase().multiply(BigDecimal.valueOf(det.getCantidadSolicitada())));
            }
        }
        integracionContable.comprometerPresupuesto(r.getDepartamentoId(), montoEstimado, YearMonth.now(ZoneOffset.UTC));

        String anterior = r.getEstado();
        r.setEstado("APROBADA");
        RequisicionCompra saved = reqRepo.save(r);
        autoReqRepo.deleteByRequisicionId(saved.getId());
        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "REQUISICION_COMPRA",
                saved.getId(),
                "APPROVE",
                Map.of("estado", anterior),
                Map.of("estado", "APROBADA", "montoComprometido", montoEstimado),
                ip
        );
        return toResponse(saved);
    }

    @Transactional
    public RequisicionResponse rechazar(UUID id, RechazarRequisicionRequest req, String ip) {
        authPort.requirePermission("COMPRAS:REQUISICION:APPROVE");
        RequisicionCompra r = reqRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Requisición no encontrada: " + id));
        Departamento depto = deptoRepo.findById(r.getDepartamentoId())
                .orElseThrow(() -> new ResourceNotFoundException("Departamento no encontrado: " + r.getDepartamentoId()));
        authPort.requireSedeAccess(depto.getSedeId());
        if (!"PENDIENTE".equals(r.getEstado())) {
            throw new BusinessException("Solo se pueden rechazar requisiciones en estado PENDIENTE");
        }
        String anterior = r.getEstado();
        r.setEstado("RECHAZADA");
        r.setMotivoRechazo(req.motivoRechazo().trim());
        RequisicionCompra saved = reqRepo.save(r);
        autoReqRepo.deleteByRequisicionId(saved.getId());
        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "REQUISICION_COMPRA",
                saved.getId(),
                "REJECT",
                Map.of("estado", anterior),
                Map.of("estado", "RECHAZADA", "motivoRechazo", saved.getMotivoRechazo()),
                ip
        );
        return toResponse(saved);
    }

    private String generarFolio() {
        String prefix = "REQ-" + Year.now().getValue() + "-";
        String folio;
        do {
            String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
            folio = prefix + suffix;
        } while (reqRepo.existsByFolio(folio));
        return folio;
    }

    private RequisicionResponse toResponse(RequisicionCompra r) {
        List<DetalleRequisicionResponse> detalles = detalleRepo.findByRequisicionId(r.getId()).stream()
                .map(d -> new DetalleRequisicionResponse(d.getId(), d.getProductoId(), d.getCantidadSolicitada()))
                .toList();
        return new RequisicionResponse(
                r.getId(), r.getFolio(), r.getDepartamentoId(), r.getSolicitanteId(),
                r.getAlmacenId(), r.getOrigen(), r.getEstado(), r.getJustificacion(),
                r.getMotivoRechazo(), r.getFecha(), detalles
        );
    }
}
