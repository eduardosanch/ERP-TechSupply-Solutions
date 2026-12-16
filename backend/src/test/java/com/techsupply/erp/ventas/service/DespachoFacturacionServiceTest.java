package com.techsupply.erp.ventas.service;

import com.techsupply.erp.inventario.service.StockService;
import com.techsupply.erp.maestra.domain.Almacen;
import com.techsupply.erp.maestra.domain.Cliente;
import com.techsupply.erp.maestra.repository.AlmacenRepository;
import com.techsupply.erp.maestra.repository.ClienteRepository;
import com.techsupply.erp.maestra.repository.RutaEntregaRepository;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.crud.CrudSupport;
import com.techsupply.erp.shared.document.DocumentoOrigenService;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.security.AuthenticatedUser;
import com.techsupply.erp.ventas.api.dto.*;
import com.techsupply.erp.ventas.domain.*;
import com.techsupply.erp.ventas.repository.*;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DespachoFacturacionServiceTest {

    @Mock private OrdenVentaRepository ordenRepo;
    @Mock private DetalleOrdenVentaRepository detalleOrdenRepo;
    @Mock private ReservaInventarioRepository reservaRepo;
    @Mock private RemisionRepository remisionRepo;
    @Mock private EnvioTransportistaRepository envioRepo;
    @Mock private FacturaRepository facturaRepo;
    @Mock private PagoClienteRepository pagoRepo;
    @Mock private StockService stockService;
    @Mock private AlmacenRepository almacenRepo;
    @Mock private ClienteRepository clienteRepo;
    @Mock private RutaEntregaRepository rutaRepo;
    @Mock private DocumentoOrigenService docOrigenService;
    @Mock private AuthPort authPort;
    @Mock private AuditLoggerPort auditLogger;

    private DespachoFacturacionService service;

    @BeforeEach
    void setUp() {
        CrudSupport crudSupport = new CrudSupport(authPort, auditLogger);
        service = new DespachoFacturacionService(
                ordenRepo, detalleOrdenRepo, reservaRepo, remisionRepo,
                envioRepo, facturaRepo, pagoRepo, stockService,
                almacenRepo, clienteRepo, org.mockito.Mockito.mock(com.techsupply.erp.maestra.repository.ProductoRepository.class), rutaRepo, docOrigenService, org.mockito.Mockito.mock(com.techsupply.erp.contabilidad.service.ContabilidadIntegracionService.class),
                authPort, crudSupport, auditLogger
        );
        lenient().when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(UUID.randomUUID(), "admin", "admin@techsupply.mx", null, null, null, Set.of("ADMIN"), Set.of())
        );
    }

    @Test
    void crearRemisionDescuentaStockYLiberaReserva() {
        UUID ovId = UUID.randomUUID();
        UUID almId = UUID.randomUUID();
        UUID prodId = UUID.randomUUID();
        UUID detId = UUID.randomUUID();

        OrdenVenta ov = mock(OrdenVenta.class);
        when(ov.getId()).thenReturn(ovId);
        when(ov.getAlmacenId()).thenReturn(almId);
        when(ov.getEstado()).thenReturn("CONFIRMADA");
        when(ordenRepo.findByIdForUpdate(ovId)).thenReturn(Optional.of(ov));

        Almacen alm = mock(Almacen.class);
        when(alm.getSedeId()).thenReturn(UUID.randomUUID());
        when(almacenRepo.findById(almId)).thenReturn(Optional.of(alm));

        DetalleOrdenVenta det = mock(DetalleOrdenVenta.class);
        when(det.getId()).thenReturn(detId);
        when(det.getProductoId()).thenReturn(prodId);
        when(det.getCantidad()).thenReturn(3);
        when(detalleOrdenRepo.findByOrdenVentaId(ovId)).thenReturn(List.of(det));

        ReservaInventario res = new ReservaInventario();
        res.setCantidad(3);
        res.setEstado("ACTIVA");
        when(reservaRepo.findByDetalleOrdenVentaId(detId)).thenReturn(Optional.of(res));
        when(remisionRepo.save(any(Remision.class))).thenAnswer(inv -> inv.getArgument(0));

        RemisionResponse resp = service.crearRemision(
                new RemisionRequest(ovId, null, "DHL", "GUIA-123"),
                "127.0.0.1"
        );

        assertThat(resp.ordenVentaId()).isEqualTo(ovId);
        assertThat(res.getEstado()).isEqualTo("DESPACHADA");
        verify(stockService).despacharReserva(eq(prodId), eq(almId), eq(3), isNull(), contains("REM-"), eq("127.0.0.1"));
        verify(envioRepo).save(any(EnvioTransportista.class));
        verify(ov).setEstado("DESPACHADA");
    }

    @Test
    void emitirFacturaYRegistrarPagoActualizaSaldoYEstado() {
        UUID ovId = UUID.randomUUID();
        UUID cliId = UUID.randomUUID();
        UUID almId = UUID.randomUUID();
        UUID facId = UUID.randomUUID();

        OrdenVenta ov = new OrdenVenta();
        ov.setClienteId(cliId);
        ov.setAlmacenId(almId);
        ov.setEstado("DESPACHADA");
        ov.setCondicionPago("CREDITO");
        ov.setSubtotal(new BigDecimal("1000.00"));
        ov.setDescuentoTotal(BigDecimal.ZERO);
        ov.setImpuestosIva(new BigDecimal("160.00"));
        ov.setTotal(new BigDecimal("1160.00"));
        when(ordenRepo.findByIdForUpdate(ovId)).thenReturn(Optional.of(ov));

        Almacen alm = mock(Almacen.class);
        when(alm.getSedeId()).thenReturn(UUID.randomUUID());
        when(almacenRepo.findById(almId)).thenReturn(Optional.of(alm));

        Cliente cli = new Cliente();
        cli.setCreditoComprometido(new BigDecimal("1160.00"));
        cli.setSaldoActual(BigDecimal.ZERO);
        when(clienteRepo.findByIdForUpdate(cliId)).thenReturn(Optional.of(cli));

        when(facturaRepo.save(any(Factura.class))).thenAnswer(inv -> inv.getArgument(0));

        FacturaResponse facResp = service.emitirFactura(new FacturaRequest(ovId), "127.0.0.1");
        assertThat(facResp.estadoPago()).isEqualTo("PENDIENTE");
        assertThat(cli.getCreditoComprometido()).isEqualByComparingTo("0.00");
        assertThat(cli.getSaldoActual()).isEqualByComparingTo("1160.00");
        verify(docOrigenService).registrarOEncontrar(eq("FACTURA_VENTA"), any(), any());

        Factura fac = spy(new Factura());
        doReturn(facId).when(fac).getId();
        fac.setOrdenVentaId(ovId);
        fac.setClienteId(cliId);
        fac.setTotal(new BigDecimal("1160.00"));
        fac.setEstadoPago("PENDIENTE");
        when(facturaRepo.findByIdForUpdate(facId)).thenReturn(Optional.of(fac));
        when(ordenRepo.findById(ovId)).thenReturn(Optional.of(ov));
        when(pagoRepo.findByFacturaId(any())).thenReturn(List.of());
        when(pagoRepo.save(any(PagoCliente.class))).thenAnswer(inv -> inv.getArgument(0));

        service.registrarPago(new PagoClienteRequest(
                facId, new BigDecimal("1160.00"), "TRANSFERENCIA", "SPEI-99", "pago-key-01"
        ), "127.0.0.1");

        assertThat(fac.getEstadoPago()).isEqualTo("PAGADA");
        assertThat(cli.getSaldoActual()).isEqualByComparingTo("0.00");
        verify(docOrigenService).registrarOEncontrar(eq("PAGO_CLIENTE"), any(), any());
    }
}
