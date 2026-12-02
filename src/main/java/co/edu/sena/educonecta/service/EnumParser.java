package co.edu.sena.educonecta.service;

import co.edu.sena.educonecta.exception.BusinessException;

import java.util.Arrays;

final class EnumParser {

    private EnumParser() {
    }

    static <E extends Enum<E>> E parse(Class<E> tipo, String valor) {
        try {
            return Enum.valueOf(tipo, valor.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BusinessException("Estado inválido '" + valor + "'. Valores permitidos: "
                    + Arrays.toString(tipo.getEnumConstants()));
        }
    }
}
