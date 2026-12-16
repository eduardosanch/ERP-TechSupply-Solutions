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
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.security.AuthenticatedUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CatalogoContableServiceTest {

    @Mock private CuentaContableRepository cuentaRepo;
    @Mock private PeriodoContableRepository periodoRepo;
    @Mock private PresupuestoDepartamentoRepository presupuestoRepo;
    @Mock private DepartamentoRepository deptoRepo;
    @Mock private AuthPort authPort;
    @Mock private CrudSupport crudSupport;
    @Mock private AuditLoggerPort auditLogger;

    @InjectMocks
    private CatalogoContableService service;

    @Test
    void crearCuentaExitoso() {
        UUID userId = UUID.randomUUID();
        UUID ctaId = UUID.randomUUID();
        when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(userId, "admin", "a@erp.mx", null, null, null, Set.of("ADMIN"), Set.of())
        );
        when(cuentaRepo.existsByCodigo("1105")).thenReturn(false);
        when(cuentaRepo.save(any())).thenAnswer(inv -> {
            CuentaContable c = inv.getArgument(0);
            ReflectionTestUtils.setField(c, "id", ctaId);
            return c;
        });

        CuentaContableResponse res = service.crearCuenta(
                new CuentaContableRequest("1105", "Inversiones", "ACTIVO", "DEUDORA", 2, null), "127.0.0.1"
        );

        assertEquals("1105", res.codigo());
        assertTrue(res.activo());
        verify(auditLogger).registrar(eq(userId), eq("CUENTA_CONTABLE"), eq(ctaId), eq("CREATE"), isNull(), anyMap(), eq("127.0.0.1"));
    }

    @Test
    void crearCuentaRechazaCodigoDuplicado() {
        when(cuentaRepo.existsByCodigo("1101")).thenReturn(true);
        assertThrows(BusinessException.class, () ->
                service.crearCuenta(new CuentaContableRequest("1101", "Bancos", "ACTIVO", "DEUDORA", 2, null), "127.0.0.1"));
    }

    @Test
    void abrirPeriodoExitoso() {
        UUID userId = UUID.randomUUID();
        UUID perId = UUID.randomUUID();
        when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(userId, "admin", "a@erp.mx", null, null, null, Set.of("ADMIN"), Set.of())
        );
        when(periodoRepo.findByAnioAndMes(2026, 12)).thenReturn(Optional.empty());
        when(periodoRepo.save(any())).thenAnswer(inv -> {
            PeriodoContable p = inv.getArgument(0);
            ReflectionTestUtils.setField(p, "id", perId);
            return p;
        });

        PeriodoContableResponse res = service.abrirPeriodo(new PeriodoContableRequest(2026, 12), "127.0.0.1");
        assertEquals("ABIERTO", res.estado());
    }

    @Test
    void cerrarPeriodoRechazaSiYaEstaCerrado() {
        UUID perId = UUID.randomUUID();
        PeriodoContable p = new PeriodoContable();
        ReflectionTestUtils.setField(p, "id", perId);
        p.setEstado("CERRADO");
        when(periodoRepo.findByIdForUpdate(perId)).thenReturn(Optional.of(p));

        assertThrows(BusinessException.class, () -> service.cerrarPeriodo(perId, "127.0.0.1"));
    }

    @Test
    void asignarPresupuestoCreaNuevo() {
        UUID userId = UUID.randomUUID();
        UUID deptoId = UUID.randomUUID();
        UUID sedeId = UUID.randomUUID();
        UUID presId = UUID.randomUUID();

        Departamento d = new Departamento();
        ReflectionTestUtils.setField(d, "id", deptoId);
        d.setSedeId(sedeId);

        when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(userId, "admin", "a@erp.mx", null, null, sedeId, Set.of("ADMIN"), Set.of())
        );
        when(deptoRepo.findById(deptoId)).thenReturn(Optional.of(d));
        when(presupuestoRepo.findByDepartamentoIdAndAnioAndMes(deptoId, 2026, 12)).thenReturn(Optional.empty());
        when(presupuestoRepo.save(any())).thenAnswer(inv -> {
            PresupuestoDepartamento p = inv.getArgument(0);
            ReflectionTestUtils.setField(p, "id", presId);
            return p;
        });

        PresupuestoResponse res = service.asignarPresupuesto(
                new PresupuestoRequest(deptoId, 2026, 12, new BigDecimal("50000.00")), "127.0.0.1"
        );
        assertEquals(new BigDecimal("50000.00"), res.disponible());
    }

    @Test
    void asignarPresupuestoRechazaMontoMenorAUtilizado() {
        UUID deptoId = UUID.randomUUID();
        UUID sedeId = UUID.randomUUID();
        UUID presId = UUID.randomUUID();

        Departamento d = new Departamento();
        ReflectionTestUtils.setField(d, "id", deptoId);
        d.setSedeId(sedeId);

        PresupuestoDepartamento existente = new PresupuestoDepartamento();
        ReflectionTestUtils.setField(existente, "id", presId);
        existente.setMontoComprometido(new BigDecimal("10000.00"));
        existente.setMontoEjercido(new BigDecimal("5000.00"));

        when(deptoRepo.findById(deptoId)).thenReturn(Optional.of(d));
        when(presupuestoRepo.findByDepartamentoIdAndAnioAndMes(deptoId, 2026, 12)).thenReturn(Optional.of(existente));
        when(presupuestoRepo.findByIdForUpdate(presId)).thenReturn(Optional.of(existente));

        assertThrows(BusinessException.class, () ->
                service.asignarPresupuesto(new PresupuestoRequest(deptoId, 2026, 12, new BigDecimal("12000.00")), "127.0.0.1"));
    }
}
