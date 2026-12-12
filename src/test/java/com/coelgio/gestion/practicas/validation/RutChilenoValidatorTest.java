package com.coelgio.gestion.practicas.validation;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RutChilenoValidatorTest {

    private final RutChilenoValidator validador = new RutChilenoValidator();

    @Test
    void aceptaRutsConDigitoVerificadorCorrecto() {
        assertThat(validador.isValid("12345678-5", null)).isTrue();
        assertThat(validador.isValid("20123456-5", null)).isTrue();
        assertThat(validador.isValid("76543210-3", null)).isTrue();
        assertThat(validador.isValid("12.345.678-5", null)).isTrue(); // con puntos
    }

    @Test
    void rechazaDigitoVerificadorIncorrecto() {
        assertThat(validador.isValid("12345678-9", null)).isFalse();
        assertThat(validador.isValid("20123456-7", null)).isFalse();
    }

    @Test
    void rechazaFormatosInvalidos() {
        assertThat(validador.isValid("123456785", null)).isFalse(); // sin guion
        assertThat(validador.isValid("abc-5", null)).isFalse();
        assertThat(validador.isValid("", null)).isFalse();
    }

    @Test
    void valorNuloSeDejaALaObligatoriedadDeNotBlank() {
        assertThat(validador.isValid(null, null)).isTrue();
    }
}
