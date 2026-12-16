package com.techsupply.erp.inventario.service;

import com.techsupply.erp.inventario.api.dto.*;
import com.techsupply.erp.inventario.domain.ClasificacionAbc;
import com.techsupply.erp.inventario.domain.ConteoCiclico;
import com.techsupply.erp.inventario.domain.DetalleConteo;
import com.techsupply.erp.inventario.domain.MovimientoInventario;
import com.techsupply.erp.inventario.domain.StockAlmacen;
import com.techsupply.erp.inventario.repository.ClasificacionAbcRepository;
import com.techsupply.erp.inventario.repository.ConteoCiclicoRepository;
import com.techsupply.erp.inventario.repository.DetalleConteoRepository;
import com.techsupply.erp.inventario.repository.MovimientoInventarioRepository;
import com.techsupply.erp.inventario.repository.StockAlmacenRepository;
import com.techsupply.erp.maestra.domain.Almacen;
import com.techsupply.erp.maestra.domain.Producto;
import com.techsupply.erp.maestra.repository.AlmacenRepository;
import com.techsupply.erp.maestra.repository.ProductoRepository;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.crud.CrudSupport;
import com.techsupply.erp.shared.document.DocumentoOrigenService;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.security.AuthenticatedUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConteoAbcServiceTest {

    @Mock private ConteoCiclicoRepository conteoRepo;
    @Mock private DetalleConteoRepository detalleConteoRepo;
    @Mock private ClasificacionAbcRepository abcRepo;
    @Mock private StockAlmacenRepository stockRepo;
    @Mock private MovimientoInventarioRepository movRepo;
    @Mock private AlmacenRepository almacenRepo;
    @Mock private ProductoRepository productoRepo;
    @Mock private StockService stockService;
    @Mock private DocumentoOrigenService docOrigenService;
    @Mock private AuthPort authPort;
    @Mock private AuditLoggerPort auditLogger;

    private ConteoAbcService service;

    @BeforeEach
    void setUp() {
        CrudSupport crudSupport = new CrudSupport(authPort, auditLogger);
        service = new ConteoAbcService(
                conteoRepo, detalleConteoRepo, abcRepo, stockRepo, movRepo,
                almacenRepo, productoRepo, stockService, docOrigenService,
                authPort, crudSupport, auditLogger
        );
        lenient().when(authPort.hasGlobalSedeAccess()).thenReturn(true);
        lenient().when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(UUID.randomUUID(), "admin", "admin@techsupply.mx", null, null, null, Set.of("ADMIN"), Set.of())
        );
    }

    @Test
    void conteoConDiferenciaQuedaEnProcesoYAjustaStock() {
        UUID almId = UUID.randomUUID();
        UUID prodId = UUID.randomUUID();
        UUID conteoId = UUID.randomUUID();

        Almacen alm = mock(Almacen.class);
        when(alm.getId()).thenReturn(almId);
        when(alm.isActivo()).thenReturn(true);
        when(alm.getSedeId()).thenReturn(UUID.randomUUID());
        when(almacenRepo.findById(almId)).thenReturn(Optional.of(alm));

        Producto prod = mock(Producto.class);
        when(prod.getId()).thenReturn(prodId);
        when(prod.isActivo()).thenReturn(true);
        when(productoRepo.findById(prodId)).thenReturn(Optional.of(prod));

        StockAlmacen stk = new StockAlmacen();
        stk.setCantidadFisica(10);
        lenient().when(stockRepo.findByProductoIdAndAlmacenId(prodId, almId)).thenReturn(Optional.of(stk));
        lenient().when(stockRepo.findByProductoIdAndAlmacenIdForUpdate(prodId, almId)).thenReturn(Optional.of(stk));
        when(conteoRepo.save(any(ConteoCiclico.class))).thenAnswer(inv -> inv.getArgument(0));

        ConteoResponse creado = service.crearConteo(
                new ConteoRequest(almId, LocalDate.now(), List.of(new DetalleConteoRequest(prodId, 8))),
                "127.0.0.1"
        );
        assertThat(creado.estado()).isEqualTo("EN_PROCESO");

        ConteoCiclico conteo = mock(ConteoCiclico.class);
        when(conteo.getId()).thenReturn(conteoId);
        when(conteo.getAlmacenId()).thenReturn(almId);
        when(conteo.getEstado()).thenReturn("EN_PROCESO");
        when(conteoRepo.findByIdForUpdate(conteoId)).thenReturn(Optional.of(conteo));

        DetalleConteo det = new DetalleConteo();
        det.setProductoId(prodId);
        det.setStockTeorico(10);
        det.setStockFisico(8);
        det.setDiferencia(-2);
        when(detalleConteoRepo.findByConteoId(conteoId)).thenReturn(List.of(det));

        service.aplicarAjusteConteo(conteoId, "127.0.0.1");
        verify(stockService).registrarMovimiento(
                argThat(m -> "AJUSTE".equals(m.tipo()) && m.cantidad() == -2),
                eq("127.0.0.1")
        );
        verify(conteo).setEstado("AJUSTADO");
    }

    @Test
    void recalcularAbcAsignaCategoriasPareto() {
        UUID p1Id = UUID.randomUUID();
        UUID p2Id = UUID.randomUUID();
        UUID s1Id = UUID.randomUUID();
        UUID s2Id = UUID.randomUUID();

        Producto p1 = mock(Producto.class);
        when(p1.getId()).thenReturn(p1Id);
        when(p1.isActivo()).thenReturn(true);
        when(p1.getPrecioCompraBase()).thenReturn(new BigDecimal("1000.00"));

        Producto p2 = mock(Producto.class);
        when(p2.getId()).thenReturn(p2Id);
        when(p2.isActivo()).thenReturn(true);
        when(p2.getPrecioCompraBase()).thenReturn(new BigDecimal("10.00"));

        when(productoRepo.findAll()).thenReturn(List.of(p1, p2));

        StockAlmacen s1 = mock(StockAlmacen.class);
        when(s1.getId()).thenReturn(s1Id);
        when(s1.getProductoId()).thenReturn(p1Id);
        when(s1.getCantidadFisica()).thenReturn(10);
        StockAlmacen s2 = mock(StockAlmacen.class);
        when(s2.getId()).thenReturn(s2Id);
        when(s2.getProductoId()).thenReturn(p2Id);
        when(s2.getCantidadFisica()).thenReturn(5);
        when(stockRepo.findAll()).thenReturn(List.of(s1, s2));

        MovimientoInventario m1 = new MovimientoInventario();
        m1.setStockAlmacenId(s1Id);
        m1.setTipo("SALIDA");
        m1.setCantidad(-10);

        MovimientoInventario m2 = new MovimientoInventario();
        m2.setStockAlmacenId(s2Id);
        m2.setTipo("SALIDA");
        m2.setCantidad(-5);

        when(movRepo.findByTipoInAndFechaMovimientoAfter(any(), any())).thenReturn(List.of(m1, m2));
        when(abcRepo.findByProductoId(any())).thenReturn(Optional.empty());
        when(abcRepo.save(any(ClasificacionAbc.class))).thenAnswer(inv -> inv.getArgument(0));

        List<ClasificacionAbcResponse> res = service.recalcularClasificacionAbc("127.0.0.1");
        assertThat(res).hasSize(2);
        assertThat(res.get(0).productoId()).isEqualTo(p1Id);
        assertThat(res.get(0).categoriaAbc()).isEqualTo("A");
    }
}
