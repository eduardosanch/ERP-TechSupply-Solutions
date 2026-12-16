package com.techsupply.erp.maestra.service;

import com.techsupply.erp.maestra.api.dto.AlmacenRequest;
import com.techsupply.erp.maestra.api.dto.DepartamentoRequest;
import com.techsupply.erp.maestra.api.dto.RutaEntregaRequest;
import com.techsupply.erp.maestra.api.dto.SedeRequest;
import com.techsupply.erp.maestra.api.dto.SedeResponse;
import com.techsupply.erp.maestra.domain.Sede;
import com.techsupply.erp.maestra.repository.AlmacenRepository;
import com.techsupply.erp.maestra.repository.DepartamentoRepository;
import com.techsupply.erp.maestra.repository.RutaEntregaRepository;
import com.techsupply.erp.maestra.repository.SedeRepository;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.crud.CrudSupport;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.exception.ResourceNotFoundException;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrganizacionServiceTest {

    @Mock private SedeRepository sedeRepo;
    @Mock private DepartamentoRepository deptoRepo;
    @Mock private AlmacenRepository almacenRepo;
    @Mock private RutaEntregaRepository rutaRepo;
    @Mock private AuthPort authPort;
    @Mock private AuditLoggerPort auditLogger;

    private OrganizacionService organizacionService;

    @BeforeEach
    void setUp() {
        CrudSupport crudSupport = new CrudSupport(authPort, auditLogger);
        organizacionService = new OrganizacionService(sedeRepo, deptoRepo, almacenRepo, rutaRepo, authPort, crudSupport);
        lenient().when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(UUID.randomUUID(), "admin", "admin@techsupply.mx", null, null, null, Set.of("ADMIN"), Set.of())
        );
    }

    @Test
    void crearDepartamentoFallaSiSedeNoExiste() {
        DepartamentoRequest req = new DepartamentoRequest(UUID.randomUUID(), "Finanzas");

        assertThatThrownBy(() -> organizacionService.crearDepartamento(req, "127.0.0.1"))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(deptoRepo, never()).save(any());
    }

    @Test
    void crearAlmacenRechazaSedeInactiva() {
        UUID sedeId = UUID.randomUUID();
        Sede sede = mock(Sede.class);
        when(sede.isActivo()).thenReturn(false);
        when(sedeRepo.findById(sedeId)).thenReturn(Optional.of(sede));

        AlmacenRequest req = new AlmacenRequest(sedeId, "ALM-01", "Almacén Norte", "Parque Industrial 1");

        assertThatThrownBy(() -> organizacionService.crearAlmacen(req, "127.0.0.1"))
                .isInstanceOf(BusinessException.class);
        verify(almacenRepo, never()).save(any());
    }

    @Test
    void crearAlmacenRechazaCodigoDuplicado() {
        UUID sedeId = UUID.randomUUID();
        Sede sede = mock(Sede.class);
        when(sede.isActivo()).thenReturn(true);
        when(sedeRepo.findById(sedeId)).thenReturn(Optional.of(sede));
        when(almacenRepo.existsByCodigo("ALM-MTY-01")).thenReturn(true);

        AlmacenRequest req = new AlmacenRequest(sedeId, "ALM-MTY-01", "Almacén Norte", "Parque Industrial 1");

        assertThatThrownBy(() -> organizacionService.crearAlmacen(req, "127.0.0.1"))
                .isInstanceOf(BusinessException.class);
        verify(almacenRepo, never()).save(any());
    }

    @Test
    void crearRutaFallaSiAlmacenNoExiste() {
        RutaEntregaRequest req = new RutaEntregaRequest(UUID.randomUUID(), "Ruta Centro", "CDMX", 12);

        assertThatThrownBy(() -> organizacionService.crearRuta(req, "127.0.0.1"))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(rutaRepo, never()).save(any());
    }

    @Test
    void crearSedeExitosaGuardaYAudita() {
        when(sedeRepo.save(any(Sede.class))).thenAnswer(inv -> inv.getArgument(0));

        SedeRequest req = new SedeRequest("Sede Puebla", "COMERCIAL", "Av. Juárez 100");
        SedeResponse res = organizacionService.crearSede(req, "127.0.0.1");

        assertThat(res.nombre()).isEqualTo("Sede Puebla");
        verify(auditLogger).registrar(any(), eq("SEDE"), any(), eq("CREATE"), isNull(), any(), eq("127.0.0.1"));
    }
}
