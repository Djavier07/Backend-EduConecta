package co.edu.sena.educonecta.exception;

/** Se viola una regla de negocio (RN01-RN13). */
public class BusinessException extends RuntimeException {

    public BusinessException(String mensaje) {
        super(mensaje);
    }
}
