package com.techsupply.erp.seguridad.service;

import com.techsupply.erp.seguridad.api.dto.CreateUsuarioRequest;
import com.techsupply.erp.seguridad.api.dto.UpdateUsuarioRequest;
import com.techsupply.erp.seguridad.api.dto.UsuarioResponse;
import com.techsupply.erp.seguridad.domain.Rol;
import com.techsupply.erp.seguridad.domain.Usuario;
import com.techsupply.erp.seguridad.repository.RolRepository;
import com.techsupply.erp.seguridad.repository.UsuarioRepository;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.exception.ForbiddenException;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.security.AuthenticatedUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private RolRepository rolRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthPort authPort;
    @Mock private AuditLoggerPort auditLogger;

    @InjectMocks
    private UsuarioService service;

    @Test
    void listarMapeaUsuariosYRoles() {
        Rol r = new Rol();
        r.setNombre("VENTAS");
        Usuario u = new Usuario();
        ReflectionTestUtils.setField(u, "id", UUID.randomUUID());
        u.setUsername("vendedor1");
        u.setEmail("v1@erp.mx");
        u.setActivo(true);
        u.setRoles(Set.of(r));

        when(usuarioRepository.findAllByOrderByCreadoEnDesc()).thenReturn(List.of(u));

        List<UsuarioResponse> res = service.listar();
        assertEquals(1, res.size());
        assertTrue(res.get(0).roles().contains("VENTAS"));
    }

    @Test
    void crearGuardaUsuarioConPasswordHasheado() {
        UUID adminId = UUID.randomUUID();
        UUID rolId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Rol r = new Rol();
        ReflectionTestUtils.setField(r, "id", rolId);
        r.setNombre("VENTAS");

        when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(adminId, "admin", "a@erp.mx", null, null, null, Set.of("ADMIN"), Set.of())
        );
        when(usuarioRepository.existsByUsername("nuevo")).thenReturn(false);
        when(usuarioRepository.existsByEmail("nuevo@erp.mx")).thenReturn(false);
        when(rolRepository.findAllById(Set.of(rolId))).thenReturn(List.of(r));
        when(passwordEncoder.encode("Password123!")).thenReturn("$2a$encoded");
        when(usuarioRepository.save(any())).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            ReflectionTestUtils.setField(u, "id", userId);
            return u;
        });

        UsuarioResponse res = service.crear(
                new CreateUsuarioRequest("nuevo", "NUEVO@erp.mx", "Password123!", null, Set.of(rolId)), "127.0.0.1"
        );

        assertEquals("nuevo@erp.mx", res.email());
        assertTrue(res.roles().contains("VENTAS"));
    }

    @Test
    void crearRechazaAsignacionDeRolAdminPorNoAdmin() {
        UUID actorId = UUID.randomUUID();
        UUID rolAdminId = UUID.randomUUID();
        Rol rAdmin = new Rol();
        ReflectionTestUtils.setField(rAdmin, "id", rolAdminId);
        rAdmin.setNombre("ADMIN");

        when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(actorId, "gestor", "g@erp.mx", null, null, null, Set.of("RRHH"), Set.of())
        );
        when(usuarioRepository.existsByUsername("otro")).thenReturn(false);
        when(usuarioRepository.existsByEmail("otro@erp.mx")).thenReturn(false);
        when(rolRepository.findAllById(Set.of(rolAdminId))).thenReturn(List.of(rAdmin));

        assertThrows(ForbiddenException.class, () ->
                service.crear(new CreateUsuarioRequest("otro", "otro@erp.mx", "Password123!", null, Set.of(rolAdminId)), "127.0.0.1"));
    }

    @Test
    void actualizarRechazaDesactivarUltimoAdminActivo() {
        UUID actorId = UUID.randomUUID();
        UUID targetId = UUID.randomUUID();
        UUID rolVentasId = UUID.randomUUID();

        Rol rAdmin = new Rol();
        rAdmin.setNombre("ADMIN");
        Rol rVentas = new Rol();
        ReflectionTestUtils.setField(rVentas, "id", rolVentasId);
        rVentas.setNombre("VENTAS");

        Usuario u = new Usuario();
        ReflectionTestUtils.setField(u, "id", targetId);
        u.setEmail("admin@erp.mx");
        u.setActivo(true);
        u.setRoles(Set.of(rAdmin));

        when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(actorId, "admin", "a@erp.mx", null, null, null, Set.of("ADMIN"), Set.of())
        );
        when(usuarioRepository.findWithRolesAndPermisosById(targetId)).thenReturn(Optional.of(u));
        when(rolRepository.findAllById(Set.of(rolVentasId))).thenReturn(List.of(rVentas));
        when(usuarioRepository.countActiveAdmins()).thenReturn(1L);

        assertThrows(BusinessException.class, () ->
                service.actualizar(targetId, new UpdateUsuarioRequest("admin@erp.mx", null, true, Set.of(rolVentasId)), "127.0.0.1"));
    }

    @Test
    void actualizarExitosoModificaDatosYAudita() {
        UUID actorId = UUID.randomUUID();
        UUID targetId = UUID.randomUUID();
        UUID rolId = UUID.randomUUID();

        Rol r = new Rol();
        ReflectionTestUtils.setField(r, "id", rolId);
        r.setNombre("VENTAS");

        Usuario u = new Usuario();
        ReflectionTestUtils.setField(u, "id", targetId);
        u.setUsername("v1");
        u.setEmail("old@erp.mx");
        u.setActivo(true);
        u.setRoles(Set.of(r));

        when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(actorId, "admin", "a@erp.mx", null, null, null, Set.of("ADMIN"), Set.of())
        );
        when(usuarioRepository.findWithRolesAndPermisosById(targetId)).thenReturn(Optional.of(u));
        when(rolRepository.findAllById(Set.of(rolId))).thenReturn(List.of(r));
        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        UsuarioResponse res = service.actualizar(
                targetId, new UpdateUsuarioRequest("new@erp.mx", null, true, Set.of(rolId)), "127.0.0.1"
        );
        assertEquals("new@erp.mx", res.email());
    }

    @Test
    void desactivarRechazaAutoDesactivacion() {
        UUID selfId = UUID.randomUUID();
        Usuario u = new Usuario();
        ReflectionTestUtils.setField(u, "id", selfId);

        when(usuarioRepository.findWithRolesAndPermisosById(selfId)).thenReturn(Optional.of(u));
        when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(selfId, "admin", "a@erp.mx", null, null, null, Set.of("ADMIN"), Set.of())
        );

        assertThrows(BusinessException.class, () -> service.desactivar(selfId, "127.0.0.1"));
    }

    @Test
    void desactivarExitosoMarcaInactivo() {
        UUID actorId = UUID.randomUUID();
        UUID targetId = UUID.randomUUID();
        Rol r = new Rol();
        r.setNombre("VENTAS");

        Usuario u = new Usuario();
        ReflectionTestUtils.setField(u, "id", targetId);
        u.setActivo(true);
        u.setRoles(Set.of(r));

        when(usuarioRepository.findWithRolesAndPermisosById(targetId)).thenReturn(Optional.of(u));
        when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(actorId, "admin", "a@erp.mx", null, null, null, Set.of("ADMIN"), Set.of())
        );

        service.desactivar(targetId, "127.0.0.1");
        assertFalse(u.isActivo());
        verify(usuarioRepository).save(u);
    }
}
