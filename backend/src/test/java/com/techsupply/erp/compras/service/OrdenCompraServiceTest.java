package com.techsupply.erp.compras.service;

import com.techsupply.erp.compras.repository.RequisicionAutomaticaActivaRepository;

import com.techsupply.erp.compras.api.dto.DetalleOrdenCompraRequest;
import com.techsupply.erp.compras.api.dto.OrdenCompraRequest;
import com.techsupply.erp.compras.api.dto.OrdenCompraResponse;
import com.techsupply.erp.compras.domain.DetalleRequisicion;
import com.techsupply.erp.compras.domain.OrdenCompra;
import com.techsupply.erp.compras.domain.RequisicionCompra;
import com.techsupply.erp.compras.repository.DetalleOrdenCompraRepository;
import com.techsupply.erp.compras.repository.DetalleRequisicionRepository;
import com.techsupply.erp.compras.repository.HistorialPrecioProveedorRepository;
import com.techsupply.erp.compras.repository.OrdenCompraRepository;
import com.techsupply.erp.compras.repository.RequisicionCompraRepository;
import com.techsupply.erp.maestra.domain.Departamento;
import com.techsupply.erp.maestra.domain.Producto;
import com.techsupply.erp.maestra.domain.Proveedor;
import com.techsupply.erp.maestra.repository.DepartamentoRepository;
import com.techsupply.erp.maestra.repository.ProductoRepository;
import com.techsupply.erp.maestra.repository.ProveedorRepository;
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
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrdenCompraServiceTest {

    @Mock private OrdenCompraRepository ocRepo;
    @Mock private DetalleOrdenCompraRepository detalleRepo;
    @Mock private RequisicionCompraRepository reqRepo;
    @Mock private DetalleRequisicionRepository detReqRepo;
    @Mock private DepartamentoRepository deptoRepo;
    @Mock private ProveedorRepository proveedorRepo;
    @Mock private ProductoRepository productoRepo;
    @Mock private HistorialPrecioProveedorRepository historialRepo;
    @Mock private RequisicionAutomaticaActivaRepository autoReqRepo;
    @Mock private AuthPort authPort;
    @Mock private AuditLoggerPort auditLogger;

    private OrdenCompraService service;

    @BeforeEach
    void setUp() {
        CrudSupport crudSupport = new CrudSupport(authPort, auditLogger);
        service = new OrdenCompraService(
                ocRepo, detalleRepo, reqRepo, detReqRepo, deptoRepo,
                proveedorRepo, productoRepo, historialRepo, autoReqRepo, org.mockito.Mockito.mock(com.techsupply.erp.contabilidad.service.ContabilidadIntegracionService.class), authPort, crudSupport, auditLogger
        );
        lenient().when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(UUID.randomUUID(), "admin", "admin@techsupply.mx", null, null, null, Set.of("ADMIN"), Set.of())
        );
    }

    @Test
    void crearOrdenConvierteRequisicionAprobadaYCalculaTotal() {
        UUID provId = UUID.randomUUID();
        UUID reqId = UUID.randomUUID();
        UUID deptoId = UUID.randomUUID();
        UUID prodId = UUID.randomUUID();

        Proveedor prov = mock(Proveedor.class);
        when(prov.isActivo()).thenReturn(true);
        when(proveedorRepo.findById(provId)).thenReturn(Optional.of(prov));

        RequisicionCompra rq = new RequisicionCompra();
        rq.setEstado("APROBADA");
        rq.setDepartamentoId(deptoId);
        when(reqRepo.findById(reqId)).thenReturn(Optional.of(rq));

        Departamento depto = mock(Departamento.class);
        when(depto.getSedeId()).thenReturn(UUID.randomUUID());
        when(deptoRepo.findById(deptoId)).thenReturn(Optional.of(depto));

        DetalleRequisicion detReq = new DetalleRequisicion();
        detReq.setProductoId(prodId);
        detReq.setCantidadSolicitada(3);
        when(detReqRepo.findByRequisicionId(any())).thenReturn(List.of(detReq));

        Producto prod = mock(Producto.class);
        when(prod.isActivo()).thenReturn(true);
        when(productoRepo.findById(prodId)).thenReturn(Optional.of(prod));

        when(ocRepo.save(any(OrdenCompra.class))).thenAnswer(inv -> inv.getArgument(0));

        OrdenCompraRequest req = new OrdenCompraRequest(
                reqId,
                provId,
                LocalDate.now().plusDays(5),
                List.of(new DetalleOrdenCompraRequest(prodId, 3, new BigDecimal("1500.00")))
        );

        OrdenCompraResponse res = service.crear(req, "127.0.0.1");
        assertThat(res.total()).isEqualByComparingTo("4500.00");
        assertThat(rq.getEstado()).isEqualTo("CONVERTIDA");
        verify(historialRepo).save(any());
    }

    @Test
    void crearOrdenRechazaSiNoTieneRequisicion() {
        OrdenCompraRequest req = new OrdenCompraRequest(
                null,
                UUID.randomUUID(),
                LocalDate.now().plusDays(3),
                List.of(new DetalleOrdenCompraRequest(UUID.randomUUID(), 1, new BigDecimal("100.00")))
        );

        assertThatThrownBy(() -> service.crear(req, "127.0.0.1"))
                .isInstanceOf(BusinessException.class);
        verify(ocRepo, never()).save(any());
    }

    @Test
    void crearOrdenRechazaSiCantidadExcedeRequisicion() {
        UUID provId = UUID.randomUUID();
        UUID reqId = UUID.randomUUID();
        UUID deptoId = UUID.randomUUID();
        UUID prodId = UUID.randomUUID();

        Proveedor prov = mock(Proveedor.class);
        when(prov.isActivo()).thenReturn(true);
        when(proveedorRepo.findById(provId)).thenReturn(Optional.of(prov));

        RequisicionCompra rq = new RequisicionCompra();
        rq.setEstado("APROBADA");
        rq.setDepartamentoId(deptoId);
        when(reqRepo.findById(reqId)).thenReturn(Optional.of(rq));

        Departamento depto = mock(Departamento.class);
        when(depto.getSedeId()).thenReturn(UUID.randomUUID());
        when(deptoRepo.findById(deptoId)).thenReturn(Optional.of(depto));

        DetalleRequisicion detReq = new DetalleRequisicion();
        detReq.setProductoId(prodId);
        detReq.setCantidadSolicitada(2);
        when(detReqRepo.findByRequisicionId(any())).thenReturn(List.of(detReq));

        OrdenCompraRequest req = new OrdenCompraRequest(
                reqId,
                provId,
                LocalDate.now().plusDays(5),
                List.of(new DetalleOrdenCompraRequest(prodId, 5, new BigDecimal("1500.00")))
        );

        assertThatThrownBy(() -> service.crear(req, "127.0.0.1"))
                .isInstanceOf(BusinessException.class);
        verify(ocRepo, never()).save(any());
    }

    @Test
    void crearOrdenRechazaProveedorInactivo() {
        UUID provId = UUID.randomUUID();
        Proveedor prov = mock(Proveedor.class);
        when(prov.isActivo()).thenReturn(false);
        when(proveedorRepo.findById(provId)).thenReturn(Optional.of(prov));

        OrdenCompraRequest req = new OrdenCompraRequest(
                UUID.randomUUID(),
                provId,
                LocalDate.now().plusDays(3),
                List.of(new DetalleOrdenCompraRequest(UUID.randomUUID(), 1, new BigDecimal("100.00")))
        );

        assertThatThrownBy(() -> service.crear(req, "127.0.0.1"))
                .isInstanceOf(BusinessException.class);
        verify(ocRepo, never()).save(any());
    }

    @Test
    void cancelarOrdenRechazaSiYaFueRecibida() {
        UUID ocId = UUID.randomUUID();
        OrdenCompra oc = new OrdenCompra();
        oc.setEstado("RECIBIDA");
        when(ocRepo.findById(ocId)).thenReturn(Optional.of(oc));

        assertThatThrownBy(() -> service.cancelar(ocId, "127.0.0.1"))
                .isInstanceOf(BusinessException.class);
    }
}
