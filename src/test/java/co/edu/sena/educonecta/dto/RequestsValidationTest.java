package co.edu.sena.educonecta.dto;

import co.edu.sena.educonecta.domain.Rol;
import co.edu.sena.educonecta.dto.Requests.CalificacionRequest;
import co.edu.sena.educonecta.dto.Requests.UsuarioRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/** RN06 (nota entre 0 y 5) y validación de campos obligatorios de HU01. */
class RequestsValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void init() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void close() {
        factory.close();
    }

    private static CalificacionRequest conNota(String nota) {
        return new CalificacionRequest(1, 1, nota == null ? null : new BigDecimal(nota), "Parcial", null, null);
    }

    @ParameterizedTest(name = "nota {0} es válida")
    @ValueSource(strings = {"0", "0.0", "2.5", "3.75", "5", "5.0"})
    void notasValidas(String nota) {
        assertThat(validator.validate(conNota(nota))).isEmpty();
    }

    @ParameterizedTest(name = "nota {0} es inválida")
    @ValueSource(strings = {"-0.1", "-1", "5.01", "5.1", "6", "10", "3.555"})
    void notasFueraDeRangoODeDemasiadosDecimales(String nota) {
        assertThat(validator.validate(conNota(nota))).isNotEmpty();
    }

    @Test
    @DisplayName("La nota es obligatoria")
    void notaNula() {
        assertThat(validator.validate(conNota(null))).isNotEmpty();
    }

    @Test
    @DisplayName("El tipo de evaluación no puede estar en blanco")
    void tipoEvaluacionEnBlanco() {
        CalificacionRequest r = new CalificacionRequest(1, 1, new BigDecimal("3.0"), "  ", null, null);
        assertThat(validator.validate(r)).isNotEmpty();
    }

    @Test
    @DisplayName("Usuario válido pasa la validación")
    void usuarioValido() {
        UsuarioRequest r = new UsuarioRequest("Ana", "Ruiz", "ana@correo.com", "Secreta123", Rol.PROFESOR);
        assertThat(validator.validate(r)).isEmpty();
    }

    @Test
    @DisplayName("Usuario con campos vacíos, correo mal formado y contraseña corta es inválido")
    void usuarioInvalido() {
        UsuarioRequest r = new UsuarioRequest("", " ", "no-es-correo", "123", null);
        assertThat(validator.validate(r)).hasSize(5);
    }
}
