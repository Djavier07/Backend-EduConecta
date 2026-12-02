package co.edu.sena.educonecta.service;

import co.edu.sena.educonecta.domain.NivelAlerta;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;

/**
 * Reglas puras del Radar Académico (RN10, RN11). Sin dependencias de Spring ni de la base de datos,
 * para poder probarlas de forma aislada. Replica la lógica de fn_actualizar_radar() de PostgreSQL:
 * <pre>
 *   VERDE >= 3.0 | AMARILLO >= 2.5 y < 3.0 | ROJO < 2.5
 * </pre>
 * La clasificación se hace con el promedio SIN redondear (igual que el trigger); el redondeo a
 * 2 decimales es solo para mostrarlo.
 */
public final class RadarCalculator {

    public static final BigDecimal UMBRAL_VERDE = new BigDecimal("3.0");
    public static final BigDecimal UMBRAL_AMARILLO = new BigDecimal("2.5");

    private RadarCalculator() {
    }

    /** Promedio aritmético exacto (10 decimales) o {@code null} si no hay notas. */
    public static BigDecimal promedio(Collection<BigDecimal> notas) {
        if (notas == null || notas.isEmpty()) {
            return null;
        }
        BigDecimal suma = notas.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return suma.divide(BigDecimal.valueOf(notas.size()), 10, RoundingMode.HALF_UP);
    }

    public static NivelAlerta clasificar(BigDecimal promedio) {
        if (promedio == null) {
            throw new IllegalArgumentException("El promedio no puede ser nulo");
        }
        if (promedio.compareTo(UMBRAL_VERDE) >= 0) {
            return NivelAlerta.VERDE;
        }
        if (promedio.compareTo(UMBRAL_AMARILLO) >= 0) {
            return NivelAlerta.AMARILLO;
        }
        return NivelAlerta.ROJO;
    }

    /** Una materia requiere atención cuando su promedio es menor a 3.0. */
    public static boolean requiereAtencion(BigDecimal promedioMateria) {
        return promedioMateria.compareTo(UMBRAL_VERDE) < 0;
    }

    public static BigDecimal redondear(BigDecimal valor) {
        return valor == null ? null : valor.setScale(2, RoundingMode.HALF_UP);
    }
}
