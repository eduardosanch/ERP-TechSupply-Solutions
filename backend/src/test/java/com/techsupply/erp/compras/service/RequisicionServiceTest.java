package com.techsupply.erp.compras.service;

import com.techsupply.erp.compras.repository.RequisicionAutomaticaActivaRepository;

import com.techsupply.erp.compras.api.dto.DetalleRequisicionRequest;
import com.techsupply.erp.compras.api.dto.RechazarRequisicionRequest;
import com.techsupply.erp.compras.api.dto.RequisicionRequest;
import com.techsupply.erp.compras.api.dto.RequisicionResponse;
import com.techsupply.erp.compras.domain.RequisicionCompra;
import com.techsupply.erp.compras.repository.DetalleRequisicionRepository;
import com.techsupply.erp.compras.repository.RequisicionCompraRepository;
import com.techsupply.erp.maestra.domain.Departamento;
import com.techsupply.erp.maestra.domain.Producto;
import com.techsupply.erp.maestra.repository.AlmacenRepository;
import com.techsupply.erp.maestra.repository.DepartamentoRepository;
import com.techsupply.erp.maestra.repository.ProductoRepository;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.crud.CrudSupport;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.security.AuthenticatedUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RequisicionServiceTest {

    @Mock private RequisicionCompraRepository reqRepo;
    @Mock private DetalleRequisicionRepository detalleRepo;
    @Mock private DepartamentoRepository deptoRepo;
    @Mock private AlmacenRepository almacenRepo;
    @Mock private ProductoRepository productoRepo;
    @Mock private RequisicionAutomaticaActivaRepository autoReqRepo;
    @Mock private AuthPort authPort;
    @Mock private AuditLoggerPort auditLogger;

    private RequisicionService service;

    @BeforeEach
    void setUp() {
        CrudSupport crudSupport = new CrudSupport(authPort, auditLogger);
        service = new RequisicionService(reqRepo, detalleRepo, deptoRepo, almacenRepo, productoRepo, autoReqRepo, org.mockito.Mockito.mock(com.techsupply.erp.contabilidad.service.ContabilidadIntegracionService.class), authPort, crudSupport, auditLogger);
        lenient().when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(UUID.randomUUID(), "admin", "admin@techsupply.mx", null, null, null, Set.of("ADMIN"), Set.of())
        );
    }

    @Test
    void crearRequisicionGuardaJustificacionYFolio() {
        UUID deptoId = UUID.randomUUID();
        UUID sedeId = UUID.randomUUID();
        UUID prodId = UUID.randomUUID();

        Departamento depto = mock(Departamento.class);
        when(depto.isActivo()).thenReturn(true);
        when(depto.getSedeId()).thenReturn(sedeId);
        when(deptoRepo.findById(deptoId)).thenReturn(Optional.of(depto));

        Producto prod = mock(Producto.class);
        when(prod.isActivo()).thenReturn(true);
        when(productoRepo.findById(prodId)).thenReturn(Optional.of(prod));

        when(reqRepo.save(any(RequisicionCompra.class))).thenAnswer(inv -> inv.getArgument(0));

        RequisicionRequest req = new RequisicionRequest(
                deptoId, null, "MANUAL", "Reposición urgente de red",
                List.of(new DetalleRequisicionRequest(prodId, 4))
        );

        RequisicionResponse res = service.crear(req, "127.0.0.1");
        assertThat(res.estado()).isEqualTo("PENDIENTE");
        assertThat(res.justificacion()).isEqualTo("Reposición urgente de red");
        assertThat(res.folio()).startsWith("REQ-");
        verify(authPort).requireSedeAccess(sedeId);
    }

    @Test
    void aprobarYRechazarValidanSede() {
        UUID reqId = UUID.randomUUID();
        UUID deptoId = UUID.randomUUID();
        UUID sedeId = UUID.randomUUID();

        RequisicionCompra rq = new RequisicionCompra();
        rq.setDepartamentoId(deptoId);
        rq.setEstado("PENDIENTE");
        when(reqRepo.findById(reqId)).thenReturn(Optional.of(rq));
        when(reqRepo.save(any(RequisicionCompra.class))).thenAnswer(inv -> inv.getArgument(0));

        Departamento depto = mock(Departamento.class);
        when(depto.getSedeId()).thenReturn(sedeId);
        when(deptoRepo.findById(deptoId)).thenReturn(Optional.of(depto));

        RequisicionResponse rechazada = service.rechazar(reqId, new RechazarRequisicionRequest("Presupuesto agotado"), "127.0.0.1");
        assertThat(rechazada.estado()).isEqualTo("RECHAZADA");
        assertThat(rechazada.motivoRechazo()).isEqualTo("Presupuesto agotado");
        verify(authPort).requireSedeAccess(sedeId);
    }
}
