package com.techsupply.erp.rrhh.service;

import com.techsupply.erp.contabilidad.domain.CuentaContable;
import com.techsupply.erp.contabilidad.repository.CuentaContableRepository;
import com.techsupply.erp.contabilidad.service.AsientoContableService;
import com.techsupply.erp.rrhh.api.dto.GenerarNominaRequest;
import com.techsupply.erp.rrhh.api.dto.NominaResponse;
import com.techsupply.erp.rrhh.api.dto.PagarNominaRequest;
import com.techsupply.erp.rrhh.api.dto.PagoNominaResponse;
import com.techsupply.erp.rrhh.domain.*;
import com.techsupply.erp.rrhh.repository.*;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.crud.CrudSupport;
import com.techsupply.erp.shared.document.DocumentoOrigenService;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.security.AuthenticatedUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.springframework.transaction.PlatformTransactionManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NominaServiceTest {

    @Mock private NominaRepository nominaRepo;
    @Mock private DetalleNominaRepository detalleRepo;
    @Mock private PagoNominaRepository pagoRepo;
    @Mock private EmpleadoRepository empleadoRepo;
    @Mock private HistorialLaboralRepository historialRepo;
    @Mock private RegistroAsistenciaRepository asistenciaRepo;
    @Mock private CuentaContableRepository cuentaRepo;
    @Mock private DocumentoOrigenService docOrigenService;
    @Mock private AsientoContableService asientoService;
    @Mock private AuthPort authPort;
    @Mock private AuditLoggerPort auditLogger;
    @Mock private com.techsupply.erp.shared.concurrency.NominaLockPort nominaLock;
    @Mock private Query advisoryQuery;
    @Mock private PlatformTransactionManager txManager;

    private NominaService service;

    @BeforeEach
    void setUp() {
        CrudSupport crudSupport = new CrudSupport(authPort, auditLogger);
        service = new NominaService(
                nominaRepo, detalleRepo, pagoRepo, empleadoRepo, historialRepo,
                asistenciaRepo, cuentaRepo, docOrigenService, asientoService,
                authPort, crudSupport, auditLogger, nominaLock
        );
        lenient().when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(UUID.randomUUID(), "admin", "admin@techsupply.mx", null, null, null, Set.of("ADMIN"), Set.of())
        );
        lenient().when(authPort.hasGlobalSedeAccess()).thenReturn(true);
    }

    @Test
    void generarBorradorCalculaPercepcionesDeduccionesYNeto() {
        UUID empId = UUID.randomUUID();
        UUID deptoId = UUID.randomUUID();

        Empleado emp = mock(Empleado.class);
        when(emp.getId()).thenReturn(empId);
        when(emp.getFechaIngreso()).thenReturn(LocalDate.of(2025, 1, 15));

        HistorialLaboral hist = new HistorialLaboral();
        hist.setEmpleadoId(empId);
        hist.setDepartamentoId(deptoId);
        hist.setSalarioBase(new BigDecimal("15000.00"));

        RegistroAsistencia falta = new RegistroAsistencia();
        falta.setTipoIncidencia("FALTA");

        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fin = LocalDate.of(2026, 12, 15);

        when(nominaRepo.findOverlappingForUpdate(inicio, fin)).thenReturn(List.of());
        when(empleadoRepo.findByActivoTrue()).thenReturn(List.of(emp));
        when(historialRepo.findVigentesEnPeriodo(empId, inicio, fin)).thenReturn(List.of(hist));
        when(asistenciaRepo.findByEmpleadoIdAndFechaBetween(empId, inicio, fin)).thenReturn(List.of(falta));
        when(nominaRepo.save(any(Nomina.class))).thenAnswer(inv -> {
            Nomina n = spy(inv.getArgument(0, Nomina.class));
            lenient().when(n.getId()).thenReturn(UUID.randomUUID());
            return n;
        });
        when(detalleRepo.findByNominaId(any())).thenReturn(List.of());

        NominaResponse res = service.generarBorrador(new GenerarNominaRequest(inicio, fin, LocalDate.of(2026, 12, 15)), "127.0.0.1");

        assertThat(res.estado()).isEqualTo("BORRADOR");
        assertThat(res.totalPercepciones()).isEqualByComparingTo("7000.00");
        assertThat(res.totalDeducciones()).isEqualByComparingTo("700.00");
        assertThat(res.totalNeto()).isEqualByComparingTo("6300.00");
    }

    @Test
    void generarBorradorRechazaPeriodoSuperpuesto() {
        LocalDate inicio = LocalDate.of(2026, 12, 10);
        LocalDate fin = LocalDate.of(2026, 12, 20);
        when(nominaRepo.findOverlappingForUpdate(inicio, fin)).thenReturn(List.of(new Nomina()));

        assertThatThrownBy(() -> service.generarBorrador(new GenerarNominaRequest(inicio, fin, fin), "127.0.0.1"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("superpone");
    }

    @Test
    void confirmarYPagarNominaGeneranAsientosAutomaticos() {
        UUID nomId = UUID.randomUUID();
        Nomina nom = spy(new Nomina());
        lenient().when(nom.getId()).thenReturn(nomId);
        nom.setPeriodoInicio(LocalDate.of(2026, 12, 1));
        nom.setPeriodoFin(LocalDate.of(2026, 12, 15));
        nom.setTotalPercepciones(new BigDecimal("7000.00"));
        nom.setTotalDeducciones(new BigDecimal("700.00"));
        nom.setTotalNeto(new BigDecimal("6300.00"));
        nom.setEstado("BORRADOR");

        CuentaContable c5201 = mock(CuentaContable.class);
        when(c5201.getId()).thenReturn(UUID.randomUUID());
        when(c5201.isActivo()).thenReturn(true);

        CuentaContable c2103 = mock(CuentaContable.class);
        when(c2103.getId()).thenReturn(UUID.randomUUID());
        when(c2103.isActivo()).thenReturn(true);

        CuentaContable c2104 = mock(CuentaContable.class);
        when(c2104.getId()).thenReturn(UUID.randomUUID());
        when(c2104.isActivo()).thenReturn(true);

        CuentaContable c1101 = mock(CuentaContable.class);
        when(c1101.getId()).thenReturn(UUID.randomUUID());
        when(c1101.isActivo()).thenReturn(true);

        when(nominaRepo.findByIdForUpdate(nomId)).thenReturn(Optional.of(nom));
        when(cuentaRepo.findByCodigo("5201")).thenReturn(Optional.of(c5201));
        when(cuentaRepo.findByCodigo("2103")).thenReturn(Optional.of(c2103));
        when(cuentaRepo.findByCodigo("2104")).thenReturn(Optional.of(c2104));
        when(cuentaRepo.findByCodigo("1101")).thenReturn(Optional.of(c1101));
        when(nominaRepo.save(any(Nomina.class))).thenAnswer(inv -> inv.getArgument(0));
        when(detalleRepo.findByNominaId(any())).thenReturn(List.of());
        when(docOrigenService.registrarOEncontrar(anyString(), any(), anyString())).thenReturn(UUID.randomUUID());

        NominaResponse conf = service.confirmar(nomId, "127.0.0.1");
        assertThat(conf.estado()).isEqualTo("CONFIRMADA");

        when(pagoRepo.findByIdempotencyKey("nom-key-1")).thenReturn(Optional.empty());
        when(pagoRepo.findByNominaId(any())).thenReturn(Optional.empty());
        when(pagoRepo.saveAndFlush(any(PagoNomina.class))).thenAnswer(inv -> {
            PagoNomina p = spy(inv.getArgument(0, PagoNomina.class));
            lenient().when(p.getId()).thenReturn(UUID.randomUUID());
            return p;
        });

        PagoNominaResponse pago = service.pagar(nomId, new PagarNominaRequest("SPEI-NOM-01", "nom-key-1"), "127.0.0.1");
        assertThat(pago.monto()).isEqualByComparingTo("6300.00");
        assertThat(nom.getEstado()).isEqualTo("PAGADA");
        assertThat(nom.getFechaPago()).isNotNull();
        verify(asientoService, times(2)).generarAsientoAutomatico(any(), anyString(), anyList(), anyString());
    }
}
