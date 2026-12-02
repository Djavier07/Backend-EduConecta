package co.edu.sena.educonecta.dto;

import co.edu.sena.educonecta.domain.EstadoAsignatura;
import co.edu.sena.educonecta.domain.EstadoCurso;
import co.edu.sena.educonecta.domain.Rol;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/** Cuerpos de entrada de la API, con sus validaciones. */
public final class Requests {

    private Requests() {
    }

    /** RF01. En la creación la contraseña es obligatoria; en la edición es opcional. */
    public record UsuarioRequest(
            @NotBlank @Size(max = 100) String nombre,
            @NotBlank @Size(max = 100) String apellido,
            @NotBlank @Email @Size(max = 150) String correo,
            @Size(min = 8, max = 100) String password,
            @NotNull Rol rol) {
    }

    /** RF02 */
    public record CursoRequest(
            @NotNull @Min(2000) @Max(2100) Integer year,
            @NotBlank @Size(max = 30) String grado,
            @NotBlank @Size(max = 30) String jornada,
            EstadoCurso estado) {
    }

    /** RF04 */
    public record AsignaturaRequest(
            @NotBlank @Size(max = 100) String nombre,
            String descripcion,
            EstadoAsignatura estado) {
    }

    /** RF04: asociar una asignatura a un curso por periodo y año. */
    public record CursoAsignaturaRequest(
            @NotNull Integer idAsignatura,
            @NotBlank @Size(max = 30) String periodo,
            @NotNull Integer year) {
    }

    /** RF03 */
    public record MatriculaRequest(
            @NotNull Integer idUsuario,
            @NotNull Integer idCurso) {
    }

    /** Cambio de estado genérico (matrícula, citación, alerta). Se valida contra el enum correspondiente. */
    public record CambioEstadoRequest(@NotBlank String estado) {
    }

    /** RF05 / RN06: la nota debe estar entre 0 y 5. */
    public record CalificacionRequest(
            @NotNull Integer idUsuario,
            @NotNull Integer idAsignatura,
            @NotNull
            @DecimalMin(value = "0.0", message = "La nota debe estar entre 0 y 5")
            @DecimalMax(value = "5.0", message = "La nota debe estar entre 0 y 5")
            @Digits(integer = 1, fraction = 2, message = "La nota admite máximo 2 decimales")
            BigDecimal nota,
            @NotBlank @Size(max = 50) String tipoEvaluacion,
            LocalDate fecha,
            String observacion) {
    }

    public record CalificacionUpdateRequest(
            @NotNull
            @DecimalMin(value = "0.0", message = "La nota debe estar entre 0 y 5")
            @DecimalMax(value = "5.0", message = "La nota debe estar entre 0 y 5")
            @Digits(integer = 1, fraction = 2, message = "La nota admite máximo 2 decimales")
            BigDecimal nota,
            @NotBlank @Size(max = 50) String tipoEvaluacion,
            LocalDate fecha,
            String observacion) {
    }

    /** RF08 */
    public record CitacionRequest(
            @NotNull Integer idUsuario,
            @NotNull @FutureOrPresent LocalDate fecha,
            @NotNull LocalTime hora,
            @NotBlank @Size(max = 255) String motivo,
            String observacion) {
    }

    /** RF09: el remitente es el usuario autenticado. */
    public record ComunicacionRequest(
            @NotNull Integer idDestinatario,
            @NotNull Integer idCurso,
            @NotBlank @Size(max = 200) String asunto,
            @NotBlank String mensaje) {
    }
}
