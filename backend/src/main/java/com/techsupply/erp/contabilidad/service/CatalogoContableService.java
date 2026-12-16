package com.techsupply.erp.contabilidad.service;

import com.techsupply.erp.contabilidad.api.dto.*;
import com.techsupply.erp.contabilidad.domain.CuentaContable;
import com.techsupply.erp.contabilidad.domain.PeriodoContable;
import com.techsupply.erp.contabilidad.domain.PresupuestoDepartamento;
import com.techsupply.erp.contabilidad.repository.CuentaContableRepository;
import com.techsupply.erp.contabilidad.repository.PeriodoContableRepository;
import com.techsupply.erp.contabilidad.repository.PresupuestoDepartamentoRepository;
import com.techsupply.erp.maestra.domain.Departamento;
import com.techsupply.erp.maestra.repository.DepartamentoRepository;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.crud.CrudSupport;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.exception.ResourceNotFoundException;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.web.PageResponse;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class CatalogoContableService {

    private static final Set<String> TIPOS_VALIDOS = Set.of("ACTIVO", "PASIVO", "CAPITAL", "INGRESO", "EGRESO");
    private static final Set<String> NATURALEZAS_VALIDAS = Set.of("DEUDORA", "ACREEDORA");

    private final CuentaContableRepository cuentaRepo;
    private final PeriodoContableRepository periodoRepo;
    private final PresupuestoDepartamentoRepository presupuestoRepo;
    private final DepartamentoRepository deptoRepo;
    private final AuthPort authPort;
    private final CrudSupport crudSupport;
    private final AuditLoggerPort auditLogger;

    public CatalogoContableService(CuentaContableRepository cuentaRepo,
                                   PeriodoContableRepository periodoRepo,
                                   PresupuestoDepartamentoRepository presupuestoRepo,
                                   DepartamentoRepository deptoRepo,
                                   AuthPort authPort,
                                   CrudSupport crudSupport,
                                   AuditLoggerPort auditLogger) {
        this.cuentaRepo = cuentaRepo;
        this.periodoRepo = periodoRepo;
        this.presupuestoRepo = presupuestoRepo;
        this.deptoRepo = deptoRepo;
        this.authPort = authPort;
        this.crudSupport = crudSupport;
        this.auditLogger = auditLogger;
    }

    @Transactional(readOnly = true)
    public PageResponse<CuentaContableResponse> listarCuentas(int page, int size, String tipo) {
        authPort.requirePermission("CONTABILIDAD:CUENTA:READ");
        Specification<CuentaContable> spec = Specification.where((root, q, cb) -> cb.conjunction());
        if (tipo != null && !tipo.isBlank()) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("tipo"), tipo.trim()));
        }
        return crudSupport.listarPaginado(cuentaRepo, spec, page, size, Sort.by("codigo").ascending(), this::toCuentaResponse);
    }

    @Transactional
    public CuentaContableResponse crearCuenta(CuentaContableRequest req, String ip) {
        authPort.requirePermission("CONTABILIDAD:CUENTA:CREATE");
        String codigo = req.codigo().trim();
        if (cuentaRepo.existsByCodigo(codigo)) {
            throw new BusinessException("Ya existe una cuenta contable con código " + codigo);
        }
        String tipo = req.tipo().trim();
        if (!TIPOS_VALIDOS.contains(tipo)) {
            throw new BusinessException("Tipo de cuenta inválido: " + tipo);
        }
        String nat = req.naturaleza().trim();
        if (!NATURALEZAS_VALIDAS.contains(nat)) {
            throw new BusinessException("Naturaleza inválida: " + nat);
        }
        if (req.cuentaPadreId() != null && !cuentaRepo.existsById(req.cuentaPadreId())) {
            throw new ResourceNotFoundException("Cuenta padre no encontrada: " + req.cuentaPadreId());
        }

        CuentaContable c = new CuentaContable();
        c.setCodigo(codigo);
        c.setNombre(req.nombre().trim());
        c.setTipo(tipo);
        c.setNaturaleza(nat);
        c.setNivel(req.nivel());
        c.setCuentaPadreId(req.cuentaPadreId());
        c.setActivo(true);
        CuentaContable saved = cuentaRepo.save(c);

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "CUENTA_CONTABLE",
                saved.getId(),
                "CREATE",
                null,
                Map.of("codigo", saved.getCodigo(), "nombre", saved.getNombre()),
                ip
        );
        return toCuentaResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<PeriodoContableResponse> listarPeriodos(int page, int size) {
        authPort.requirePermission("CONTABILIDAD:PERIODO:READ");
        Specification<PeriodoContable> spec = Specification.where((root, q, cb) -> cb.conjunction());
        Sort sort = Sort.by(Sort.Order.desc("anio"), Sort.Order.desc("mes"));
        return crudSupport.listarPaginado(periodoRepo, spec, page, size, sort, this::toPeriodoResponse);
    }

    @Transactional
    public PeriodoContableResponse abrirPeriodo(PeriodoContableRequest req, String ip) {
        authPort.requirePermission("CONTABILIDAD:PERIODO:CREATE");
        if (periodoRepo.findByAnioAndMes(req.anio(), req.mes()).isPresent()) {
            throw new BusinessException("El periodo " + req.anio() + "-" + req.mes() + " ya existe");
        }
        PeriodoContable p = new PeriodoContable();
        p.setAnio(req.anio());
        p.setMes(req.mes());
        p.setEstado("ABIERTO");
        PeriodoContable saved = periodoRepo.save(p);

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "PERIODO_CONTABLE",
                saved.getId(),
                "CREATE",
                null,
                Map.of("anio", saved.getAnio(), "mes", saved.getMes(), "estado", saved.getEstado()),
                ip
        );
        return toPeriodoResponse(saved);
    }

    @Transactional
    public PeriodoContableResponse cerrarPeriodo(UUID id, String ip) {
        authPort.requirePermission("CONTABILIDAD:PERIODO:UPDATE");
        PeriodoContable p = periodoRepo.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Periodo contable no encontrado: " + id));
        if ("CERRADO".equals(p.getEstado())) {
            throw new BusinessException("El periodo ya está cerrado");
        }
        p.setEstado("CERRADO");
        PeriodoContable saved = periodoRepo.save(p);

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "PERIODO_CONTABLE",
                saved.getId(),
                "CLOSE",
                Map.of("estado", "ABIERTO"),
                Map.of("estado", "CERRADO"),
                ip
        );
        return toPeriodoResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<PresupuestoResponse> listarPresupuestos(int page, int size, Integer anio, Integer mes) {
        authPort.requirePermission("CONTABILIDAD:PRESUPUESTO:READ");
        Specification<PresupuestoDepartamento> spec = Specification.where((root, q, cb) -> cb.conjunction());
        if (anio != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("anio"), anio));
        }
        if (mes != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("mes"), mes));
        }
        if (!authPort.hasGlobalSedeAccess()) {
            UUID sedeId = authPort.getCurrentUser().sedeId();
            if (sedeId == null) {
                spec = spec.and((root, q, cb) -> cb.disjunction());
            } else {
                spec = spec.and((root, q, cb) -> {
                    var sub = q.subquery(UUID.class);
                    var dep = sub.from(Departamento.class);
                    sub.select(dep.get("id")).where(cb.equal(dep.get("sedeId"), sedeId));
                    return root.get("departamentoId").in(sub);
                });
            }
        }
        Sort sort = Sort.by(Sort.Order.desc("anio"), Sort.Order.desc("mes"));
        return crudSupport.listarPaginado(presupuestoRepo, spec, page, size, sort, this::toPresupuestoResponse);
    }

    @Transactional
    public PresupuestoResponse asignarPresupuesto(PresupuestoRequest req, String ip) {
        authPort.requirePermission("CONTABILIDAD:PRESUPUESTO:CREATE");
        Departamento depto = deptoRepo.findById(req.departamentoId())
                .orElseThrow(() -> new ResourceNotFoundException("Departamento no encontrado: " + req.departamentoId()));
        authPort.requireSedeAccess(depto.getSedeId());

        Optional<PresupuestoDepartamento> existente = presupuestoRepo.findByDepartamentoIdAndAnioAndMes(
                req.departamentoId(), req.anio(), req.mes()
        );
        PresupuestoDepartamento p;
        if (existente.isPresent()) {
            p = presupuestoRepo.findByIdForUpdate(existente.get().getId()).orElseThrow();
            BigDecimal utilizado = p.getMontoComprometido().add(p.getMontoEjercido());
            if (req.montoAsignado().compareTo(utilizado) < 0) {
                throw new BusinessException("El monto asignado no puede ser menor al comprometido + ejercido (" + utilizado + ")");
            }
            p.setMontoAsignado(req.montoAsignado());
        } else {
            p = new PresupuestoDepartamento();
            p.setDepartamentoId(req.departamentoId());
            p.setAnio(req.anio());
            p.setMes(req.mes());
            p.setMontoAsignado(req.montoAsignado());
            p.setMontoComprometido(BigDecimal.ZERO);
            p.setMontoEjercido(BigDecimal.ZERO);
        }
        PresupuestoDepartamento saved = presupuestoRepo.save(p);

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "PRESUPUESTO_DEPARTAMENTO",
                saved.getId(),
                "UPSERT",
                null,
                Map.of("departamentoId", saved.getDepartamentoId(), "anio", saved.getAnio(), "mes", saved.getMes(), "montoAsignado", saved.getMontoAsignado()),
                ip
        );
        return toPresupuestoResponse(saved);
    }

    private CuentaContableResponse toCuentaResponse(CuentaContable c) {
        return new CuentaContableResponse(
                c.getId(), c.getCodigo(), c.getNombre(), c.getTipo(),
                c.getNaturaleza(), c.getNivel(), c.getCuentaPadreId(), c.isActivo()
        );
    }

    private PeriodoContableResponse toPeriodoResponse(PeriodoContable p) {
        return new PeriodoContableResponse(p.getId(), p.getAnio(), p.getMes(), p.getEstado());
    }

    private PresupuestoResponse toPresupuestoResponse(PresupuestoDepartamento p) {
        BigDecimal disponible = p.getMontoAsignado().subtract(p.getMontoComprometido()).subtract(p.getMontoEjercido());
        return new PresupuestoResponse(
                p.getId(), p.getDepartamentoId(), p.getAnio(), p.getMes(),
                p.getMontoAsignado(), p.getMontoComprometido(), p.getMontoEjercido(), disponible
        );
    }
}
