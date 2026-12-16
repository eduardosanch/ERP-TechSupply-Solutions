package com.techsupply.erp.ventas.service;

import com.techsupply.erp.inventario.domain.StockAlmacen;
import com.techsupply.erp.inventario.repository.StockAlmacenRepository;
import com.techsupply.erp.maestra.domain.Almacen;
import com.techsupply.erp.maestra.domain.Cliente;
import com.techsupply.erp.maestra.domain.Producto;
import com.techsupply.erp.maestra.repository.AlmacenRepository;
import com.techsupply.erp.maestra.repository.ClienteRepository;
import com.techsupply.erp.maestra.repository.ProductoRepository;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.crud.CrudSupport;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.security.AuthenticatedUser;
import com.techsupply.erp.ventas.api.dto.DetalleOrdenVentaRequest;
import com.techsupply.erp.ventas.api.dto.OrdenVentaRequest;
import com.techsupply.erp.ventas.api.dto.OrdenVentaResponse;
import com.techsupply.erp.ventas.domain.DetalleOrdenVenta;
import com.techsupply.erp.ventas.domain.OrdenVenta;
import com.techsupply.erp.ventas.domain.ReservaInventario;
import com.techsupply.erp.ventas.repository.CotizacionRepository;
import com.techsupply.erp.ventas.repository.DetalleCotizacionRepository;
import com.techsupply.erp.ventas.repository.DetalleOrdenVentaRepository;
import com.techsupply.erp.ventas.repository.OrdenVentaRepository;
import com.techsupply.erp.ventas.repository.ReservaInventarioRepository;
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
class OrdenVentaServiceTest {

    @Mock private OrdenVentaRepository ordenRepo;
    @Mock private DetalleOrdenVentaRepository detalleRepo;
    @Mock private ReservaInventarioRepository reservaRepo;
    @Mock private CotizacionRepository cotizacionRepo;
    @Mock private DetalleCotizacionRepository detCotRepo;
    @Mock private ClienteRepository clienteRepo;
    @Mock private AlmacenRepository almacenRepo;
    @Mock private ProductoRepository productoRepo;
    @Mock private StockAlmacenRepository stockRepo;
    @Mock private AuthPort authPort;
    @Mock private AuditLoggerPort auditLogger;

    private OrdenVentaService service;

    @BeforeEach
    void setUp() {
        CrudSupport crudSupport = new CrudSupport(authPort, auditLogger);
        service = new OrdenVentaService(
                ordenRepo, detalleRepo, reservaRepo, cotizacionRepo, detCotRepo,
                clienteRepo, almacenRepo, productoRepo, stockRepo,
                authPort, crudSupport, auditLogger
        );
        lenient().when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(UUID.randomUUID(), "admin", "admin@techsupply.mx", null, null, null, Set.of("ADMIN"), Set.of())
        );
    }

    @Test
    void crearOrdenReservaStockYCalculaIvaYComision() {
        UUID cliId = UUID.randomUUID();
        UUID almId = UUID.randomUUID();
        UUID prodId = UUID.randomUUID();

        Cliente cli = mock(Cliente.class);
        when(cli.getId()).thenReturn(cliId);
        when(cli.isActivo()).thenReturn(true);
        when(clienteRepo.findByIdForUpdate(cliId)).thenReturn(Optional.of(cli));

        Almacen alm = mock(Almacen.class);
        when(alm.getId()).thenReturn(almId);
        when(alm.isActivo()).thenReturn(true);
        when(alm.getSedeId()).thenReturn(UUID.randomUUID());
        when(almacenRepo.findById(almId)).thenReturn(Optional.of(alm));

        Producto prod = mock(Producto.class);
        when(prod.getId()).thenReturn(prodId);
        when(prod.isActivo()).thenReturn(true);
        when(prod.getPrecioVenta()).thenReturn(new BigDecimal("1000.00"));
        when(productoRepo.findById(prodId)).thenReturn(Optional.of(prod));

        StockAlmacen stk = new StockAlmacen();
        stk.setProductoId(prodId);
        stk.setAlmacenId(almId);
        stk.setCantidadFisica(10);
        stk.setCantidadReservada(1);
        when(stockRepo.findByProductoIdAndAlmacenIdForUpdate(prodId, almId)).thenReturn(Optional.of(stk));
        when(stockRepo.save(any(StockAlmacen.class))).thenAnswer(inv -> inv.getArgument(0));
        when(ordenRepo.save(any(OrdenVenta.class))).thenAnswer(inv -> inv.getArgument(0));
        when(detalleRepo.save(any(DetalleOrdenVenta.class))).thenAnswer(inv -> inv.getArgument(0));

        OrdenVentaResponse res = service.crear(new OrdenVentaRequest(
                null, cliId, almId, "OFICINA_COMERCIAL", "CONTADO", BigDecimal.ZERO, "ov-key-01",
                List.of(new DetalleOrdenVentaRequest(prodId, 2))
        ), "127.0.0.1");

        assertThat(res.subtotal()).isEqualByComparingTo("2000.00");
        assertThat(res.impuestosIva()).isEqualByComparingTo("320.00");
        assertThat(res.total()).isEqualByComparingTo("2320.00");
        assertThat(res.comisionVendedor()).isEqualByComparingTo("60.00");
        assertThat(stk.getCantidadReservada()).isEqualTo(3);
        verify(reservaRepo).save(any(ReservaInventario.class));
    }

    @Test
    void crearOrdenACreditoRechazaSiExcedeLimite() {
        UUID cliId = UUID.randomUUID();
        UUID almId = UUID.randomUUID();
        UUID prodId = UUID.randomUUID();

        Cliente cli = new Cliente();
        cli.setActivo(true);
        cli.setDiasCredito(30);
        cli.setLimiteCredito(new BigDecimal("1000.00"));
        cli.setSaldoActual(new BigDecimal("500.00"));
        cli.setCreditoComprometido(BigDecimal.ZERO);
        when(clienteRepo.findByIdForUpdate(cliId)).thenReturn(Optional.of(cli));

        Almacen alm = mock(Almacen.class);
        when(alm.getId()).thenReturn(almId);
        when(alm.isActivo()).thenReturn(true);
        when(alm.getSedeId()).thenReturn(UUID.randomUUID());
        when(almacenRepo.findById(almId)).thenReturn(Optional.of(alm));

        Producto prod = mock(Producto.class);
        when(prod.getId()).thenReturn(prodId);
        when(prod.isActivo()).thenReturn(true);
        when(prod.getPrecioVenta()).thenReturn(new BigDecimal("1000.00"));
        when(productoRepo.findById(prodId)).thenReturn(Optional.of(prod));

        StockAlmacen stk = new StockAlmacen();
        stk.setProductoId(prodId);
        stk.setAlmacenId(almId);
        stk.setCantidadFisica(10);
        stk.setCantidadReservada(0);
        when(stockRepo.findByProductoIdAndAlmacenIdForUpdate(prodId, almId)).thenReturn(Optional.of(stk));
        when(stockRepo.save(any(StockAlmacen.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThatThrownBy(() -> service.crear(new OrdenVentaRequest(
                null, cliId, almId, "PORTAL_WEB", "CREDITO", BigDecimal.ZERO, "ov-cred-01",
                List.of(new DetalleOrdenVentaRequest(prodId, 1))
        ), "127.0.0.1")).isInstanceOf(BusinessException.class);
        verify(ordenRepo, never()).save(any());
    }

    @Test
    void crearOrdenRechazaIdempotencyKeyConPayloadDistinto() {
        OrdenVenta existente = new OrdenVenta();
        existente.setIdempotencyKey("ov-dup-01");
        existente.setRequestHash("0000000000000000000000000000000000000000000000000000000000000000");
        when(ordenRepo.findByIdempotencyKey("ov-dup-01")).thenReturn(Optional.of(existente));

        OrdenVentaRequest req = new OrdenVentaRequest(
                null, UUID.randomUUID(), UUID.randomUUID(), "PORTAL_WEB", "CONTADO", BigDecimal.ZERO, "ov-dup-01",
                List.of(new DetalleOrdenVentaRequest(UUID.randomUUID(), 1))
        );

        assertThatThrownBy(() -> service.crear(req, "127.0.0.1"))
                .isInstanceOf(BusinessException.class);
        verify(ordenRepo, never()).save(any());
    }

    @Test
    void cancelarOrdenLiberaReservaYCreditoComprometido() {
        UUID ovId = UUID.randomUUID();
        UUID cliId = UUID.randomUUID();
        UUID almId = UUID.randomUUID();
        UUID prodId = UUID.randomUUID();
        UUID detId = UUID.randomUUID();

        OrdenVenta ov = new OrdenVenta();
        ov.setClienteId(cliId);
        ov.setAlmacenId(almId);
        ov.setEstado("CONFIRMADA");
        ov.setCondicionPago("CREDITO");
        ov.setTotal(new BigDecimal("1160.00"));
        when(ordenRepo.findByIdForUpdate(ovId)).thenReturn(Optional.of(ov));

        Almacen alm = mock(Almacen.class);
        when(alm.getSedeId()).thenReturn(UUID.randomUUID());
        when(almacenRepo.findById(almId)).thenReturn(Optional.of(alm));

        DetalleOrdenVenta det = mock(DetalleOrdenVenta.class);
        when(det.getId()).thenReturn(detId);
        when(det.getProductoId()).thenReturn(prodId);
        when(detalleRepo.findByOrdenVentaId(any())).thenReturn(List.of(det));

        ReservaInventario res = new ReservaInventario();
        res.setCantidad(2);
        res.setEstado("ACTIVA");
        when(reservaRepo.findByDetalleOrdenVentaId(detId)).thenReturn(Optional.of(res));

        StockAlmacen stk = new StockAlmacen();
        stk.setCantidadFisica(10);
        stk.setCantidadReservada(2);
        when(stockRepo.findByProductoIdAndAlmacenIdForUpdate(prodId, almId)).thenReturn(Optional.of(stk));

        Cliente cli = new Cliente();
        cli.setCreditoComprometido(new BigDecimal("1160.00"));
        when(clienteRepo.findByIdForUpdate(cliId)).thenReturn(Optional.of(cli));
        when(ordenRepo.save(any(OrdenVenta.class))).thenAnswer(inv -> inv.getArgument(0));

        OrdenVentaResponse resp = service.cancelar(ovId, "127.0.0.1");
        assertThat(resp.estado()).isEqualTo("CANCELADA");
        assertThat(stk.getCantidadReservada()).isEqualTo(0);
        assertThat(res.getEstado()).isEqualTo("LIBERADA");
        assertThat(cli.getCreditoComprometido()).isEqualByComparingTo("0.00");
    }
}
