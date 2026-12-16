package com.techsupply.erp.rrhh.service;

import com.techsupply.erp.rrhh.api.dto.*;
import com.techsupply.erp.rrhh.domain.Empleado;
import com.techsupply.erp.rrhh.domain.RegistroAsistencia;
import com.techsupply.erp.rrhh.domain.SolicitudVacaciones;
import com.techsupply.erp.rrhh.repository.EmpleadoRepository;
import com.techsupply.erp.rrhh.repository.RegistroAsistenciaRepository;
import com.techsupply.erp.rrhh.repository.SolicitudVacacionesRepository;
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

import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;

@Service
public class AsistenciaVacacionesService {

    private final RegistroAsistenciaRepository asistenciaRepo;
    private final SolicitudVacacionesRepository vacacionesRepo;
    private final EmpleadoRepository empleadoRepo;
    private final AuthPort authPort;
    private final CrudSupport crudSupport;
    private final AuditLoggerPort auditLogger;

    public AsistenciaVacacionesService(RegistroAsistenciaRepository asistenciaRepo,
                                       SolicitudVacacionesRepository vacacionesRepo,
                                       EmpleadoRepository empleadoRepo,
                                       AuthPort authPort,
                                       CrudSupport crudSupport,
                                       AuditLoggerPort auditLogger) {
        this.asistenciaRepo = asistenciaRepo;
        this.vacacionesRepo = vacacionesRepo;
        this.empleadoRepo = empleadoRepo;
        this.authPort = authPort;
        this.crudSupport = crudSupport;
        this.auditLogger = auditLogger;
    }

    @Transactional(readOnly = true)
    public PageResponse<AsistenciaResponse> listarAsistencias(int page, int size, UUID empleadoId) {
        authPort.requirePermission("RRHH:ASISTENCIA:READ");
        Specification<RegistroAsistencia> spec = Specification.where((root, q, cb) -> cb.conjunction());
        if (empleadoId != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("empleadoId"), empleadoId));
        }
        if (!authPort.hasGlobalSedeAccess()) {
            UUID sedeId = authPort.getCurrentUser().sedeId();
            if (sedeId == null) {
                spec = spec.and((root, q, cb) -> cb.disjunction());
            } else {
                spec = spec.and((root, q, cb) -> {
                    var sub = q.subquery(UUID.class);
                    var emp = sub.from(Empleado.class);
                    sub.select(emp.get("id")).where(cb.equal(emp.get("sedeId"), sedeId));
                    return root.get("empleadoId").in(sub);
                });
            }
        }
        return crudSupport.listarPaginado(asistenciaRepo, spec, page, size, Sort.by("fecha").descending(), this::toAsistenciaResponse);
    }

    @Transactional
    public AsistenciaResponse registrarAsistencia(AsistenciaRequest req, String ip) {
        authPort.requirePermission("RRHH:ASISTENCIA:CREATE");
        Empleado emp = empleadoRepo.findById(req.empleadoId())
                .orElseThrow(() -> new ResourceNotFoundException("Empleado no encontrado: " + req.empleadoId()));
        if (!emp.isActivo()) {
            throw new BusinessException("El empleado está inactivo");
        }
        authPort.requireSedeAccess(emp.getSedeId());

        if (req.horaEntrada() != null && req.horaSalida() != null && req.horaSalida().isBefore(req.horaEntrada())) {
            throw new BusinessException("La hora de salida no puede ser anterior a la hora de entrada");
        }

        RegistroAsistencia reg = asistenciaRepo.findByEmpleadoIdAndFecha(emp.getId(), req.fecha())
                .orElseGet(RegistroAsistencia::new);
        reg.setEmpleadoId(emp.getId());
        reg.setFecha(req.fecha());
        reg.setHoraEntrada(req.horaEntrada());
        reg.setHoraSalida(req.horaSalida());
        reg.setTipoIncidencia(req.tipoIncidencia().trim());
        RegistroAsistencia saved = asistenciaRepo.save(reg);

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "REGISTRO_ASISTENCIA",
                saved.getId(),
                "UPSERT",
                null,
                Map.of("empleadoId", emp.getId(), "fecha", saved.getFecha().toString(), "incidencia", saved.getTipoIncidencia()),
                ip
        );
        return toAsistenciaResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<VacacionesResponse> listarVacaciones(int page, int size, String estado) {
        authPort.requirePermission("RRHH:VACACION:READ");
        Specification<SolicitudVacaciones> spec = Specification.where((root, q, cb) -> cb.conjunction());
        if (estado != null && !estado.isBlank()) {
            String est = estado.trim().toUpperCase();
            spec = spec.and((root, q, cb) -> cb.equal(root.get("estado"), est));
        }
        if (!authPort.hasGlobalSedeAccess()) {
            UUID sedeId = authPort.getCurrentUser().sedeId();
            if (sedeId == null) {
                spec = spec.and((root, q, cb) -> cb.disjunction());
            } else {
                spec = spec.and((root, q, cb) -> {
                    var sub = q.subquery(UUID.class);
                    var emp = sub.from(Empleado.class);
                    sub.select(emp.get("id")).where(cb.equal(emp.get("sedeId"), sedeId));
                    return root.get("empleadoId").in(sub);
                });
            }
        }
        return crudSupport.listarPaginado(vacacionesRepo, spec, page, size, Sort.by("fechaInicio").descending(), this::toVacacionesResponse);
    }

    @Transactional
    public VacacionesResponse solicitarVacaciones(VacacionesRequest req, String ip) {
        authPort.requirePermission("RRHH:VACACION:CREATE");
        if (req.fechaFin().isBefore(req.fechaInicio())) {
            throw new BusinessException("La fecha de fin no puede ser anterior a la fecha de inicio");
        }
        Empleado emp = empleadoRepo.findById(req.empleadoId())
                .orElseThrow(() -> new ResourceNotFoundException("Empleado no encontrado: " + req.empleadoId()));
        if (!emp.isActivo()) {
            throw new BusinessException("El empleado está inactivo");
        }
        authPort.requireSedeAccess(emp.getSedeId());

        if (vacacionesRepo.existsSuperpuesta(emp.getId(), null, req.fechaInicio(), req.fechaFin())) {
            throw new BusinessException("Ya existe una solicitud pendiente o aprobada que se superpone con esas fechas");
        }

        // Alcance académico: cálculo en días naturales del intervalo [inicio, fin].
        int dias = (int) ChronoUnit.DAYS.between(req.fechaInicio(), req.fechaFin()) + 1;
        if (emp.getDiasVacacionesDisponibles() < dias) {
            throw new BusinessException("Días de vacaciones insuficientes (disponibles: "
                    + emp.getDiasVacacionesDisponibles() + ", solicitados: " + dias + ")");
        }

        SolicitudVacaciones sol = new SolicitudVacaciones();
        sol.setEmpleadoId(emp.getId());
        sol.setFechaInicio(req.fechaInicio());
        sol.setFechaFin(req.fechaFin());
        sol.setDiasSolicitados(dias);
        sol.setEstado("PENDIENTE");
        SolicitudVacaciones saved = vacacionesRepo.save(sol);

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "SOLICITUD_VACACIONES",
                saved.getId(),
                "CREATE",
                null,
                Map.of("empleadoId", emp.getId(), "dias", dias),
                ip
        );
        return toVacacionesResponse(saved);
    }

    @Transactional
    public VacacionesResponse aprobarVacaciones(UUID id, String ip) {
        authPort.requirePermission("RRHH:VACACION:APPROVE");
        SolicitudVacaciones sol = vacacionesRepo.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitud de vacaciones no encontrada: " + id));
        if (!"PENDIENTE".equals(sol.getEstado())) {
            throw new BusinessException("Solo se pueden aprobar solicitudes en estado PENDIENTE");
        }
        Empleado emp = empleadoRepo.findByIdForUpdate(sol.getEmpleadoId())
                .orElseThrow(() -> new ResourceNotFoundException("Empleado no encontrado: " + sol.getEmpleadoId()));
        authPort.requireSedeAccess(emp.getSedeId());

        if (vacacionesRepo.existsAprobadaSuperpuesta(emp.getId(), sol.getId(), sol.getFechaInicio(), sol.getFechaFin())) {
            throw new BusinessException("El empleado ya tiene vacaciones aprobadas que se superponen con esas fechas");
        }
        if (emp.getDiasVacacionesDisponibles() < sol.getDiasSolicitados()) {
            throw new BusinessException("El empleado ya no cuenta con suficientes días de vacaciones disponibles");
        }
        emp.setDiasVacacionesDisponibles(emp.getDiasVacacionesDisponibles() - sol.getDiasSolicitados());
        empleadoRepo.save(emp);

        sol.setEstado("APROBADA");
        sol.setAprobadorId(authPort.getCurrentUser().id());
        SolicitudVacaciones saved = vacacionesRepo.save(sol);

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "SOLICITUD_VACACIONES",
                saved.getId(),
                "APPROVE",
                Map.of("estado", "PENDIENTE"),
                Map.of("estado", "APROBADA", "diasRestantes", emp.getDiasVacacionesDisponibles()),
                ip
        );
        return toVacacionesResponse(saved);
    }

    @Transactional
    public VacacionesResponse rechazarVacaciones(UUID id, String ip) {
        authPort.requirePermission("RRHH:VACACION:APPROVE");
        SolicitudVacaciones sol = vacacionesRepo.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitud de vacaciones no encontrada: " + id));
        if (!"PENDIENTE".equals(sol.getEstado())) {
            throw new BusinessException("Solo se pueden rechazar solicitudes en estado PENDIENTE");
        }
        Empleado emp = empleadoRepo.findById(sol.getEmpleadoId())
                .orElseThrow(() -> new ResourceNotFoundException("Empleado no encontrado: " + sol.getEmpleadoId()));
        authPort.requireSedeAccess(emp.getSedeId());

        sol.setEstado("RECHAZADA");
        sol.setAprobadorId(authPort.getCurrentUser().id());
        SolicitudVacaciones saved = vacacionesRepo.save(sol);

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "SOLICITUD_VACACIONES",
                saved.getId(),
                "REJECT",
                Map.of("estado", "PENDIENTE"),
                Map.of("estado", "RECHAZADA"),
                ip
        );
        return toVacacionesResponse(saved);
    }

    private AsistenciaResponse toAsistenciaResponse(RegistroAsistencia r) {
        return new AsistenciaResponse(r.getId(), r.getEmpleadoId(), r.getFecha(), r.getHoraEntrada(), r.getHoraSalida(), r.getTipoIncidencia());
    }

    private VacacionesResponse toVacacionesResponse(SolicitudVacaciones s) {
        return new VacacionesResponse(s.getId(), s.getEmpleadoId(), s.getAprobadorId(), s.getFechaInicio(), s.getFechaFin(), s.getDiasSolicitados(), s.getEstado());
    }
}
