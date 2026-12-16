package com.techsupply.erp.ventas.service;

import com.techsupply.erp.maestra.domain.Cliente;
import com.techsupply.erp.maestra.domain.Producto;
import com.techsupply.erp.maestra.repository.ClienteRepository;
import com.techsupply.erp.maestra.repository.ProductoRepository;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.crud.CrudSupport;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.security.AuthenticatedUser;
import com.techsupply.erp.ventas.api.dto.CotizacionRequest;
import com.techsupply.erp.ventas.api.dto.CotizacionResponse;
import com.techsupply.erp.ventas.api.dto.DetalleCotizacionRequest;
import com.techsupply.erp.ventas.domain.Cotizacion;
import com.techsupply.erp.ventas.domain.DetalleCotizacion;
import com.techsupply.erp.ventas.repository.CotizacionRepository;
import com.techsupply.erp.ventas.repository.DetalleCotizacionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CotizacionServiceTest {

    @Mock private CotizacionRepository cotizacionRepo;
    @Mock private DetalleCotizacionRepository detalleRepo;
    @Mock private ClienteRepository clienteRepo;
    @Mock private ProductoRepository productoRepo;
    @Mock private AuthPort authPort;
    @Mock private CrudSupport crudSupport;
    @Mock private AuditLoggerPort auditLogger;

    @InjectMocks
    private CotizacionService service;

    @Test
    void crearExitosoCalculaTotalYGuardaDetalles() {
        UUID userId = UUID.randomUUID();
        UUID clienteId = UUID.randomUUID();
        UUID prodId = UUID.randomUUID();
        UUID cotId = UUID.randomUUID();

        Cliente cli = new Cliente();
        ReflectionTestUtils.setField(cli, "id", clienteId);
        cli.setActivo(true);

        Producto prod = new Producto();
        ReflectionTestUtils.setField(prod, "id", prodId);
        prod.setSku("SKU-01");
        prod.setActivo(true);
        prod.setPrecioVenta(new BigDecimal("500.00"));

        when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(userId, "vendedor", "v@erp.mx", null, null, null, Set.of("VENTAS"), Set.of())
        );
        when(clienteRepo.findById(clienteId)).thenReturn(Optional.of(cli));
        when(productoRepo.findById(prodId)).thenReturn(Optional.of(prod));
        when(cotizacionRepo.existsByFolio(anyString())).thenReturn(false);
        when(cotizacionRepo.save(any())).thenAnswer(inv -> {
            Cotizacion c = inv.getArgument(0);
            ReflectionTestUtils.setField(c, "id", cotId);
            return c;
        });
        when(detalleRepo.findByCotizacionId(cotId)).thenReturn(List.of());

        CotizacionRequest req = new CotizacionRequest(
                clienteId,
                LocalDate.now().plusDays(10),
                List.of(new DetalleCotizacionRequest(prodId, 3, new BigDecimal("100.00")))
        );

        CotizacionResponse res = service.crear(req, "127.0.0.1");

        assertEquals("VIGENTE", res.estado());
        assertEquals(new BigDecimal("1400.00"), res.total());
        verify(detalleRepo).save(any(DetalleCotizacion.class));
    }

    @Test
    void crearRechazaClienteInactivo() {
        UUID clienteId = UUID.randomUUID();
        Cliente cli = new Cliente();
        cli.setActivo(false);
        when(clienteRepo.findById(clienteId)).thenReturn(Optional.of(cli));

        CotizacionRequest req = new CotizacionRequest(
                clienteId,
                LocalDate.now().plusDays(5),
                List.of(new DetalleCotizacionRequest(UUID.randomUUID(), 1, BigDecimal.ZERO))
        );
        assertThrows(BusinessException.class, () -> service.crear(req, "127.0.0.1"));
    }

    @Test
    void crearRechazaVigenciaPasada() {
        UUID clienteId = UUID.randomUUID();
        Cliente cli = new Cliente();
        cli.setActivo(true);
        when(clienteRepo.findById(clienteId)).thenReturn(Optional.of(cli));

        CotizacionRequest req = new CotizacionRequest(
                clienteId,
                LocalDate.now().minusDays(1),
                List.of(new DetalleCotizacionRequest(UUID.randomUUID(), 1, BigDecimal.ZERO))
        );
        assertThrows(BusinessException.class, () -> service.crear(req, "127.0.0.1"));
    }

    @Test
    void crearRechazaProductoDuplicado() {
        UUID clienteId = UUID.randomUUID();
        UUID prodId = UUID.randomUUID();
        Cliente cli = new Cliente();
        cli.setActivo(true);
        Producto prod = new Producto();
        ReflectionTestUtils.setField(prod, "id", prodId);
        prod.setActivo(true);
        prod.setPrecioVenta(new BigDecimal("100.00"));

        when(clienteRepo.findById(clienteId)).thenReturn(Optional.of(cli));
        when(productoRepo.findById(prodId)).thenReturn(Optional.of(prod));

        CotizacionRequest req = new CotizacionRequest(
                clienteId,
                LocalDate.now().plusDays(5),
                List.of(
                        new DetalleCotizacionRequest(prodId, 1, BigDecimal.ZERO),
                        new DetalleCotizacionRequest(prodId, 2, BigDecimal.ZERO)
                )
        );
        assertThrows(BusinessException.class, () -> service.crear(req, "127.0.0.1"));
    }

    @Test
    void cancelarExitosoCambiaEstado() {
        UUID userId = UUID.randomUUID();
        UUID cotId = UUID.randomUUID();
        UUID clienteId = UUID.randomUUID();

        Cotizacion cot = new Cotizacion();
        ReflectionTestUtils.setField(cot, "id", cotId);
        cot.setClienteId(clienteId);
        cot.setEstado("VIGENTE");

        when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(userId, "vendedor", "v@erp.mx", null, null, null, Set.of("VENTAS"), Set.of())
        );
        when(cotizacionRepo.findById(cotId)).thenReturn(Optional.of(cot));
        when(cotizacionRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(detalleRepo.findByCotizacionId(cotId)).thenReturn(List.of());

        CotizacionResponse res = service.cancelar(cotId, "127.0.0.1");
        assertEquals("CANCELADA", res.estado());
    }
}
