package com.techsupply.erp.compras.service;

import com.techsupply.erp.compras.api.dto.DetalleRecepcionRequest;
import com.techsupply.erp.compras.api.dto.RecepcionRequest;
import com.techsupply.erp.compras.api.dto.RecepcionResponse;
import com.techsupply.erp.compras.domain.*;
import com.techsupply.erp.compras.repository.*;
import com.techsupply.erp.inventario.service.StockService;
import com.techsupply.erp.maestra.domain.Almacen;
import com.techsupply.erp.maestra.repository.AlmacenRepository;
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
class RecepcionServiceTest {

    @Mock private RecepcionBienesRepository recepcionRepo;
    @Mock private DetalleRecepcionRepository detalleRecepcionRepo;
    @Mock private OrdenCompraRepository ocRepo;
    @Mock private DetalleOrdenCompraRepository detalleOcRepo;
    @Mock private CuentaPorPagarRepository cxpRepo;
    @Mock private AlmacenRepository almacenRepo;
    @Mock private StockService stockService;
    @Mock private AuthPort authPort;
    @Mock private AuditLoggerPort auditLogger;

    private RecepcionService service;

    @BeforeEach
    void setUp() {
        CrudSupport crudSupport = new CrudSupport(authPort, auditLogger);
        service = new RecepcionService(
                recepcionRepo, detalleRecepcionRepo, ocRepo, detalleOcRepo, org.mockito.Mockito.mock(com.techsupply.erp.compras.repository.RequisicionCompraRepository.class),
                cxpRepo, almacenRepo, stockService, org.mockito.Mockito.mock(com.techsupply.erp.contabilidad.service.ContabilidadIntegracionService.class), authPort, crudSupport, auditLogger
        );
        lenient().when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(UUID.randomUUID(), "admin", "admin@techsupply.mx", null, null, null, Set.of("ADMIN"), Set.of())
        );
    }

    @Test
    void registrarRecepcionRechazaIdempotencyKeyConPayloadDistinto() {
        UUID almId = UUID.randomUUID();
        Almacen alm = mock(Almacen.class);
        when(alm.isActivo()).thenReturn(true);
        when(alm.getSedeId()).thenReturn(UUID.randomUUID());
        when(almacenRepo.findById(almId)).thenReturn(Optional.of(alm));

        RecepcionBienes existente = new RecepcionBienes();
        existente.setIdempotencyKey("key-001");
        existente.setRequestHash("0000000000000000000000000000000000000000000000000000000000000000");
        when(recepcionRepo.findByIdempotencyKey("key-001")).thenReturn(Optional.of(existente));

        RecepcionRequest req = new RecepcionRequest(
                UUID.randomUUID(), almId, "key-001", null,
                List.of(new DetalleRecepcionRequest(UUID.randomUUID(), 2, 0, new BigDecimal("100.00")))
        );

        assertThatThrownBy(() -> service.registrarRecepcion(req, "127.0.0.1"))
                .isInstanceOf(BusinessException.class);
        verify(recepcionRepo, never()).save(any());
    }

    @Test
    void registrarRecepcionRechazaDiscrepanciaDePrecio() {
        UUID ocId = UUID.randomUUID();
        UUID almId = UUID.randomUUID();
        UUID detOcId = UUID.randomUUID();

        Almacen alm = mock(Almacen.class);
        when(alm.isActivo()).thenReturn(true);
        when(alm.getSedeId()).thenReturn(UUID.randomUUID());
        when(almacenRepo.findById(almId)).thenReturn(Optional.of(alm));

        OrdenCompra oc = mock(OrdenCompra.class);
        when(oc.getId()).thenReturn(ocId);
        when(oc.getEstado()).thenReturn("EMITIDA");
        when(ocRepo.findByIdForUpdate(ocId)).thenReturn(Optional.of(oc));

        DetalleOrdenCompra detOc = mock(DetalleOrdenCompra.class);
        when(detOc.getId()).thenReturn(detOcId);
        when(detOc.getPrecioUnitario()).thenReturn(new BigDecimal("1000.00"));
        when(detalleOcRepo.findByOrdenCompraId(ocId)).thenReturn(List.of(detOc));

        RecepcionRequest req = new RecepcionRequest(
                ocId, almId, "key-precio-001", "Precio alterado",
                List.of(new DetalleRecepcionRequest(detOcId, 2, 0, new BigDecimal("1200.00")))
        );

        assertThatThrownBy(() -> service.registrarRecepcion(req, "127.0.0.1"))
                .isInstanceOf(BusinessException.class);
        verify(recepcionRepo, never()).save(any());
    }

    @Test
    void registrarRecepcionAceptadaGeneraCxpYMarcaOrdenRecibida() {
        UUID ocId = UUID.randomUUID();
        UUID almId = UUID.randomUUID();
        UUID detOcId = UUID.randomUUID();
        UUID prodId = UUID.randomUUID();

        OrdenCompra oc = mock(OrdenCompra.class);
        when(oc.getId()).thenReturn(ocId);
        when(oc.getEstado()).thenReturn("EMITIDA");
        when(oc.getFolio()).thenReturn("OC-2026-0001");
        when(oc.getProveedorId()).thenReturn(UUID.randomUUID());
        when(ocRepo.findByIdForUpdate(ocId)).thenReturn(Optional.of(oc));

        Almacen alm = mock(Almacen.class);
        when(alm.getId()).thenReturn(almId);
        when(alm.isActivo()).thenReturn(true);
        when(alm.getSedeId()).thenReturn(UUID.randomUUID());
        when(almacenRepo.findById(almId)).thenReturn(Optional.of(alm));

        DetalleOrdenCompra detOc = mock(DetalleOrdenCompra.class);
        when(detOc.getId()).thenReturn(detOcId);
        when(detOc.getProductoId()).thenReturn(prodId);
        when(detOc.getCantidad()).thenReturn(5);
        when(detOc.getPrecioUnitario()).thenReturn(new BigDecimal("1000.00"));
        when(detalleOcRepo.findByOrdenCompraId(ocId)).thenReturn(List.of(detOc));

        DetalleRecepcion detGuardado = new DetalleRecepcion();
        detGuardado.setCantidadAceptada(5);
        when(detalleRecepcionRepo.findByDetalleOrdenCompraId(detOcId))
                .thenReturn(List.of())
                .thenReturn(List.of(detGuardado));

        when(recepcionRepo.save(any(RecepcionBienes.class))).thenAnswer(inv -> inv.getArgument(0));

        RecepcionRequest req = new RecepcionRequest(
                ocId, almId, "key-ok-001", "Entrega completa",
                List.of(new DetalleRecepcionRequest(detOcId, 5, 0, new BigDecimal("1000.00")))
        );

        RecepcionResponse res = service.registrarRecepcion(req, "127.0.0.1");
        assertThat(res.estadoCalidad()).isEqualTo("ACEPTADA");
        verify(cxpRepo).save(any(CuentaPorPagar.class));
        verify(stockService).ingresarStockPorRecepcion(eq(prodId), eq(almId), eq(5), any(), any(), eq("127.0.0.1"));
        verify(oc).setEstado("RECIBIDA");
        verify(ocRepo).save(oc);
    }
}
