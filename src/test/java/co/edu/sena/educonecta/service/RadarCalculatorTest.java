package co.edu.sena.educonecta.service;

import co.edu.sena.educonecta.domain.NivelAlerta;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RadarCalculatorTest {

    private static List<BigDecimal> notas(String... valores) {
        return java.util.Arrays.stream(valores).map(BigDecimal::new).toList();
    }

    // ------------------------------------------------------------ promedio (RN10)

    @Test
    @DisplayName("Caso exitoso: promedio de los datos de prueba del informe (2.5, 4.0, 3.8, 2.7) = 3.25")
    void promedioDatosDelInforme() {
        BigDecimal promedio = RadarCalculator.promedio(notas("2.5", "4.0", "3.8", "2.7"));

        assertThat(RadarCalculator.redondear(promedio)).isEqualByComparingTo("3.25");
    }

    @Test
    void promedioDeUnaSolaNotaEsLaMismaNota() {
        assertThat(RadarCalculator.promedio(notas("4.2"))).isEqualByComparingTo("4.2");
    }

    @Test
    @DisplayName("Sin calificaciones el promedio es null")
    void promedioSinNotas() {
        assertThat(RadarCalculator.promedio(List.of())).isNull();
        assertThat(RadarCalculator.promedio(null)).isNull();
    }

    @Test
    void promedioConNotasLimite() {
        assertThat(RadarCalculator.promedio(notas("0", "5"))).isEqualByComparingTo("2.5");
        assertThat(RadarCalculator.promedio(notas("0", "0"))).isEqualByComparingTo("0");
        assertThat(RadarCalculator.promedio(notas("5", "5"))).isEqualByComparingTo("5");
    }

    @Test
    @DisplayName("Un promedio periódico se calcula con precisión (10/3 = 3.3333...)")
    void promedioPeriodico() {
        BigDecimal promedio = RadarCalculator.promedio(notas("3.0", "3.0", "4.0"));

        assertThat(RadarCalculator.redondear(promedio)).isEqualByComparingTo("3.33");
    }

    // ------------------------------------------------------------ clasificación (RN11)

    @ParameterizedTest(name = "promedio {0} -> {1}")
    @CsvSource({
            "5.0,   VERDE",
            "3.25,  VERDE",
            "3.0,   VERDE",       // límite inferior de VERDE (>= 3.0)
            "2.99,  AMARILLO",
            "2.8,   AMARILLO",    // ejemplo del informe (Juan Pérez, riesgo académico)
            "2.5,   AMARILLO",    // límite inferior de AMARILLO (>= 2.5)
            "2.49,  ROJO",
            "1.0,   ROJO",
            "0.0,   ROJO"
    })
    void clasificaSegunLosUmbrales(String promedio, NivelAlerta esperado) {
        assertThat(RadarCalculator.clasificar(new BigDecimal(promedio))).isEqualTo(esperado);
    }

    @Test
    @DisplayName("La clasificación usa el promedio sin redondear: 2.996 se muestra 3.00 pero es AMARILLO")
    void clasificaConPromedioSinRedondear() {
        BigDecimal promedio = new BigDecimal("2.996");

        assertThat(RadarCalculator.redondear(promedio)).isEqualByComparingTo("3.00");
        assertThat(RadarCalculator.clasificar(promedio)).isEqualTo(NivelAlerta.AMARILLO);
    }

    @Test
    void clasificarRechazaPromedioNulo() {
        assertThatThrownBy(() -> RadarCalculator.clasificar(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ------------------------------------------------------------ materias que requieren atención

    @ParameterizedTest(name = "promedio de materia {0} -> requiere atención: {1}")
    @CsvSource({"2.5,true", "2.7,true", "2.99,true", "3.0,false", "3.8,false", "0.0,true", "5.0,false"})
    void materiaRequiereAtencionSiPromedioMenorA3(String promedio, boolean esperado) {
        assertThat(RadarCalculator.requiereAtencion(new BigDecimal(promedio))).isEqualTo(esperado);
    }
}
