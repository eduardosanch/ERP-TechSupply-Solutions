package com.techsupply.erp.seguridad.service;

import com.techsupply.erp.seguridad.api.dto.LoginRequest;
import com.techsupply.erp.seguridad.api.dto.LoginResponse;
import com.techsupply.erp.seguridad.api.dto.UserInfoResponse;
import com.techsupply.erp.seguridad.domain.Permiso;
import com.techsupply.erp.seguridad.domain.Rol;
import com.techsupply.erp.seguridad.domain.Usuario;
import com.techsupply.erp.seguridad.repository.UsuarioRepository;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.exception.UnauthorizedException;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.security.AuthenticatedUser;
import com.techsupply.erp.shared.security.JwtProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtProvider jwtProvider;
    @Mock private AuditLoggerPort auditLogger;
    @Mock private AuthPort authPort;

    @InjectMocks
    private AuthService authService;

    @Test
    void loginExitosoGeneraTokenYRegistraBitacora() {
        UUID userId = UUID.randomUUID();
        UUID sedeId = UUID.randomUUID();

        Permiso p = mock(Permiso.class);
        when(p.getCodigo()).thenReturn("REPORTES:DASHBOARD:READ");

        Rol rol = new Rol();
        rol.setNombre("ADMIN");
        rol.setActivo(true);
        rol.setPermisos(Set.of(p));

        Usuario u = new Usuario();
        ReflectionTestUtils.setField(u, "id", userId);
        u.setUsername("admin");
        u.setEmail("admin@erp.mx");
        u.setPasswordHash("$2a$hash");
        u.setActivo(true);
        u.setSedeId(sedeId);
        u.setRoles(Set.of(rol));

        when(usuarioRepository.findWithRolesAndPermisosByUsername("admin")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("secret", "$2a$hash")).thenReturn(true);
        when(jwtProvider.generateToken(userId, "admin")).thenReturn("jwt-token-123");
        when(jwtProvider.getExpirationSeconds()).thenReturn(3600L);

        LoginResponse res = authService.login(new LoginRequest("admin", "secret"), "127.0.0.1");

        assertEquals("jwt-token-123", res.accessToken());
        assertEquals("Bearer", res.tokenType());
        assertTrue(res.user().roles().contains("ADMIN"));
        assertTrue(res.user().permisos().contains("REPORTES:DASHBOARD:READ"));
        verify(usuarioRepository).save(u);
        verify(auditLogger).registrarEventoSeguridad(eq(userId), eq("LOGIN_OK"), anyMap(), eq("127.0.0.1"));
    }

    @Test
    void loginFallaCuandoUsuarioNoExiste() {
        when(usuarioRepository.findWithRolesAndPermisosByUsername("x")).thenReturn(Optional.empty());
        assertThrows(UnauthorizedException.class, () ->
                authService.login(new LoginRequest("x", "123"), "127.0.0.1"));
        verify(auditLogger).registrarEventoSeguridad(isNull(), eq("LOGIN_FAIL"), anyMap(), eq("127.0.0.1"));
    }

    @Test
    void loginFallaCuandoUsuarioEstaInactivo() {
        Usuario u = new Usuario();
        ReflectionTestUtils.setField(u, "id", UUID.randomUUID());
        u.setUsername("inactivo");
        u.setActivo(false);
        when(usuarioRepository.findWithRolesAndPermisosByUsername("inactivo")).thenReturn(Optional.of(u));

        assertThrows(UnauthorizedException.class, () ->
                authService.login(new LoginRequest("inactivo", "123"), "127.0.0.1"));
    }

    @Test
    void loginFallaCuandoPasswordEsIncorrecto() {
        Usuario u = new Usuario();
        ReflectionTestUtils.setField(u, "id", UUID.randomUUID());
        u.setUsername("admin");
        u.setPasswordHash("hash");
        u.setActivo(true);

        when(usuarioRepository.findWithRolesAndPermisosByUsername("admin")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("mal", "hash")).thenReturn(false);

        assertThrows(UnauthorizedException.class, () ->
                authService.login(new LoginRequest("admin", "mal"), "127.0.0.1"));
    }

    @Test
    void meRetornaUsuarioActual() {
        UUID id = UUID.randomUUID();
        when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(id, "karla", "karla@erp.mx", null, null, null, Set.of("ADMIN"), Set.of("P1"))
        );

        UserInfoResponse me = authService.me();

        assertEquals(id, me.id());
        assertEquals("karla", me.username());
    }
}
