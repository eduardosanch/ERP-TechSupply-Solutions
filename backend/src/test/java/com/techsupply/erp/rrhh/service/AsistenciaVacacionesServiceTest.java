package com.techsupply.erp.rrhh.service;

import com.techsupply.erp.rrhh.api.dto.AsistenciaRequest;
import com.techsupply.erp.rrhh.api.dto.AsistenciaResponse;
import com.techsupply.erp.rrhh.api.dto.VacacionesRequest;
import com.techsupply.erp.rrhh.api.dto.VacacionesResponse;
import com.techsupply.erp.rrhh.domain.Empleado;
import com.techsupply.erp.rrhh.domain.RegistroAsistencia;
import com.techsupply.erp.rrhh.domain.SolicitudVacaciones;
import com.techsupply.erp.rrhh.repository.EmpleadoRepository;
import com.techsupply.erp.rrhh.repository.RegistroAsistenciaRepository;
import com.techsupply.erp.rrhh.repository.SolicitudVacacionesRepository;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.crud.CrudSupport;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.security.AuthenticatedUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AsistenciaVacacionesServiceTest {

    @Mock private RegistroAsistenciaRepository asistenciaRepo;
    @Mock private SolicitudVacacionesRepository vacacionesRepo;
    @Mock private EmpleadoRepository empleadoRepo;
    @Mock private AuthPort authPort;
    @Mock private AuditLoggerPort auditLogger;

    private AsistenciaVacacionesService service;

    @BeforeEach
    void setUp() {
        CrudSupport crudSupport = new CrudSupport(authPort, auditLogger);
        service = new AsistenciaVacacionesService(asistenciaRepo, vacacionesRepo, empleadoRepo, authPort, crudSupport, auditLogger);
        lenient().when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(UUID.randomUUID(), "admin", "admin@techsupply.mx", null, null, null, Set.of("ADMIN"), Set.of())
        );
        lenient().when(authPort.hasGlobalSedeAccess()).thenReturn(true);
    }

    @Test
    void aprobarVacacionesDescuentaDiasYActualizaEstado() {
        UUID solId = UUID.randomUUID();
        UUID empId = UUID.randomUUID();

        SolicitudVacaciones sol = new SolicitudVacaciones();
        sol.setEmpleadoId(empId);
        sol.setFechaInicio(LocalDate.of(2026, 12, 20));
        sol.setFechaFin(LocalDate.of(2026, 12, 22));
        sol.setDiasSolicitados(3);
        sol.setEstado("PENDIENTE");

        Empleado emp = new Empleado();
        emp.setSedeId(UUID.randomUUID());
        emp.setDiasVacacionesDisponibles(12);
        ReflectionTestUtils.setField(emp, "id", empId);
        emp.setActivo(true);

        when(vacacionesRepo.findByIdForUpdate(solId)).thenReturn(Optional.of(sol));
        when(empleadoRepo.findByIdForUpdate(empId)).thenReturn(Optional.of(emp));
        when(vacacionesRepo.save(any(SolicitudVacaciones.class))).thenAnswer(inv -> inv.getArgument(0));

        VacacionesResponse res = service.aprobarVacaciones(solId, "127.0.0.1");

        assertThat(res.estado()).isEqualTo("APROBADA");
        assertThat(emp.getDiasVacacionesDisponibles()).isEqualTo(9);
    }

    @Test
    void solicitarVacacionesRechazaSiNoAlcanzanDias() {
        UUID empId = UUID.randomUUID();
        Empleado emp = new Empleado();
        emp.setSedeId(UUID.randomUUID());
        emp.setDiasVacacionesDisponibles(2);
        ReflectionTestUtils.setField(emp, "id", empId);
        emp.setActivo(true);

        when(empleadoRepo.findById(empId)).thenReturn(Optional.of(emp));

        VacacionesRequest req = new VacacionesRequest(empId, LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 24));
        assertThatThrownBy(() -> service.solicitarVacaciones(req, "127.0.0.1"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("insuficientes");
    }

    @Test
    void registrarAsistenciaExitosoGuardaYRetornaTipoIncidencia() {
        UUID empId = UUID.randomUUID();
        Empleado emp = new Empleado();
        emp.setSedeId(UUID.randomUUID());
        ReflectionTestUtils.setField(emp, "id", empId);
        emp.setActivo(true);

        when(empleadoRepo.findById(empId)).thenReturn(Optional.of(emp));
        when(asistenciaRepo.save(any(RegistroAsistencia.class))).thenAnswer(inv -> inv.getArgument(0));

        AsistenciaRequest req = new AsistenciaRequest(
                empId, LocalDate.of(2026, 12, 14), LocalTime.of(9, 0), LocalTime.of(18, 0), "NORMAL"
        );
        AsistenciaResponse res = service.registrarAsistencia(req, "127.0.0.1");

        assertThat(res.tipoIncidencia()).isEqualTo("NORMAL");
    }

    @Test
    void solicitarVacacionesExitosoCreaSolicitudPendiente() {
        UUID empId = UUID.randomUUID();
        Empleado emp = new Empleado();
        emp.setSedeId(UUID.randomUUID());
        emp.setDiasVacacionesDisponibles(10);
        ReflectionTestUtils.setField(emp, "id", empId);
        emp.setActivo(true);

        when(empleadoRepo.findById(empId)).thenReturn(Optional.of(emp));
        when(vacacionesRepo.save(any(SolicitudVacaciones.class))).thenAnswer(inv -> inv.getArgument(0));

        VacacionesRequest req = new VacacionesRequest(empId, LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 22));
        VacacionesResponse res = service.solicitarVacaciones(req, "127.0.0.1");

        assertThat(res.estado()).isEqualTo("PENDIENTE");
        assertThat(res.diasSolicitados()).isEqualTo(3);
    }

    @Test
    void solicitarVacacionesRechazaTraslapeConOtraSolicitud() {
        UUID empId = UUID.randomUUID();
        Empleado emp = new Empleado();
        emp.setSedeId(UUID.randomUUID());
        emp.setDiasVacacionesDisponibles(10);
        ReflectionTestUtils.setField(emp, "id", empId);
        emp.setActivo(true);

        when(empleadoRepo.findById(empId)).thenReturn(Optional.of(emp));
        when(vacacionesRepo.existsSuperpuesta(eq(empId), any(), any(), any()))
                .thenReturn(true);

        VacacionesRequest req = new VacacionesRequest(empId, LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 22));
        assertThatThrownBy(() -> service.solicitarVacaciones(req, "127.0.0.1"))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void rechazarVacacionesActualizaEstadoARechazada() {
        UUID solId = UUID.randomUUID();
        UUID empId = UUID.randomUUID();

        SolicitudVacaciones sol = new SolicitudVacaciones();
        sol.setEmpleadoId(empId);
        sol.setEstado("PENDIENTE");

        Empleado emp = new Empleado();
        emp.setSedeId(UUID.randomUUID());

        when(vacacionesRepo.findByIdForUpdate(solId)).thenReturn(Optional.of(sol));
        when(empleadoRepo.findById(empId)).thenReturn(Optional.of(emp));
        when(vacacionesRepo.save(any(SolicitudVacaciones.class))).thenAnswer(inv -> inv.getArgument(0));

        VacacionesResponse res = service.rechazarVacaciones(solId, "127.0.0.1");
        assertThat(res.estado()).isEqualTo("RECHAZADA");
    }
}
