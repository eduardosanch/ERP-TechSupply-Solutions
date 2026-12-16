package com.techsupply.erp.shared.security;

import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.exception.ForbiddenException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AuthPortAdapterTest {

    @Mock
    private AuditLoggerPort auditLogger;

    @InjectMocks
    private AuthPortAdapter authPort;

    @AfterEach
    void cleanup() {
        SecurityContextHolder.clearContext();
    }

    private void setPrincipal(Set<String> roles, Set<String> permisos, UUID sedeId, UUID clienteId) {
        AuthenticatedUser user = new AuthenticatedUser(
                UUID.randomUUID(), "tester", "t@techsupply.mx",
                null, clienteId, sedeId, roles, permisos
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, List.of())
        );
    }

    @Test
    void requirePermissionPermiteCuandoExiste() {
        setPrincipal(Set.of("ADMIN"), Set.of("SEGURIDAD:USUARIO:READ"), null, null);
        assertThatCode(() -> authPort.requirePermission("SEGURIDAD:USUARIO:READ"))
                .doesNotThrowAnyException();
    }

    @Test
    void requirePermissionRechazaYAuditaCuandoFalta() {
        setPrincipal(Set.of("VENTAS"), Set.of(), null, null);
        assertThatThrownBy(() -> authPort.requirePermission("SEGURIDAD:USUARIO:READ"))
                .isInstanceOf(ForbiddenException.class);
        verify(auditLogger).registrarEventoSeguridad(
                org.mockito.ArgumentMatchers.any(), eq("ACCESS_DENIED"), anyMap(), anyString()
        );
    }

    @Test
    void requireSedeAccessRechazaSedeAjena() {
        UUID miSede = UUID.randomUUID();
        UUID otraSede = UUID.randomUUID();
        setPrincipal(Set.of("ALMACEN"), Set.of(), miSede, null);

        assertThatThrownBy(() -> authPort.requireSedeAccess(otraSede))
                .isInstanceOf(ForbiddenException.class);
    }
}
