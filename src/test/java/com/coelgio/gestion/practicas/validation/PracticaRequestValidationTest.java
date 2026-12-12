package com.coelgio.gestion.practicas.validation;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.coelgio.gestion.practicas.dto.PracticaRequest;
import com.coelgio.gestion.practicas.model.EstadoPractica;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

/** Prueba las validaciones del request sin levantar Spring ni la base de datos. */
class PracticaRequestValidationTest {

    private final Validator validador = Validation.buildDefaultValidatorFactory().getValidator();

    private PracticaRequest request(LocalDateTime inicio, LocalDateTime termino, String descripcion, Long supervisorId) {
        return new PracticaRequest(inicio, termino, descripcion, EstadoPractica.PENDIENTE, supervisorId, 1L, 1L);
    }

    @Test
    void requestCorrectoNoTieneErrores() {
        PracticaRequest datos = request(LocalDateTime.of(2027, 3, 1, 9, 0), LocalDateTime.of(2027, 6, 30, 18, 0),
                "Desarrollo de módulos backend y pruebas.", 2L);

        assertThat(validador.validate(datos)).isEmpty();
    }

    @Test
    void fechaDeTerminoAnteriorAlInicioEsInvalida() {
        PracticaRequest datos = request(LocalDateTime.of(2027, 6, 30, 9, 0), LocalDateTime.of(2027, 3, 1, 18, 0),
                "Desarrollo de módulos backend y pruebas.", 2L);

        Set<ConstraintViolation<PracticaRequest>> errores = validador.validate(datos);

        assertThat(errores).extracting(ConstraintViolation::getMessage)
                .contains("La fecha de término debe ser posterior a la fecha de inicio");
    }

    @Test
    void camposObligatoriosYDescripcionCortaSeReportan() {
        PracticaRequest datos = request(null, null, "corta", null);

        Set<ConstraintViolation<PracticaRequest>> errores = validador.validate(datos);

        assertThat(errores).extracting(ConstraintViolation::getMessage).contains(
                "La fecha de inicio de la práctica es obligatoria",
                "La fecha de término de la práctica es obligatoria",
                "La descripción de actividades debe tener entre 10 y 2000 caracteres",
                "El id del profesor supervisor es obligatorio");
    }
}
