package com.techsupply.erp.shared.security;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;

class JwtProviderTest {

    private final JwtProvider jwtProvider =
            new JwtProvider("test-secret-key-muy-larga-y-segura-2026", 900000);

    @Test
    void generaYValidaTokenCorrectamente() {
        UUID userId = UUID.randomUUID();
        String token = jwtProvider.generateToken(userId, "admin");

        assertThat(jwtProvider.parseUserId(token)).isEqualTo(userId);
        assertThat(jwtProvider.getExpirationSeconds()).isEqualTo(900);
    }

    @Test
    void tokenInvalidoOManipuladoRetornaNull() {
        assertThat(jwtProvider.parseUserId("token.falso.invalido")).isNull();
    }
}
