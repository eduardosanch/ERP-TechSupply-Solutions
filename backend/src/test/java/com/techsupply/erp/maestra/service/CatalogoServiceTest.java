package com.techsupply.erp.maestra.service;

import com.techsupply.erp.maestra.api.dto.ClienteRequest;
import com.techsupply.erp.maestra.api.dto.ProductoRequest;
import com.techsupply.erp.maestra.api.dto.ProductoResponse;
import com.techsupply.erp.maestra.domain.CategoriaProducto;
import com.techsupply.erp.maestra.domain.Producto;
import com.techsupply.erp.maestra.domain.Proveedor;
import com.techsupply.erp.maestra.repository.CategoriaProductoRepository;
import com.techsupply.erp.maestra.repository.ClienteRepository;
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
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CatalogoServiceTest {

    @Mock private CategoriaProductoRepository categoriaRepo;
    @Mock private ProveedorRepository proveedorRepo;
    @Mock private ProductoRepository productoRepo;
    @Mock private ClienteRepository clienteRepo;
    @Mock private AuthPort authPort;
    @Mock private AuditLoggerPort auditLogger;

    private CatalogoService catalogoService;

    @BeforeEach
    void setUp() {
        CrudSupport crudSupport = new CrudSupport(authPort, auditLogger);
        catalogoService = new CatalogoService(categoriaRepo, proveedorRepo, productoRepo, clienteRepo, authPort, crudSupport);
        lenient().when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(UUID.randomUUID(), "admin", "admin@techsupply.mx", null, null, null, Set.of("ADMIN"), Set.of())
        );
    }

    private void mockActiveRefs(UUID catId, UUID provId) {
        CategoriaProducto cat = mock(CategoriaProducto.class);
        when(cat.isActivo()).thenReturn(true);
        when(categoriaRepo.findById(catId)).thenReturn(Optional.of(cat));

        Proveedor prov = mock(Proveedor.class);
        when(prov.isActivo()).thenReturn(true);
        when(proveedorRepo.findById(provId)).thenReturn(Optional.of(prov));
    }

    @Test
    void crearProductoRechazaPrecioVentaMenorAlCosto() {
        UUID catId = UUID.randomUUID();
        UUID provId = UUID.randomUUID();
        mockActiveRefs(catId, provId);

        ProductoRequest req = new ProductoRequest(
                catId, provId, "LAP-TEST-01", null, "Laptop Test",
                new BigDecimal("1000.00"), new BigDecimal("850.00"), 5, 365
        );

        assertThatThrownBy(() -> catalogoService.crearProducto(req, "127.0.0.1"))
                .isInstanceOf(BusinessException.class);
        verify(productoRepo, never()).save(any());
    }

    @Test
    void crearProductoRechazaSkuDuplicado() {
        UUID catId = UUID.randomUUID();
        UUID provId = UUID.randomUUID();
        mockActiveRefs(catId, provId);
        when(productoRepo.existsBySku("LAP-DUP-01")).thenReturn(true);

        ProductoRequest req = new ProductoRequest(
                catId, provId, "LAP-DUP-01", null, "Laptop Duplicada",
                new BigDecimal("1000.00"), new BigDecimal("1400.00"), 5, 365
        );

        assertThatThrownBy(() -> catalogoService.crearProducto(req, "127.0.0.1"))
                .isInstanceOf(BusinessException.class);
        verify(productoRepo, never()).save(any());
    }

    @Test
    void crearProductoRechazaProveedorInactivo() {
        UUID catId = UUID.randomUUID();
        UUID provId = UUID.randomUUID();
        CategoriaProducto cat = mock(CategoriaProducto.class);
        when(cat.isActivo()).thenReturn(true);
        when(categoriaRepo.findById(catId)).thenReturn(Optional.of(cat));

        Proveedor prov = mock(Proveedor.class);
        when(prov.isActivo()).thenReturn(false);
        when(proveedorRepo.findById(provId)).thenReturn(Optional.of(prov));

        ProductoRequest req = new ProductoRequest(
                catId, provId, "LAP-INACT-01", null, "Laptop Test",
                new BigDecimal("1000.00"), new BigDecimal("1400.00"), 5, 365
        );

        assertThatThrownBy(() -> catalogoService.crearProducto(req, "127.0.0.1"))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void crearProductoExitosoGuardaYAudita() {
        UUID catId = UUID.randomUUID();
        UUID provId = UUID.randomUUID();
        mockActiveRefs(catId, provId);
        when(productoRepo.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductoRequest req = new ProductoRequest(
                catId, provId, "mon-27-4k", null, "Monitor 27 4K",
                new BigDecimal("4000.00"), new BigDecimal("5500.00"), 3, 365
        );

        ProductoResponse res = catalogoService.crearProducto(req, "127.0.0.1");
        assertThat(res.sku()).isEqualTo("MON-27-4K");
        verify(auditLogger).registrar(any(), eq("PRODUCTO"), any(), eq("CREATE"), isNull(), any(), eq("127.0.0.1"));
    }

    @Test
    void desactivarProductoEjecutaBajaLogica() {
        UUID prodId = UUID.randomUUID();
        Producto p = new Producto();
        p.setActivo(true);
        when(productoRepo.findById(prodId)).thenReturn(Optional.of(p));

        catalogoService.desactivarProducto(prodId, "127.0.0.1");

        assertThat(p.isActivo()).isFalse();
        verify(productoRepo).save(p);
        verify(auditLogger).registrar(any(), eq("PRODUCTO"), eq(prodId), eq("DEACTIVATE"), any(), any(), eq("127.0.0.1"));
    }

    @Test
    void crearClienteRechazaRfcDuplicado() {
        when(clienteRepo.existsByRfc("ABC123456XYZ")).thenReturn(true);

        ClienteRequest req = new ClienteRequest(
                "ABC123456XYZ", "Empresa Demo S.A.", "demo@empresa.mx",
                "Av. Reforma 100", new BigDecimal("50000.00"), 30
        );

        assertThatThrownBy(() -> catalogoService.crearCliente(req, "127.0.0.1"))
                .isInstanceOf(BusinessException.class);
        verify(clienteRepo, never()).save(any());
    }
}
