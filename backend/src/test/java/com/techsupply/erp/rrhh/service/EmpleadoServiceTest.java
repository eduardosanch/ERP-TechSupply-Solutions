package com.techsupply.erp.rrhh.service;

import com.techsupply.erp.maestra.domain.Departamento;
import com.techsupply.erp.maestra.repository.DepartamentoRepository;
import com.techsupply.erp.rrhh.api.dto.EmpleadoRequest;
import com.techsupply.erp.rrhh.api.dto.EmpleadoResponse;
import com.techsupply.erp.rrhh.api.dto.EmpleadoUpdateRequest;
import com.techsupply.erp.rrhh.api.dto.HistorialLaboralResponse;
import com.techsupply.erp.rrhh.domain.Empleado;
import com.techsupply.erp.rrhh.domain.HistorialLaboral;
import com.techsupply.erp.rrhh.repository.EmpleadoRepository;
import com.techsupply.erp.rrhh.repository.HistorialLaboralRepository;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.crud.CrudSupport;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.security.AuthenticatedUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmpleadoServiceTest {

    @Mock private EmpleadoRepository empleadoRepo;
    @Mock private HistorialLaboralRepository historialRepo;
    @Mock private DepartamentoRepository deptoRepo;
    @Mock private AuthPort authPort;
    @Mock private CrudSupport crudSupport;
    @Mock private AuditLoggerPort auditLogger;

    @InjectMocks
    private EmpleadoService service;

    @Test
    void crearGuardaEmpleadoYHistorialInicial() {
        UUID userId = UUID.randomUUID();
        UUID deptoId = UUID.randomUUID();
        UUID sedeId = UUID.randomUUID();
        UUID empId = UUID.randomUUID();

        Departamento depto = new Departamento();
        ReflectionTestUtils.setField(depto, "id", deptoId);
        depto.setActivo(true);
        depto.setSedeId(sedeId);

        when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(userId, "admin", "admin@erp.mx", null, null, sedeId, Set.of("ADMIN"), Set.of())
        );
        when(empleadoRepo.existsByNumeroEmpleado("EMP-010")).thenReturn(false);
        when(deptoRepo.findById(deptoId)).thenReturn(Optional.of(depto));
        when(empleadoRepo.save(any())).thenAnswer(inv -> {
            Empleado e = inv.getArgument(0);
            ReflectionTestUtils.setField(e, "id", empId);
            return e;
        });
        when(historialRepo.findByEmpleadoIdAndFechaFinVigenciaIsNull(empId)).thenReturn(Optional.empty());

        EmpleadoRequest req = new EmpleadoRequest(
                "emp-010", "Carlos Ruiz", deptoId, LocalDate.of(2026, 1, 15),
                12, "Analista", "INDEFINIDO", new BigDecimal("15000.00")
        );

        EmpleadoResponse res = service.crear(req, "127.0.0.1");

        assertEquals("EMP-010", res.numeroEmpleado());
        assertEquals(sedeId, res.sedeId());
        verify(historialRepo).save(any(HistorialLaboral.class));
        verify(auditLogger).registrar(eq(userId), eq("EMPLEADO"), eq(empId), eq("CREATE"), isNull(), anyMap(), eq("127.0.0.1"));
    }

    @Test
    void crearRechazaNumeroEmpleadoDuplicado() {
        when(empleadoRepo.existsByNumeroEmpleado("EMP-001")).thenReturn(true);
        EmpleadoRequest req = new EmpleadoRequest(
                "emp-001", "Ana", UUID.randomUUID(), LocalDate.now(),
                10, "Dev", "INDEFINIDO", new BigDecimal("12000.00")
        );
        assertThrows(BusinessException.class, () -> service.crear(req, "127.0.0.1"));
    }

    @Test
    void actualizarCierraHistorialVigenteYCreaNuevoCuandoCambiaSalario() {
        UUID userId = UUID.randomUUID();
        UUID deptoId = UUID.randomUUID();
        UUID sedeId = UUID.randomUUID();
        UUID empId = UUID.randomUUID();

        Departamento depto = new Departamento();
        ReflectionTestUtils.setField(depto, "id", deptoId);
        depto.setActivo(true);
        depto.setSedeId(sedeId);

        Empleado emp = new Empleado();
        ReflectionTestUtils.setField(emp, "id", empId);
        emp.setNumeroEmpleado("EMP-002");
        emp.setSedeId(sedeId);
        emp.setDepartamentoId(deptoId);
        emp.setFechaIngreso(LocalDate.of(2025, 1, 1));
        emp.setActivo(true);

        HistorialLaboral vigente = new HistorialLaboral();
        ReflectionTestUtils.setField(vigente, "id", UUID.randomUUID());
        vigente.setEmpleadoId(empId);
        vigente.setDepartamentoId(deptoId);
        vigente.setPuesto("Analista");
        vigente.setTipoContrato("INDEFINIDO");
        vigente.setSalarioBase(new BigDecimal("15000.00"));
        vigente.setFechaInicioVigencia(LocalDate.of(2025, 1, 1));

        when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(userId, "admin", "admin@erp.mx", null, null, sedeId, Set.of("ADMIN"), Set.of())
        );
        when(empleadoRepo.findByIdForUpdate(empId)).thenReturn(Optional.of(emp));
        when(deptoRepo.findById(deptoId)).thenReturn(Optional.of(depto));
        when(empleadoRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(historialRepo.findByEmpleadoIdAndFechaFinVigenciaIsNull(empId)).thenReturn(Optional.of(vigente));

        EmpleadoUpdateRequest req = new EmpleadoUpdateRequest(
                "Carlos Ruiz", deptoId, 14, true, "Analista Sr", "INDEFINIDO", new BigDecimal("20000.00")
        );

        service.actualizar(empId, req, "127.0.0.1");

        assertNotNull(vigente.getFechaFinVigencia());
        verify(historialRepo).saveAndFlush(vigente);
        verify(historialRepo).save(any(HistorialLaboral.class));
    }

    @Test
    void historialValidaAccesoYSedeYRetornaLista() {
        UUID empId = UUID.randomUUID();
        UUID sedeId = UUID.randomUUID();
        Empleado emp = new Empleado();
        ReflectionTestUtils.setField(emp, "id", empId);
        emp.setSedeId(sedeId);

        HistorialLaboral h = new HistorialLaboral();
        ReflectionTestUtils.setField(h, "id", UUID.randomUUID());
        h.setEmpleadoId(empId);
        h.setPuesto("Dev");
        h.setSalarioBase(new BigDecimal("18000.00"));

        when(empleadoRepo.findById(empId)).thenReturn(Optional.of(emp));
        when(historialRepo.findByEmpleadoIdOrderByFechaInicioVigenciaDesc(empId)).thenReturn(List.of(h));

        List<HistorialLaboralResponse> res = service.historial(empId);

        assertEquals(1, res.size());
        verify(authPort).requireSedeAccess(sedeId);
    }
}
