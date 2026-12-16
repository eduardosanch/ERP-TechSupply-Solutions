package com.techsupply.erp.inventario.service;

import com.techsupply.erp.compras.repository.DetalleRequisicionRepository;
import com.techsupply.erp.compras.repository.RequisicionAutomaticaActivaRepository;
import com.techsupply.erp.compras.repository.RequisicionCompraRepository;
import com.techsupply.erp.inventario.api.dto.AlertaStockResponse;
import com.techsupply.erp.inventario.api.dto.MovimientoRequest;
import com.techsupply.erp.inventario.api.dto.MovimientoResponse;
import com.techsupply.erp.inventario.domain.AlertaStock;
import com.techsupply.erp.inventario.domain.MovimientoInventario;
import com.techsupply.erp.inventario.domain.StockAlmacen;
import com.techsupply.erp.inventario.repository.AlertaStockRepository;
import com.techsupply.erp.inventario.repository.MovimientoInventarioRepository;
import com.techsupply.erp.inventario.repository.StockAlmacenRepository;
import com.techsupply.erp.maestra.domain.Almacen;
import com.techsupply.erp.maestra.domain.Producto;
import com.techsupply.erp.maestra.repository.AlmacenRepository;
import com.techsupply.erp.maestra.repository.DepartamentoRepository;
import com.techsupply.erp.maestra.repository.ProductoRepository;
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

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    @Mock private StockAlmacenRepository stockRepo;
    @Mock private MovimientoInventarioRepository movRepo;
    @Mock private AlertaStockRepository alertaRepo;
    @Mock private AlmacenRepository almacenRepo;
    @Mock private ProductoRepository productoRepo;
    @Mock private DepartamentoRepository deptoRepo;
    @Mock private RequisicionCompraRepository reqRepo;
    @Mock private DetalleRequisicionRepository detReqRepo;
    @Mock private RequisicionAutomaticaActivaRepository autoReqRepo;
    @Mock private DocumentoOrigenService docOrigenService;
    @Mock private AuthPort authPort;
    @Mock private AuditLoggerPort auditLogger;

    private StockService service;

    @BeforeEach
    void setUp() {
        CrudSupport crudSupport = new CrudSupport(authPort, auditLogger);
        service = new StockService(
                stockRepo, movRepo, alertaRepo, almacenRepo, productoRepo,
                deptoRepo, reqRepo, detReqRepo, autoReqRepo, docOrigenService,
                authPort, crudSupport, auditLogger
        );
        lenient().when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(UUID.randomUUID(), "admin", "admin@techsupply.mx", null, null, null, Set.of("ADMIN"), Set.of())
        );
    }

    @Test
    void salidaQueBajaDeMinimoGeneraAlertaStockBajo() {
        UUID prodId = UUID.randomUUID();
        UUID almId = UUID.randomUUID();
        UUID sedeId = UUID.randomUUID();

        Almacen alm = mock(Almacen.class);
        when(alm.getId()).thenReturn(almId);
        when(alm.isActivo()).thenReturn(true);
        when(alm.getSedeId()).thenReturn(sedeId);
        when(almacenRepo.findById(almId)).thenReturn(Optional.of(alm));

        Producto prod = mock(Producto.class);
        when(prod.getId()).thenReturn(prodId);
        when(prod.isActivo()).thenReturn(true);
        when(prod.getStockMinimo()).thenReturn(5);
        when(productoRepo.findById(prodId)).thenReturn(Optional.of(prod));

        StockAlmacen stock = new StockAlmacen();
        stock.setProductoId(prodId);
        stock.setAlmacenId(almId);
        stock.setCantidadFisica(10);
        stock.setCantidadReservada(0);
        when(stockRepo.findByProductoIdAndAlmacenIdForUpdate(prodId, almId)).thenReturn(Optional.of(stock));
        when(stockRepo.save(any(StockAlmacen.class))).thenAnswer(inv -> inv.getArgument(0));
        when(movRepo.save(any(MovimientoInventario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(alertaRepo.existsByProductoIdAndAlmacenIdAndTipoAlertaAndAtendidaFalse(prodId, almId, "STOCK_BAJO"))
                .thenReturn(false);

        MovimientoResponse res = service.registrarMovimiento(
                new MovimientoRequest(prodId, almId, "SALIDA", 6, "Despacho a cliente", null),
                "127.0.0.1"
        );

        assertThat(res.cantidad()).isEqualTo(-6);
        assertThat(stock.getCantidadFisica()).isEqualTo(4);
        verify(alertaRepo).save(any(AlertaStock.class));
    }

    @Test
    void salidaQueExcedeReservadoEsRechazada() {
        UUID prodId = UUID.randomUUID();
        UUID almId = UUID.randomUUID();

        Almacen alm = mock(Almacen.class);
        when(alm.getId()).thenReturn(almId);
        when(alm.isActivo()).thenReturn(true);
        when(almacenRepo.findById(almId)).thenReturn(Optional.of(alm));

        Producto prod = mock(Producto.class);
        when(prod.getId()).thenReturn(prodId);
        when(prod.isActivo()).thenReturn(true);
        when(productoRepo.findById(prodId)).thenReturn(Optional.of(prod));

        StockAlmacen stock = new StockAlmacen();
        stock.setCantidadFisica(10);
        stock.setCantidadReservada(6);
        when(stockRepo.findByProductoIdAndAlmacenIdForUpdate(prodId, almId)).thenReturn(Optional.of(stock));

        assertThatThrownBy(() -> service.registrarMovimiento(
                new MovimientoRequest(prodId, almId, "SALIDA", 5, "Salida excesiva", null),
                "127.0.0.1"
        )).isInstanceOf(BusinessException.class);
        verify(movRepo, never()).save(any());
    }

    @Test
    void atenderAlertaLaMarcaComoAtendida() {
        UUID alertaId = UUID.randomUUID();
        UUID almId = UUID.randomUUID();
        UUID sedeId = UUID.randomUUID();

        AlertaStock alerta = new AlertaStock();
        alerta.setAlmacenId(almId);
        alerta.setTipoAlerta("STOCK_BAJO");
        alerta.setAtendida(false);
        when(alertaRepo.findById(alertaId)).thenReturn(Optional.of(alerta));

        Almacen alm = mock(Almacen.class);
        when(alm.getSedeId()).thenReturn(sedeId);
        when(almacenRepo.findById(almId)).thenReturn(Optional.of(alm));
        when(alertaRepo.save(any(AlertaStock.class))).thenAnswer(inv -> inv.getArgument(0));

        AlertaStockResponse res = service.atenderAlerta(alertaId, "127.0.0.1");
        assertThat(res.atendida()).isTrue();
        verify(authPort).requireSedeAccess(sedeId);
    }
}
