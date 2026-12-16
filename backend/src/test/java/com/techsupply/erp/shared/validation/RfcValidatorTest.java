package com.techsupply.erp.shared.validation;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RfcValidatorTest {

    private final RfcValidator validator = new RfcValidator();

    @Test
    void aceptaRfcMoralYFisicoValidos() {
        assertThat(validator.isValid("TEC980115AB1", null)).isTrue();
        assertThat(validator.isValid("GOCL900512XY3", null)).isTrue();
    }

    @Test
    void rechazaRfcConFormatoInvalido() {
        assertThat(validator.isValid("123456789012", null)).isFalse();
        assertThat(validator.isValid("ABC123", null)).isFalse();
    }
}
