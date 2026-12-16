package com.techsupply.erp.rrhh.service;

import com.techsupply.erp.contabilidad.api.dto.DetalleAsientoRequest;
import com.techsupply.erp.contabilidad.domain.CuentaContable;
import com.techsupply.erp.contabilidad.repository.CuentaContableRepository;
import com.techsupply.erp.contabilidad.service.AsientoContableService;
import com.techsupply.erp.rrhh.api.dto.*;
import com.techsupply.erp.rrhh.domain.*;
import com.techsupply.erp.rrhh.repository.*;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.crud.CrudSupport;
import com.techsupply.erp.shared.document.DocumentoOrigenService;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.exception.ResourceNotFoundException;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.web.PageResponse;
import jakarta.persistence.EntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class NominaService {

    private final NominaRepository nominaRepo;
    private final DetalleNominaRepository detalleRepo;
    private final PagoNominaRepository pagoRepo;
    private final EmpleadoRepository empleadoRepo;
    private final HistorialLaboralRepository historialRepo;
    private final RegistroAsistenciaRepository asistenciaRepo;
    private final CuentaContableRepository cuentaRepo;
    private final DocumentoOrigenService docOrigenService;
    private final AsientoContableService asientoService;
    private final AuthPort authPort;
    private final CrudSupport crudSupport;
    private final AuditLoggerPort auditLogger;
    private final com.techsupply.erp.shared.concurrency.NominaLockPort nominaLock;

    public NominaService(NominaRepository nominaRepo,
                         DetalleNominaRepository detalleRepo,
                         PagoNominaRepository pagoRepo,
                         EmpleadoRepository empleadoRepo,
                         HistorialLaboralRepository historialRepo,
                         RegistroAsistenciaRepository asistenciaRepo,
                         CuentaContableRepository cuentaRepo,
                         DocumentoOrigenService docOrigenService,
                         AsientoContableService asientoService,
                         AuthPort authPort,
                         CrudSupport crudSupport,
                         AuditLoggerPort auditLogger,
                         com.techsupply.erp.shared.concurrency.NominaLockPort nominaLock) {
        this.nominaRepo = nominaRepo;
        this.detalleRepo = detalleRepo;
        this.pagoRepo = pagoRepo;
        this.empleadoRepo = empleadoRepo;
        this.historialRepo = historialRepo;
        this.asistenciaRepo = asistenciaRepo;
        this.cuentaRepo = cuentaRepo;
        this.docOrigenService = docOrigenService;
        this.asientoService = asientoService;
        this.authPort = authPort;
        this.crudSupport = crudSupport;
        this.auditLogger = auditLogger;
        this.nominaLock = nominaLock;
    }

    @Transactional(readOnly = true)
    public PageResponse<NominaResponse> listar(int page, int size, String estado) {
        authPort.requirePermission("RRHH:NOMINA:READ");
        if (!authPort.hasGlobalSedeAccess()) {
            throw new BusinessException("Acceso restringido: solo personal autorizado globalmente puede consultar nóminas");
        }
        Specification<Nomina> spec = Specification.where((root, q, cb) -> cb.conjunction());
        if (estado != null && !estado.isBlank()) {
            String est = estado.trim().toUpperCase();
            spec = spec.and((root, q, cb) -> cb.equal(root.get("estado"), est));
        }
        return crudSupport.listarPaginado(nominaRepo, spec, page, size, Sort.by("periodoInicio").descending(), this::toResponse);
    }

    @Transactional
    public NominaResponse generarBorrador(GenerarNominaRequest req, String ip) {
        authPort.requirePermission("RRHH:NOMINA:CREATE");
        if (!authPort.hasGlobalSedeAccess()) {
            throw new BusinessException("Acceso restringido: solo personal autorizado globalmente puede generar nóminas");
        }
        if (req.periodoFin().isBefore(req.periodoInicio())) {
            throw new BusinessException("El fin del periodo no puede ser anterior al inicio");
        }

        // Lock portable, retenido hasta finalizar la transacción exterior.
        nominaLock.bloquearGeneracion();
        if (!nominaRepo.findOverlappingForUpdate(req.periodoInicio(), req.periodoFin()).isEmpty()) {
            throw new BusinessException("El periodo solicitado se superpone con una nómina existente");
        }

        List<Empleado> empleados = empleadoRepo.findByActivoTrue();
        if (empleados.isEmpty()) {
            throw new BusinessException("No existen empleados activos para generar nómina");
        }

        BigDecimal totalPercepciones = BigDecimal.ZERO;
        BigDecimal totalDeducciones = BigDecimal.ZERO;
        List<DetalleNomina> detalles = new ArrayList<>();

        for (Empleado emp : empleados) {
            if (emp.getFechaIngreso() != null && emp.getFechaIngreso().isAfter(req.periodoFin())) {
                continue;
            }
            LocalDate inicioEfectivo = (emp.getFechaIngreso() != null && emp.getFechaIngreso().isAfter(req.periodoInicio()))
                    ? emp.getFechaIngreso()
                    : req.periodoInicio();

            List<HistorialLaboral> vigentes = historialRepo.findVigentesEnPeriodo(
                    emp.getId(), inicioEfectivo, req.periodoFin());
            if (vigentes.isEmpty()) {
                continue;
            }

            // Prorrateo exacto por cada tramo histórico vigente dentro de [inicioEfectivo, periodoFin].
            BigDecimal percepcionBase = BigDecimal.ZERO;
            BigDecimal sumaSalarioDiario = BigDecimal.ZERO;
            long tramosConDias = 0;
            UUID deptoFinal = emp.getDepartamentoId();

            for (HistorialLaboral h : vigentes) {
                LocalDate hInicio = h.getFechaInicioVigencia() != null && h.getFechaInicioVigencia().isAfter(inicioEfectivo)
                        ? h.getFechaInicioVigencia()
                        : inicioEfectivo;
                LocalDate hFin = h.getFechaFinVigencia() != null && h.getFechaFinVigencia().isBefore(req.periodoFin())
                        ? h.getFechaFinVigencia()
                        : req.periodoFin();
                if (hFin.isBefore(hInicio)) {
                    continue;
                }
                long diasTramo = ChronoUnit.DAYS.between(hInicio, hFin) + 1;
                BigDecimal factorTramo = BigDecimal.valueOf(diasTramo)
                        .divide(BigDecimal.valueOf(30), 6, RoundingMode.HALF_UP);
                percepcionBase = percepcionBase.add(h.getSalarioBase().multiply(factorTramo));
                sumaSalarioDiario = sumaSalarioDiario.add(
                        h.getSalarioBase().divide(BigDecimal.valueOf(30), 2, RoundingMode.HALF_UP));
                tramosConDias++;
                if (h.getDepartamentoId() != null && tramosConDias == 1) {
                    deptoFinal = h.getDepartamentoId();
                }
            }
            if (tramosConDias == 0) {
                continue;
            }
            percepcionBase = percepcionBase.setScale(2, RoundingMode.HALF_UP);
            BigDecimal salarioDiarioPromedio = sumaSalarioDiario.divide(BigDecimal.valueOf(tramosConDias), 2, RoundingMode.HALF_UP);

            long faltas = asistenciaRepo.findByEmpleadoIdAndFechaBetween(emp.getId(), inicioEfectivo, req.periodoFin())
                    .stream()
                    .filter(a -> "FALTA".equals(a.getTipoIncidencia()))
                    .count();
            BigDecimal descuentoFaltas = salarioDiarioPromedio.multiply(BigDecimal.valueOf(faltas));

            // Percepción devengada tras descontar faltas; retención fija académica del 10% separada como pasivo.
            BigDecimal sueldoBrutoDevengado = percepcionBase.subtract(descuentoFaltas).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
            BigDecimal retenciones = sueldoBrutoDevengado.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
            BigDecimal neto = sueldoBrutoDevengado.subtract(retenciones);

            DetalleNomina det = new DetalleNomina();
            det.setEmpleadoId(emp.getId());
            det.setDepartamentoId(deptoFinal);
            det.setSueldoBruto(sueldoBrutoDevengado);
            det.setDeducciones(retenciones);
            det.setNetoAPagar(neto);
            detalles.add(det);

            totalPercepciones = totalPercepciones.add(sueldoBrutoDevengado);
            totalDeducciones = totalDeducciones.add(retenciones);
        }

        if (detalles.isEmpty()) {
            throw new BusinessException("Ningún empleado activo cuenta con historial laboral vigente en el periodo");
        }

        Nomina nomina = new Nomina();
        nomina.setPeriodoInicio(req.periodoInicio());
        nomina.setPeriodoFin(req.periodoFin());
        nomina.setFechaPagoPrevista(req.fechaPagoPrevista());
        nomina.setTotalPercepciones(totalPercepciones);
        nomina.setTotalDeducciones(totalDeducciones);
        nomina.setTotalNeto(totalPercepciones.subtract(totalDeducciones));
        nomina.setEstado("BORRADOR");
        nomina.setGeneradaPorId(authPort.getCurrentUser().id());
        Nomina saved = nominaRepo.save(nomina);

        for (DetalleNomina det : detalles) {
            det.setNominaId(saved.getId());
            detalleRepo.save(det);
        }

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "NOMINA",
                saved.getId(),
                "CREATE",
                null,
                Map.of("periodo", saved.getPeriodoInicio() + "_" + saved.getPeriodoFin(), "totalNeto", saved.getTotalNeto()),
                ip
        );
        return toResponse(saved);
    }

    @Transactional
    public NominaResponse confirmar(UUID id, String ip) {
        authPort.requirePermission("RRHH:NOMINA:UPDATE");
        if (!authPort.hasGlobalSedeAccess()) {
            throw new BusinessException("Acceso restringido: solo personal autorizado globalmente puede confirmar nóminas");
        }
        Nomina nomina = nominaRepo.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nómina no encontrada: " + id));
        if (!"BORRADOR".equals(nomina.getEstado())) {
            throw new BusinessException("Solo se puede confirmar una nómina en estado BORRADOR");
        }

        CuentaContable cGastoNomina = requireCuenta("5201", "Gastos de Operación / Nómina");
        CuentaContable cNominaPorPagar = requireCuenta("2103", "Nómina por Pagar");

        List<DetalleAsientoRequest> lineas = new ArrayList<>();
        String folio = "NOM-" + nomina.getPeriodoInicio() + "_" + nomina.getPeriodoFin();
        if (nomina.getTotalPercepciones().compareTo(BigDecimal.ZERO) > 0) {
            lineas.add(new DetalleAsientoRequest(
                    cGastoNomina.getId(), nomina.getTotalPercepciones(), BigDecimal.ZERO, "Gasto bruto nómina " + folio));
            if (nomina.getTotalNeto().compareTo(BigDecimal.ZERO) > 0) {
                lineas.add(new DetalleAsientoRequest(
                        cNominaPorPagar.getId(), BigDecimal.ZERO, nomina.getTotalNeto(), "Nómina por pagar " + folio));
            }
            if (nomina.getTotalDeducciones().compareTo(BigDecimal.ZERO) > 0) {
                CuentaContable cRetenciones = requireCuenta("2104", "Retenciones por Pagar");
                lineas.add(new DetalleAsientoRequest(
                        cRetenciones.getId(), BigDecimal.ZERO, nomina.getTotalDeducciones(), "Retenciones por pagar " + folio));
            }
        }

        nomina.setEstado("CONFIRMADA");
        Nomina saved = nominaRepo.save(nomina);

        UUID docOrigenId = docOrigenService.registrarOEncontrar("NOMINA", saved.getId(), folio);
        if (!lineas.isEmpty()) {
            asientoService.generarAsientoAutomatico(docOrigenId, "Provisión de nómina " + folio, lineas, ip);
        }

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "NOMINA",
                saved.getId(),
                "CONFIRM",
                Map.of("estado", "BORRADOR"),
                Map.of("estado", "CONFIRMADA"),
                ip
        );
        return toResponse(saved);
    }

    @Transactional
    public PagoNominaResponse pagar(UUID nominaId, PagarNominaRequest req, String ip) {
        authPort.requirePermission("RRHH:NOMINA:UPDATE");
        if (!authPort.hasGlobalSedeAccess()) {
            throw new BusinessException("Acceso restringido: solo personal autorizado globalmente puede pagar nóminas");
        }
        String key = req.idempotencyKey().trim();
        String ref = req.referencia() != null && !req.referencia().isBlank() ? req.referencia().trim() : null;

        Nomina nomina = nominaRepo.findByIdForUpdate(nominaId)
                .orElseThrow(() -> new ResourceNotFoundException("Nómina no encontrada: " + nominaId));

        Optional<PagoNomina> existente = pagoRepo.findByIdempotencyKey(key);
        if (existente.isPresent()) {
            return validarIdempotencia(existente.get(), nominaId, ref);
        }

        if (!"CONFIRMADA".equals(nomina.getEstado())) {
            throw new BusinessException("La nómina debe estar CONFIRMADA para pagarse");
        }
        if (pagoRepo.findByNominaId(nomina.getId()).isPresent()) {
            throw new BusinessException("La nómina ya tiene un pago registrado");
        }

        CuentaContable cNominaPorPagar = requireCuenta("2103", "Nómina por Pagar");
        CuentaContable cBancos = requireCuenta("1101", "Bancos");

        PagoNomina pago = new PagoNomina();
        pago.setNominaId(nomina.getId());
        pago.setUsuarioId(authPort.getCurrentUser().id());
        pago.setMonto(nomina.getTotalNeto());
        pago.setReferencia(ref);
        pago.setIdempotencyKey(key);

        // El bloqueo de nómina serializa pagos de una misma obligación.
        // Pago, estado, asiento y auditoría comparten el commit o rollback.
        PagoNomina savedPago = pagoRepo.saveAndFlush(pago);

        nomina.setEstado("PAGADA");
        nomina.setFechaPago(LocalDate.now(ZoneOffset.UTC));
        nominaRepo.save(nomina);

        String folioPago = ref != null ? ref : savedPago.getId().toString();
        UUID docOrigenId = docOrigenService.registrarOEncontrar("PAGO_NOMINA", savedPago.getId(), folioPago);
        if (savedPago.getMonto().compareTo(BigDecimal.ZERO) > 0) {
            asientoService.generarAsientoAutomatico(
                    docOrigenId,
                    "Pago de nómina " + nomina.getPeriodoInicio() + " a " + nomina.getPeriodoFin(),
                    List.of(
                            new DetalleAsientoRequest(cNominaPorPagar.getId(), savedPago.getMonto(), BigDecimal.ZERO, "Liquidación nómina por pagar"),
                            new DetalleAsientoRequest(cBancos.getId(), BigDecimal.ZERO, savedPago.getMonto(), "Salida bancaria nómina")
                    ),
                    ip
            );
        }

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "PAGO_NOMINA",
                savedPago.getId(),
                "CREATE",
                null,
                Map.of("nominaId", nomina.getId(), "monto", savedPago.getMonto()),
                ip
        );
        return toPagoResponse(savedPago);
    }

    private PagoNominaResponse validarIdempotencia(PagoNomina p, UUID nominaId, String ref) {
        if (!p.getNominaId().equals(nominaId) || !Objects.equals(p.getReferencia(), ref)) {
            throw new BusinessException("La idempotencyKey ya fue usada con otro pago de nómina");
        }
        return toPagoResponse(p);
    }

    private CuentaContable requireCuenta(String codigo, String nombre) {
        CuentaContable c = cuentaRepo.findByCodigo(codigo)
                .orElseThrow(() -> new BusinessException(
                        "Cuenta contable requerida no configurada: " + codigo + " (" + nombre + ")"));
        if (!c.isActivo()) {
            throw new BusinessException("La cuenta contable requerida está inactiva: " + codigo);
        }
        return c;
    }

    private NominaResponse toResponse(Nomina n) {
        List<DetalleNominaResponse> dets = detalleRepo.findByNominaId(n.getId()).stream()
                .map(d -> new DetalleNominaResponse(
                        d.getId(), d.getNominaId(), d.getEmpleadoId(), d.getDepartamentoId(),
                        d.getSueldoBruto(), d.getDeducciones(), d.getNetoAPagar()))
                .toList();
        return new NominaResponse(
                n.getId(), n.getPeriodoInicio(), n.getPeriodoFin(), n.getFechaPagoPrevista(),
                n.getFechaPago(), n.getTotalPercepciones(), n.getTotalDeducciones(),
                n.getTotalNeto(), n.getEstado(), n.getGeneradaPorId(), dets
        );
    }

    private PagoNominaResponse toPagoResponse(PagoNomina p) {
        return new PagoNominaResponse(
                p.getId(), p.getNominaId(), p.getUsuarioId(), p.getMonto(),
                p.getFechaPago() != null ? p.getFechaPago().atOffset(ZoneOffset.UTC) : null,
                p.getReferencia()
        );
    }
}
