package com.techsupply.erp.contabilidad.service;

import com.techsupply.erp.contabilidad.api.dto.*;
import com.techsupply.erp.contabilidad.domain.AsientoContable;
import com.techsupply.erp.contabilidad.domain.CuentaContable;
import com.techsupply.erp.contabilidad.domain.DetalleAsiento;
import com.techsupply.erp.contabilidad.domain.PeriodoContable;
import com.techsupply.erp.contabilidad.repository.AsientoContableRepository;
import com.techsupply.erp.contabilidad.repository.CuentaContableRepository;
import com.techsupply.erp.contabilidad.repository.DetalleAsientoRepository;
import com.techsupply.erp.contabilidad.repository.PeriodoContableRepository;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.crud.CrudSupport;
import com.techsupply.erp.shared.document.DocumentoOrigenService;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.exception.ResourceNotFoundException;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.web.PageResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.time.ZoneOffset;
import java.util.*;

@Service
public class AsientoContableService {

    private final AsientoContableRepository asientoRepo;
    private final DetalleAsientoRepository detalleRepo;
    private final PeriodoContableRepository periodoRepo;
    private final CuentaContableRepository cuentaRepo;
    private final DocumentoOrigenService docOrigenService;
    private final AuthPort authPort;
    private final CrudSupport crudSupport;
    private final AuditLoggerPort auditLogger;

    public AsientoContableService(AsientoContableRepository asientoRepo,
                                  DetalleAsientoRepository detalleRepo,
                                  PeriodoContableRepository periodoRepo,
                                  CuentaContableRepository cuentaRepo,
                                  DocumentoOrigenService docOrigenService,
                                  AuthPort authPort,
                                  CrudSupport crudSupport,
                                  AuditLoggerPort auditLogger) {
        this.asientoRepo = asientoRepo;
        this.detalleRepo = detalleRepo;
        this.periodoRepo = periodoRepo;
        this.cuentaRepo = cuentaRepo;
        this.docOrigenService = docOrigenService;
        this.authPort = authPort;
        this.crudSupport = crudSupport;
        this.auditLogger = auditLogger;
    }

    @Transactional(readOnly = true)
    public PageResponse<AsientoContableResponse> listarAsientos(int page, int size, UUID periodoId) {
        authPort.requirePermission("CONTABILIDAD:ASIENTO:READ");
        Specification<AsientoContable> spec = Specification.where((root, q, cb) -> cb.conjunction());
        if (periodoId != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("periodoId"), periodoId));
        }
        return crudSupport.listarPaginado(asientoRepo, spec, page, size, Sort.by("fecha").descending(), this::toResponse);
    }

    @Transactional
    public AsientoContableResponse crearAsientoManual(AsientoContableRequest req, String ip) {
        authPort.requirePermission("CONTABILIDAD:ASIENTO:CREATE");
        PeriodoContable periodo = periodoRepo.findByIdForUpdate(req.periodoId())
                .orElseThrow(() -> new ResourceNotFoundException("Periodo contable no encontrado: " + req.periodoId()));
        if (!"ABIERTO".equals(periodo.getEstado())) {
            throw new BusinessException("El periodo contable está CERRADO");
        }

        validarPartidaDoble(req.detalles());
        String poliza = generarNumeroPoliza();
        UUID docOrigenId = req.documentoOrigenId() != null
                ? req.documentoOrigenId()
                : docOrigenService.registrarOEncontrar("MANUAL", UUID.randomUUID(), poliza);

        AsientoContable asiento = new AsientoContable();
        asiento.setNumeroPoliza(poliza);
        asiento.setPeriodoId(periodo.getId());
        asiento.setDocumentoOrigenId(docOrigenId);
        asiento.setUsuarioId(authPort.getCurrentUser().id());
        asiento.setConcepto(req.concepto().trim());
        asiento.setEsAutomatico(false);
        AsientoContable saved = asientoRepo.save(asiento);

        guardarDetalles(saved.getId(), req.detalles());

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "ASIENTO_CONTABLE",
                saved.getId(),
                "CREATE",
                null,
                Map.of("numeroPoliza", saved.getNumeroPoliza(), "concepto", saved.getConcepto()),
                ip
        );
        return toResponse(saved);
    }

    @Transactional
    public AsientoContableResponse generarAsientoAutomatico(UUID documentoOrigenId,
                                                            String concepto,
                                                            List<DetalleAsientoRequest> lineas,
                                                            String ip) {
        LocalDate fechaOperacion = LocalDate.now(ZoneOffset.UTC);
        PeriodoContable periodo = periodoRepo.findByAnioAndMesForUpdate(
                        fechaOperacion.getYear(), fechaOperacion.getMonthValue())
                .orElseThrow(() -> new BusinessException(
                        "No existe un periodo contable para " + fechaOperacion.getYear() + "-" + fechaOperacion.getMonthValue()));
        if (!"ABIERTO".equals(periodo.getEstado())) {
            throw new BusinessException(
                    "El periodo contable " + periodo.getAnio() + "-" + periodo.getMes() + " está CERRADO");
        }

        Optional<AsientoContable> existente = asientoRepo.findByDocumentoOrigenIdAndEsAutomaticoTrue(documentoOrigenId);
        if (existente.isPresent()) {
            return toResponse(existente.get());
        }

        validarPartidaDoble(lineas);

        AsientoContable asiento = new AsientoContable();
        asiento.setNumeroPoliza(generarNumeroPoliza());
        asiento.setPeriodoId(periodo.getId());
        asiento.setDocumentoOrigenId(documentoOrigenId);
        asiento.setUsuarioId(authPort.getCurrentUser().id());
        asiento.setConcepto(concepto);
        asiento.setEsAutomatico(true);

        AsientoContable saved;
        try {
            saved = asientoRepo.saveAndFlush(asiento);
        } catch (DataIntegrityViolationException ex) {
            return asientoRepo.findByDocumentoOrigenIdAndEsAutomaticoTrue(documentoOrigenId)
                    .map(this::toResponse)
                    .orElseThrow(() -> ex);
        }

        guardarDetalles(saved.getId(), lineas);

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "ASIENTO_CONTABLE",
                saved.getId(),
                "AUTO_CREATE",
                null,
                Map.of("numeroPoliza", saved.getNumeroPoliza(), "documentoOrigenId", documentoOrigenId),
                ip
        );
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<BalanzaLineaResponse> balanzaComprobacion(UUID periodoId) {
        authPort.requirePermission("CONTABILIDAD:REPORTE:READ");
        List<CuentaContable> cuentas = cuentaRepo.findAllByOrderByCodigoAsc();
        List<DetalleAsiento> detalles;
        if (periodoId != null) {
            List<UUID> asientoIds = asientoRepo.findAll((root, q, cb) -> cb.equal(root.get("periodoId"), periodoId))
                    .stream().map(AsientoContable::getId).toList();
            detalles = asientoIds.isEmpty() ? List.of() : detalleRepo.findByAsientoIdIn(asientoIds);
        } else {
            detalles = detalleRepo.findAll();
        }

        Map<UUID, BigDecimal> sumDebe = new HashMap<>();
        Map<UUID, BigDecimal> sumHaber = new HashMap<>();
        for (DetalleAsiento d : detalles) {
            sumDebe.merge(d.getCuentaId(), d.getDebe(), BigDecimal::add);
            sumHaber.merge(d.getCuentaId(), d.getHaber(), BigDecimal::add);
        }

        List<BalanzaLineaResponse> res = new ArrayList<>();
        for (CuentaContable c : cuentas) {
            BigDecimal debe = sumDebe.getOrDefault(c.getId(), BigDecimal.ZERO);
            BigDecimal haber = sumHaber.getOrDefault(c.getId(), BigDecimal.ZERO);
            BigDecimal saldo = "DEUDORA".equals(c.getNaturaleza()) ? debe.subtract(haber) : haber.subtract(debe);
            res.add(new BalanzaLineaResponse(
                    c.getId(), c.getCodigo(), c.getNombre(), c.getTipo(), c.getNaturaleza(), debe, haber, saldo
            ));
        }
        return res;
    }

    private void validarPartidaDoble(List<DetalleAsientoRequest> detalles) {
        if (detalles == null || detalles.size() < 2) {
            throw new BusinessException("Un asiento contable requiere al menos 2 movimientos");
        }
        BigDecimal totalDebe = BigDecimal.ZERO;
        BigDecimal totalHaber = BigDecimal.ZERO;
        for (DetalleAsientoRequest d : detalles) {
            CuentaContable cuenta = cuentaRepo.findById(d.cuentaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Cuenta contable no encontrada: " + d.cuentaId()));
            if (!cuenta.isActivo()) {
                throw new BusinessException("La cuenta contable está inactiva: " + cuenta.getCodigo());
            }
            boolean soloDebe = d.debe().compareTo(BigDecimal.ZERO) > 0 && d.haber().compareTo(BigDecimal.ZERO) == 0;
            boolean soloHaber = d.haber().compareTo(BigDecimal.ZERO) > 0 && d.debe().compareTo(BigDecimal.ZERO) == 0;
            if (!soloDebe && !soloHaber) {
                throw new BusinessException("Cada línea debe tener monto positivo exclusivamente en DEBE o en HABER");
            }
            totalDebe = totalDebe.add(d.debe());
            totalHaber = totalHaber.add(d.haber());
        }
        if (totalDebe.compareTo(totalHaber) != 0 || totalDebe.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El asiento no cumple partida doble (Debe: " + totalDebe + ", Haber: " + totalHaber + ")");
        }
    }

    private void guardarDetalles(UUID asientoId, List<DetalleAsientoRequest> detalles) {
        for (DetalleAsientoRequest d : detalles) {
            DetalleAsiento det = new DetalleAsiento();
            det.setAsientoId(asientoId);
            det.setCuentaId(d.cuentaId());
            det.setDebe(d.debe());
            det.setHaber(d.haber());
            det.setDescripcion(d.descripcion());
            detalleRepo.save(det);
        }
    }

    private String generarNumeroPoliza() {
        String prefix = "POL-" + Year.now().getValue() + "-";
        String folio;
        do {
            folio = prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (asientoRepo.existsByNumeroPoliza(folio));
        return folio;
    }

    private AsientoContableResponse toResponse(AsientoContable a) {
        List<DetalleAsientoResponse> dets = detalleRepo.findByAsientoId(a.getId()).stream()
                .map(d -> new DetalleAsientoResponse(d.getId(), d.getCuentaId(), d.getDebe(), d.getHaber(), d.getDescripcion()))
                .toList();
        return new AsientoContableResponse(
                a.getId(), a.getNumeroPoliza(), a.getPeriodoId(), a.getDocumentoOrigenId(), a.getUsuarioId(),
                a.getFecha() != null ? a.getFecha().atOffset(ZoneOffset.UTC) : null,
                a.getConcepto(), a.isEsAutomatico(), dets
        );
    }
}
