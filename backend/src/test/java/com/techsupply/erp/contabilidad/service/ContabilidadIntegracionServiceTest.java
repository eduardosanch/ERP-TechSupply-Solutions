package com.techsupply.erp.contabilidad.service;

import com.techsupply.erp.contabilidad.domain.CuentaContable;
import com.techsupply.erp.contabilidad.domain.PresupuestoDepartamento;
import com.techsupply.erp.contabilidad.repository.CuentaContableRepository;
import com.techsupply.erp.contabilidad.repository.PresupuestoDepartamentoRepository;
import com.techsupply.erp.shared.document.DocumentoOrigenService;
import com.techsupply.erp.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContabilidadIntegracionServiceTest {

    @Mock private PresupuestoDepartamentoRepository presupuestoRepo;
    @Mock private CuentaContableRepository cuentaRepo;
    @Mock private DocumentoOrigenService docOrigenService;
    @Mock private AsientoContableService asientoService;

    @InjectMocks
    private ContabilidadIntegracionService service;

    private PresupuestoDepartamento presupuesto(BigDecimal asignado, BigDecimal comprometido, BigDecimal ejercido) {
        PresupuestoDepartamento p = new PresupuestoDepartamento();
        ReflectionTestUtils.setField(p, "id", UUID.randomUUID());
        p.setMontoAsignado(asignado);
        p.setMontoComprometido(comprometido);
        p.setMontoEjercido(ejercido);
        return p;
    }

    private CuentaContable cuenta(String codigo) {
        CuentaContable c = new CuentaContable();
        ReflectionTestUtils.setField(c, "id", UUID.randomUUID());
        c.setCodigo(codigo);
        c.setActivo(true);
        return c;
    }

    @Test
    void comprometerPresupuestoIncrementaComprometido() {
        UUID deptoId = UUID.randomUUID();
        PresupuestoDepartamento p = presupuesto(new BigDecimal("10000"), BigDecimal.ZERO, BigDecimal.ZERO);
        when(presupuestoRepo.findByDepartamentoIdAndAnioAndMesForUpdate(deptoId, 2026, 12)).thenReturn(Optional.of(p));

        service.comprometerPresupuesto(deptoId, new BigDecimal("2500"), YearMonth.of(2026, 12));

        assertEquals(new BigDecimal("2500"), p.getMontoComprometido());
        verify(presupuestoRepo).save(p);
    }

    @Test
    void comprometerPresupuestoRechazaCuandoInsuficiente() {
        UUID deptoId = UUID.randomUUID();
        PresupuestoDepartamento p = presupuesto(new BigDecimal("1000"), new BigDecimal("800"), BigDecimal.ZERO);
        when(presupuestoRepo.findByDepartamentoIdAndAnioAndMesForUpdate(deptoId, 2026, 12)).thenReturn(Optional.of(p));

        assertThrows(BusinessException.class, () ->
                service.comprometerPresupuesto(deptoId, new BigDecimal("500"), YearMonth.of(2026, 12)));
    }

    @Test
    void ajustarCompromisoAumentaYReduceCorrectamente() {
        UUID deptoId = UUID.randomUUID();
        PresupuestoDepartamento p = presupuesto(new BigDecimal("10000"), new BigDecimal("3000"), BigDecimal.ZERO);
        when(presupuestoRepo.findByDepartamentoIdAndAnioAndMesForUpdate(deptoId, 2026, 12)).thenReturn(Optional.of(p));

        service.ajustarCompromiso(deptoId, new BigDecimal("3000"), new BigDecimal("4500"), YearMonth.of(2026, 12));
        assertEquals(new BigDecimal("4500"), p.getMontoComprometido());

        service.ajustarCompromiso(deptoId, new BigDecimal("4500"), new BigDecimal("2000"), YearMonth.of(2026, 12));
        assertEquals(new BigDecimal("2000"), p.getMontoComprometido());
    }

    @Test
    void liberarCompromisoNuncaBajaDeCero() {
        UUID deptoId = UUID.randomUUID();
        PresupuestoDepartamento p = presupuesto(new BigDecimal("10000"), new BigDecimal("500"), BigDecimal.ZERO);
        when(presupuestoRepo.findByDepartamentoIdAndAnioAndMesForUpdate(deptoId, 2026, 12)).thenReturn(Optional.of(p));

        service.liberarCompromiso(deptoId, new BigDecimal("900"), YearMonth.of(2026, 12));
        assertEquals(BigDecimal.ZERO, p.getMontoComprometido());
    }

    @Test
    void ejercerPresupuestoLiberaCompromisoYSumaEjercido() {
        UUID deptoId = UUID.randomUUID();
        PresupuestoDepartamento p = presupuesto(new BigDecimal("10000"), new BigDecimal("3000"), BigDecimal.ZERO);
        when(presupuestoRepo.findByDepartamentoIdAndAnioAndMesForUpdate(deptoId, 2026, 12)).thenReturn(Optional.of(p));

        service.ejercerPresupuesto(deptoId, new BigDecimal("3500"), YearMonth.of(2026, 12));

        assertEquals(BigDecimal.ZERO, p.getMontoComprometido());
        assertEquals(new BigDecimal("3500"), p.getMontoEjercido());
    }

    @Test
    void contabilizarRecepcionCompraGeneraAsientoInventarioProveedores() {
        UUID recId = UUID.randomUUID();
        UUID docId = UUID.randomUUID();
        when(cuentaRepo.findByCodigo("1104")).thenReturn(Optional.of(cuenta("1104")));
        when(cuentaRepo.findByCodigo("2101")).thenReturn(Optional.of(cuenta("2101")));
        when(docOrigenService.registrarOEncontrar("RECEPCION_BIENES", recId, "REC-01")).thenReturn(docId);

        service.contabilizarRecepcionCompra(recId, "REC-01", new BigDecimal("1200.00"), "127.0.0.1");

        verify(asientoService).generarAsientoAutomatico(eq(docId), contains("REC-01"), argThat(l -> l.size() == 2), eq("127.0.0.1"));
    }

    @Test
    void contabilizarFacturaVentaIncluyeIvaYCostoVentas() {
        UUID facId = UUID.randomUUID();
        UUID docId = UUID.randomUUID();
        when(cuentaRepo.findByCodigo("1102")).thenReturn(Optional.of(cuenta("1102")));
        when(cuentaRepo.findByCodigo("4101")).thenReturn(Optional.of(cuenta("4101")));
        when(cuentaRepo.findByCodigo("2102")).thenReturn(Optional.of(cuenta("2102")));
        when(cuentaRepo.findByCodigo("5101")).thenReturn(Optional.of(cuenta("5101")));
        when(cuentaRepo.findByCodigo("1104")).thenReturn(Optional.of(cuenta("1104")));
        when(docOrigenService.registrarOEncontrar("FACTURA_VENTA", facId, "FAC-01")).thenReturn(docId);

        service.contabilizarFacturaVenta(facId, "FAC-01",
                new BigDecimal("1000"), new BigDecimal("160"), new BigDecimal("1160"), new BigDecimal("600"), "127.0.0.1");

        verify(asientoService).generarAsientoAutomatico(eq(docId), contains("FAC-01"), argThat(l -> l.size() == 5), eq("127.0.0.1"));
    }

    @Test
    void contabilizarPagoClienteGeneraAsientoBancosClientes() {
        UUID pagoId = UUID.randomUUID();
        UUID docId = UUID.randomUUID();
        when(cuentaRepo.findByCodigo("1101")).thenReturn(Optional.of(cuenta("1101")));
        when(cuentaRepo.findByCodigo("1102")).thenReturn(Optional.of(cuenta("1102")));
        when(docOrigenService.registrarOEncontrar("PAGO_CLIENTE", pagoId, "PAY-01")).thenReturn(docId);

        service.contabilizarPagoCliente(pagoId, "PAY-01", new BigDecimal("1160.00"), "127.0.0.1");

        verify(asientoService).generarAsientoAutomatico(eq(docId), contains("PAY-01"), argThat(l -> l.size() == 2), eq("127.0.0.1"));
    }
}
