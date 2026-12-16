package com.techsupply.erp.contabilidad.service;

import com.techsupply.erp.compras.domain.CuentaPorPagar;
import com.techsupply.erp.compras.repository.CuentaPorPagarRepository;
import com.techsupply.erp.contabilidad.api.dto.PagoProveedorRequest;
import com.techsupply.erp.contabilidad.api.dto.PagoProveedorResponse;
import com.techsupply.erp.contabilidad.domain.CuentaContable;
import com.techsupply.erp.contabilidad.domain.PagoProveedor;
import com.techsupply.erp.contabilidad.repository.CuentaContableRepository;
import com.techsupply.erp.contabilidad.repository.PagoProveedorRepository;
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
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TesoreriaContableServiceTest {

    @Mock private PagoProveedorRepository pagoProvRepo;
    @Mock private CuentaPorPagarRepository cxpRepo;
    @Mock private CuentaContableRepository cuentaRepo;
    @Mock private DocumentoOrigenService docOrigenService;
    @Mock private AsientoContableService asientoService;
    @Mock private AuthPort authPort;
    @Mock private AuditLoggerPort auditLogger;

    private TesoreriaContableService service;

    @BeforeEach
    void setUp() {
        CrudSupport crudSupport = new CrudSupport(authPort, auditLogger);
        service = new TesoreriaContableService(
                pagoProvRepo, cxpRepo, cuentaRepo, docOrigenService,
                asientoService, authPort, crudSupport, auditLogger
        );
        lenient().when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(UUID.randomUUID(), "admin", "admin@techsupply.mx", null, null, null, Set.of("ADMIN"), Set.of())
        );
    }

    @Test
    void pagarProveedorActualizaCxpYGeneraAsientoAutomatico() {
        UUID cxpId = UUID.randomUUID();
        CuentaPorPagar cxp = spy(new CuentaPorPagar());
        doReturn(cxpId).when(cxp).getId();
        cxp.setMonto(new BigDecimal("1000.00"));
        cxp.setSaldoPendiente(new BigDecimal("1000.00"));
        cxp.setEstado("PENDIENTE");
        when(cxpRepo.findByIdForUpdate(cxpId)).thenReturn(Optional.of(cxp));

        when(pagoProvRepo.saveAndFlush(any(PagoProveedor.class))).thenAnswer(inv -> inv.getArgument(0));
        when(docOrigenService.registrarOEncontrar(eq("PAGO_PROVEEDOR"), any(), any())).thenReturn(UUID.randomUUID());

        CuentaContable cProv = spy(new CuentaContable());
        doReturn(UUID.randomUUID()).when(cProv).getId();
        CuentaContable cBan = spy(new CuentaContable());
        doReturn(UUID.randomUUID()).when(cBan).getId();
        when(cuentaRepo.findByCodigo("2101")).thenReturn(Optional.of(cProv));
        when(cuentaRepo.findByCodigo("1101")).thenReturn(Optional.of(cBan));

        PagoProveedorResponse resp = service.pagarProveedor(new PagoProveedorRequest(
                cxpId, new BigDecimal("1000.00"), "TRANSFERENCIA", "SPEI-01", "pp-key-01"
        ), "127.0.0.1");

        assertThat(resp.monto()).isEqualByComparingTo("1000.00");
        assertThat(cxp.getSaldoPendiente()).isEqualByComparingTo("0.00");
        assertThat(cxp.getEstado()).isEqualTo("PAGADA");
        verify(asientoService).generarAsientoAutomatico(any(), contains("Pago a proveedor"), any(), eq("127.0.0.1"));
    }

    @Test
    void pagarProveedorRechazaSiExcedeSaldo() {
        UUID cxpId = UUID.randomUUID();
        CuentaPorPagar cxp = new CuentaPorPagar();
        cxp.setSaldoPendiente(new BigDecimal("500.00"));
        cxp.setEstado("PARCIAL");
        when(cxpRepo.findByIdForUpdate(cxpId)).thenReturn(Optional.of(cxp));

        assertThatThrownBy(() -> service.pagarProveedor(new PagoProveedorRequest(
                cxpId, new BigDecimal("600.00"), "TRANSFERENCIA", "SPEI-02", "pp-key-02"
        ), "127.0.0.1")).isInstanceOf(BusinessException.class);
        verify(pagoProvRepo, never()).save(any());
    }
}
