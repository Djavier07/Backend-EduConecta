package co.edu.sena.educonecta.dto;

import co.edu.sena.educonecta.domain.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/** Cuerpos de salida de la API. Nunca exponen la contraseña. */
public final class Responses {

    private Responses() {
    }

    public record UsuarioResponse(Integer id, String nombre, String apellido, String correo, Rol rol) {
        public static UsuarioResponse from(Usuario u) {
            return new UsuarioResponse(u.getId(), u.getNombre(), u.getApellido(), u.getCorreo(), u.getRol());
        }
    }

    public record CursoResponse(Integer id, Integer year, String grado, String jornada, EstadoCurso estado) {
        public static CursoResponse from(Curso c) {
            return new CursoResponse(c.getId(), c.getYear(), c.getGrado(), c.getJornada(), c.getEstado());
        }
    }

    public record AsignaturaResponse(Integer id, String nombre, String descripcion, EstadoAsignatura estado) {
        public static AsignaturaResponse from(Asignatura a) {
            return new AsignaturaResponse(a.getId(), a.getNombre(), a.getDescripcion(), a.getEstado());
        }
    }

    public record CursoAsignaturaResponse(Integer id, Integer idCurso, Integer idAsignatura,
                                          String asignatura, String periodo, Integer year) {
        public static CursoAsignaturaResponse from(CursoAsignatura ca) {
            return new CursoAsignaturaResponse(ca.getId(), ca.getCurso().getId(), ca.getAsignatura().getId(),
                    ca.getAsignatura().getNombre(), ca.getPeriodo(), ca.getYear());
        }
    }

    public record MatriculaResponse(Integer id, Integer idUsuario, String estudiante, Integer idCurso,
                                    LocalDate fechaMatricula, EstadoMatricula estado) {
        public static MatriculaResponse from(Matricula m) {
            return new MatriculaResponse(m.getId(), m.getUsuario().getId(), m.getUsuario().nombreCompleto(),
                    m.getCurso().getId(), m.getFechaMatricula(), m.getEstado());
        }
    }

    public record CalificacionResponse(Integer id, Integer idUsuario, Integer idAsignatura, String asignatura,
                                       BigDecimal nota, String tipoEvaluacion, LocalDate fecha, String observacion) {
        public static CalificacionResponse from(Calificacion c) {
            return new CalificacionResponse(c.getId(), c.getUsuario().getId(), c.getAsignatura().getId(),
                    c.getAsignatura().getNombre(), c.getNota(), c.getTipoEvaluacion(), c.getFecha(),
                    c.getObservacion());
        }
    }

    public record AlertaResponse(Integer id, Integer idUsuario, String tipoAlerta, NivelAlerta nivel,
                                 String mensaje, LocalDateTime fechaGenerado, EstadoAlerta estado) {
        public static AlertaResponse from(AlertaAcademica a) {
            return new AlertaResponse(a.getId(), a.getUsuario().getId(), a.getTipoAlerta(), a.getNivel(),
                    a.getMensaje(), a.getFechaGenerado(), a.getEstado());
        }
    }

    public record MateriaPromedio(String asignatura, BigDecimal promedio) {
    }

    /**
     * Radar Académico (RF06, RF07). Si el estudiante aún no tiene calificaciones,
     * promedio y nivel vienen en null y se explica en {@code mensaje}.
     */
    public record RadarResponse(Integer idEstudiante, String estudiante, BigDecimal promedio, NivelAlerta nivel,
                                int totalCalificaciones, List<MateriaPromedio> materiasQueRequierenAtencion,
                                String mensaje) {
    }

    public record CitacionResponse(Integer id, Integer idUsuario, String estudiante, LocalDate fecha,
                                   LocalTime hora, String motivo, String observacion, EstadoCitacion estado) {
        public static CitacionResponse from(Citacion c) {
            return new CitacionResponse(c.getId(), c.getUsuario().getId(), c.getUsuario().nombreCompleto(),
                    c.getFecha(), c.getHora(), c.getMotivo(), c.getObservacion(), c.getEstado());
        }
    }

    public record ComunicacionResponse(Integer id, Integer idRemitente, String remitente, Integer idDestinatario,
                                       String destinatario, Integer idCurso, String asunto, String mensaje,
                                       LocalDateTime fechaEnvio, String estado) {
        public static ComunicacionResponse from(Comunicacion c) {
            return new ComunicacionResponse(c.getId(), c.getRemitente().getId(), c.getRemitente().nombreCompleto(),
                    c.getDestinatario().getId(), c.getDestinatario().nombreCompleto(), c.getCurso().getId(),
                    c.getAsunto(), c.getMensaje(), c.getFechaEnvio(), c.getEstado());
        }
    }

    public record ApiError(LocalDateTime timestamp, int status, String error, String message,
                           List<String> detalles) {
    }
}
