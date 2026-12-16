package com.techsupply.erp.rrhh.service;

import com.techsupply.erp.maestra.domain.Departamento;
import com.techsupply.erp.maestra.repository.DepartamentoRepository;
import com.techsupply.erp.rrhh.api.dto.*;
import com.techsupply.erp.rrhh.domain.Empleado;
import com.techsupply.erp.rrhh.domain.HistorialLaboral;
import com.techsupply.erp.rrhh.repository.EmpleadoRepository;
import com.techsupply.erp.rrhh.repository.HistorialLaboralRepository;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
public class EmpleadoService {

    private final EmpleadoRepository empleadoRepo;
    private final HistorialLaboralRepository historialRepo;
    private final DepartamentoRepository deptoRepo;
    private final AuthPort authPort;
    private final CrudSupport crudSupport;
    private final AuditLoggerPort auditLogger;

    public EmpleadoService(EmpleadoRepository empleadoRepo,
                           HistorialLaboralRepository historialRepo,
                           DepartamentoRepository deptoRepo,
                           AuthPort authPort,
                           CrudSupport crudSupport,
                           AuditLoggerPort auditLogger) {
        this.empleadoRepo = empleadoRepo;
        this.historialRepo = historialRepo;
        this.deptoRepo = deptoRepo;
        this.authPort = authPort;
        this.crudSupport = crudSupport;
        this.auditLogger = auditLogger;
    }

    @Transactional(readOnly = true)
    public PageResponse<EmpleadoResponse> listar(int page, int size, String search, Boolean activo) {
        authPort.requirePermission("RRHH:EMPLEADO:READ");
        Specification<Empleado> spec = Specification
                .where(SearchSpecification.<Empleado>textSearch(search, "numeroEmpleado", "nombreCompleto"));
        if (activo != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("activo"), activo));
        }
        if (!authPort.hasGlobalSedeAccess()) {
            UUID sedeId = authPort.getCurrentUser().sedeId();
            if (sedeId == null) {
                spec = spec.and((root, q, cb) -> cb.disjunction());
            } else {
                spec = spec.and((root, q, cb) -> cb.equal(root.get("sedeId"), sedeId));
            }
        }
        return crudSupport.listarPaginado(empleadoRepo, spec, page, size, Sort.by("numeroEmpleado").ascending(), this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<HistorialLaboralResponse> historial(UUID empleadoId) {
        authPort.requirePermission("RRHH:EMPLEADO:READ");
        Empleado emp = empleadoRepo.findById(empleadoId)
                .orElseThrow(() -> new ResourceNotFoundException("Empleado no encontrado: " + empleadoId));
        authPort.requireSedeAccess(emp.getSedeId());
        return historialRepo.findByEmpleadoIdOrderByFechaInicioVigenciaDesc(empleadoId).stream()
                .map(this::toHistorialResponse)
                .toList();
    }

    @Transactional
    public EmpleadoResponse crear(EmpleadoRequest req, String ip) {
        authPort.requirePermission("RRHH:EMPLEADO:CREATE");
        String num = req.numeroEmpleado().trim().toUpperCase();
        if (empleadoRepo.existsByNumeroEmpleado(num)) {
            throw new BusinessException("Ya existe un empleado con el número: " + num);
        }
        Departamento depto = deptoRepo.findById(req.departamentoId())
                .orElseThrow(() -> new ResourceNotFoundException("Departamento no encontrado: " + req.departamentoId()));
        if (!depto.isActivo()) {
            throw new BusinessException("El departamento seleccionado está inactivo");
        }
        authPort.requireSedeAccess(depto.getSedeId());

        Empleado emp = new Empleado();
        emp.setNumeroEmpleado(num);
        emp.setNombreCompleto(req.nombreCompleto().trim());
        emp.setDepartamentoId(depto.getId());
        emp.setSedeId(depto.getSedeId());
        emp.setFechaIngreso(req.fechaIngreso());
        emp.setDiasVacacionesDisponibles(req.diasVacacionesDisponibles());
        emp.setActivo(true);
        Empleado saved = empleadoRepo.save(emp);

        HistorialLaboral hist = new HistorialLaboral();
        hist.setEmpleadoId(saved.getId());
        hist.setDepartamentoId(depto.getId());
        hist.setPuesto(req.puesto().trim());
        hist.setTipoContrato(req.tipoContrato().trim());
        hist.setSalarioBase(req.salarioBase());
        hist.setFechaInicioVigencia(req.fechaIngreso());
        historialRepo.save(hist);

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "EMPLEADO",
                saved.getId(),
                "CREATE",
                null,
                Map.of("numeroEmpleado", saved.getNumeroEmpleado(), "puesto", hist.getPuesto()),
                ip
        );
        return toResponse(saved);
    }

    @Transactional
    public EmpleadoResponse actualizar(UUID id, EmpleadoUpdateRequest req, String ip) {
        authPort.requirePermission("RRHH:EMPLEADO:UPDATE");
        Empleado emp = empleadoRepo.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Empleado no encontrado: " + id));
        authPort.requireSedeAccess(emp.getSedeId());

        Departamento depto = deptoRepo.findById(req.departamentoId())
                .orElseThrow(() -> new ResourceNotFoundException("Departamento no encontrado: " + req.departamentoId()));
        if (!depto.isActivo()) {
            throw new BusinessException("El departamento seleccionado está inactivo");
        }
        authPort.requireSedeAccess(depto.getSedeId());

        emp.setNombreCompleto(req.nombreCompleto().trim());
        emp.setDepartamentoId(depto.getId());
        emp.setSedeId(depto.getSedeId());
        emp.setDiasVacacionesDisponibles(req.diasVacacionesDisponibles());
        emp.setActivo(req.activo());
        Empleado saved = empleadoRepo.save(emp);

        String nuevoPuesto = req.puesto().trim();
        String nuevoContrato = req.tipoContrato().trim();
        HistorialLaboral vigente = historialRepo.findByEmpleadoIdAndFechaFinVigenciaIsNull(saved.getId()).orElse(null);

        boolean cambioCondiciones = vigente == null
                || !Objects.equals(vigente.getDepartamentoId(), depto.getId())
                || !Objects.equals(vigente.getPuesto(), nuevoPuesto)
                || !Objects.equals(vigente.getTipoContrato(), nuevoContrato)
                || vigente.getSalarioBase().compareTo(req.salarioBase()) != 0;

        if (cambioCondiciones) {
            LocalDate hoy = LocalDate.now();
            if (vigente != null) {
                LocalDate fin = hoy.isBefore(vigente.getFechaInicioVigencia())
                        ? vigente.getFechaInicioVigencia()
                        : hoy;
                vigente.setFechaFinVigencia(fin);
                historialRepo.saveAndFlush(vigente);
            }
            HistorialLaboral nuevo = new HistorialLaboral();
            nuevo.setEmpleadoId(saved.getId());
            nuevo.setDepartamentoId(depto.getId());
            nuevo.setPuesto(nuevoPuesto);
            nuevo.setTipoContrato(nuevoContrato);
            nuevo.setSalarioBase(req.salarioBase());
            nuevo.setFechaInicioVigencia(hoy);
            historialRepo.save(nuevo);
        }

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "EMPLEADO",
                saved.getId(),
                "UPDATE",
                null,
                Map.of("activo", saved.isActivo(), "puesto", nuevoPuesto, "salarioBase", req.salarioBase()),
                ip
        );
        return toResponse(saved);
    }

    private EmpleadoResponse toResponse(Empleado e) {
        HistorialLaboralResponse vig = historialRepo.findByEmpleadoIdAndFechaFinVigenciaIsNull(e.getId())
                .map(this::toHistorialResponse)
                .orElse(null);
        return new EmpleadoResponse(
                e.getId(), e.getNumeroEmpleado(), e.getNombreCompleto(),
                e.getSedeId(), e.getDepartamentoId(), e.getFechaIngreso(),
                e.getDiasVacacionesDisponibles(), e.isActivo(), vig
        );
    }

    private HistorialLaboralResponse toHistorialResponse(HistorialLaboral h) {
        return new HistorialLaboralResponse(
                h.getId(), h.getEmpleadoId(), h.getDepartamentoId(),
                h.getPuesto(), h.getTipoContrato(), h.getSalarioBase(),
                h.getFechaInicioVigencia(), h.getFechaFinVigencia()
        );
    }
}
