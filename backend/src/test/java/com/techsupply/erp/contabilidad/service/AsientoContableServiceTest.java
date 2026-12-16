package com.techsupply.erp.contabilidad.service;

import com.techsupply.erp.contabilidad.api.dto.AsientoContableRequest;
import com.techsupply.erp.contabilidad.api.dto.AsientoContableResponse;
import com.techsupply.erp.contabilidad.api.dto.BalanzaLineaResponse;
import com.techsupply.erp.contabilidad.api.dto.DetalleAsientoRequest;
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
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.security.AuthenticatedUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AsientoContableServiceTest {

    @Mock private AsientoContableRepository asientoRepo;
    @Mock private DetalleAsientoRepository detalleRepo;
    @Mock private PeriodoContableRepository periodoRepo;
    @Mock private CuentaContableRepository cuentaRepo;
    @Mock private DocumentoOrigenService docOrigenService;
    @Mock private AuthPort authPort;
    @Mock private AuditLoggerPort auditLogger;

    private AsientoContableService service;

    @BeforeEach
    void setUp() {
        CrudSupport crudSupport = new CrudSupport(authPort, auditLogger);
        service = new AsientoContableService(
                asientoRepo, detalleRepo, periodoRepo, cuentaRepo,
                docOrigenService, authPort, crudSupport, auditLogger
        );
        lenient().when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(UUID.randomUUID(), "admin", "admin@techsupply.mx", null, null, null, Set.of("ADMIN"), Set.of())
        );
    }

    @Test
    void crearAsientoManualRechazaPeriodoCerrado() {
        UUID periodoId = UUID.randomUUID();
        PeriodoContable p = new PeriodoContable();
        p.setAnio(2026);
        p.setMes(11);
        p.setEstado("CERRADO");
        when(periodoRepo.findByIdForUpdate(periodoId)).thenReturn(Optional.of(p));

        AsientoContableRequest req = new AsientoContableRequest(
                periodoId, "Póliza cierre", null,
                List.of(
                        new DetalleAsientoRequest(UUID.randomUUID(), new BigDecimal("100.00"), BigDecimal.ZERO, "Cargo"),
                        new DetalleAsientoRequest(UUID.randomUUID(), BigDecimal.ZERO, new BigDecimal("100.00"), "Abono")
                )
        );

        assertThatThrownBy(() -> service.crearAsientoManual(req, "127.0.0.1"))
                .isInstanceOf(BusinessException.class);
        verify(asientoRepo, never()).save(any());
    }

    @Test
    void crearAsientoManualRechazaSiNoCumplePartidaDoble() {
        UUID periodoId = UUID.randomUUID();
        UUID c1 = UUID.randomUUID();
        UUID c2 = UUID.randomUUID();

        PeriodoContable p = spy(new PeriodoContable());
        p.setEstado("ABIERTO");
        when(periodoRepo.findByIdForUpdate(periodoId)).thenReturn(Optional.of(p));

        CuentaContable cta1 = new CuentaContable();
        cta1.setActivo(true);
        CuentaContable cta2 = new CuentaContable();
        cta2.setActivo(true);
        when(cuentaRepo.findById(c1)).thenReturn(Optional.of(cta1));
        when(cuentaRepo.findById(c2)).thenReturn(Optional.of(cta2));

        AsientoContableRequest req = new AsientoContableRequest(
                periodoId, "Descuadrada", null,
                List.of(
                        new DetalleAsientoRequest(c1, new BigDecimal("500.00"), BigDecimal.ZERO, "Cargo"),
                        new DetalleAsientoRequest(c2, BigDecimal.ZERO, new BigDecimal("400.00"), "Abono")
                )
        );

        assertThatThrownBy(() -> service.crearAsientoManual(req, "127.0.0.1"))
                .isInstanceOf(BusinessException.class);
        verify(asientoRepo, never()).save(any());
    }

    @Test
    void crearAsientoBalanceadoYCalculaBalanza() {
        UUID periodoId = UUID.randomUUID();
        UUID c1 = UUID.randomUUID();
        UUID c2 = UUID.randomUUID();

        PeriodoContable p = spy(new PeriodoContable());
        doReturn(periodoId).when(p).getId();
        p.setEstado("ABIERTO");
        when(periodoRepo.findByIdForUpdate(periodoId)).thenReturn(Optional.of(p));

        CuentaContable cta1 = spy(new CuentaContable());
        doReturn(c1).when(cta1).getId();
        cta1.setCodigo("1101");
        cta1.setNombre("Bancos");
        cta1.setTipo("ACTIVO");
        cta1.setNaturaleza("DEUDORA");
        cta1.setActivo(true);

        CuentaContable cta2 = spy(new CuentaContable());
        doReturn(c2).when(cta2).getId();
        cta2.setCodigo("3101");
        cta2.setNombre("Capital");
        cta2.setTipo("CAPITAL");
        cta2.setNaturaleza("ACREEDORA");
        cta2.setActivo(true);

        when(cuentaRepo.findById(c1)).thenReturn(Optional.of(cta1));
        when(cuentaRepo.findById(c2)).thenReturn(Optional.of(cta2));
        when(docOrigenService.registrarOEncontrar(eq("MANUAL"), any(), any())).thenReturn(UUID.randomUUID());
        when(asientoRepo.save(any(AsientoContable.class))).thenAnswer(inv -> inv.getArgument(0));

        AsientoContableResponse res = service.crearAsientoManual(new AsientoContableRequest(
                periodoId, "Aportación inicial", null,
                List.of(
                        new DetalleAsientoRequest(c1, new BigDecimal("10000.00"), BigDecimal.ZERO, "Depósito"),
                        new DetalleAsientoRequest(c2, BigDecimal.ZERO, new BigDecimal("10000.00"), "Capital")
                )
        ), "127.0.0.1");

        assertThat(res.numeroPoliza()).startsWith("POL-");
        verify(detalleRepo, times(2)).save(any(DetalleAsiento.class));

        DetalleAsiento d1 = new DetalleAsiento();
        d1.setCuentaId(c1);
        d1.setDebe(new BigDecimal("10000.00"));
        d1.setHaber(BigDecimal.ZERO);
        DetalleAsiento d2 = new DetalleAsiento();
        d2.setCuentaId(c2);
        d2.setDebe(BigDecimal.ZERO);
        d2.setHaber(new BigDecimal("10000.00"));
        when(cuentaRepo.findAllByOrderByCodigoAsc()).thenReturn(List.of(cta1, cta2));
        when(detalleRepo.findAll()).thenReturn(List.of(d1, d2));

        List<BalanzaLineaResponse> balanza = service.balanzaComprobacion(null);
        assertThat(balanza).hasSize(2);
        assertThat(balanza.get(0).saldo()).isEqualByComparingTo("10000.00");
        assertThat(balanza.get(1).saldo()).isEqualByComparingTo("10000.00");
    }
}
