package co.edu.sena.educonecta.exception;

/** El recurso ya existe (correo repetido, matrícula repetida, etc.). */
public class ConflictException extends RuntimeException {

    public ConflictException(String mensaje) {
        super(mensaje);
    }
}
