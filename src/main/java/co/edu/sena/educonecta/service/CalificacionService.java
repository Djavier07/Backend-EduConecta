package co.edu.sena.educonecta.service;

import co.edu.sena.educonecta.domain.Asignatura;
import co.edu.sena.educonecta.domain.Calificacion;
import co.edu.sena.educonecta.domain.EstadoAsignatura;
import co.edu.sena.educonecta.domain.Rol;
import co.edu.sena.educonecta.domain.Usuario;
import co.edu.sena.educonecta.dto.Requests.CalificacionRequest;
import co.edu.sena.educonecta.dto.Requests.CalificacionUpdateRequest;
import co.edu.sena.educonecta.dto.Responses.CalificacionResponse;
import co.edu.sena.educonecta.exception.BusinessException;
import co.edu.sena.educonecta.exception.NotFoundException;
import co.edu.sena.educonecta.repository.AsignaturaRepository;
import co.edu.sena.educonecta.repository.CalificacionRepository;
import co.edu.sena.educonecta.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * RF05 / HU02. Al insertar o actualizar, el trigger trigger_actualizar_radar de PostgreSQL
 * recalcula el promedio y registra la alerta académica (RN12); por eso se usa saveAndFlush.
 */
@Service
@Transactional
public class CalificacionService {

    private final CalificacionRepository calificaciones;
    private final UsuarioRepository usuarios;
    private final AsignaturaRepository asignaturas;
    private final AccesoService acceso;

    public CalificacionService(CalificacionRepository calificaciones, UsuarioRepository usuarios,
                               AsignaturaRepository asignaturas, AccesoService acceso) {
        this.calificaciones = calificaciones;
        this.usuarios = usuarios;
        this.asignaturas = asignaturas;
        this.acceso = acceso;
    }

    public CalificacionResponse registrar(CalificacionRequest r) {
        Usuario estudiante = usuarios.findById(r.idUsuario())                                  // RN05
                .orElseThrow(() -> new NotFoundException("No existe el usuario " + r.idUsuario()));
        if (estudiante.getRol() != Rol.ESTUDIANTE) {
            throw new BusinessException("Solo se registran calificaciones a usuarios con rol ESTUDIANTE");
        }
        Asignatura asignatura = asignaturas.findById(r.idAsignatura())
                .orElseThrow(() -> new NotFoundException("No existe la asignatura " + r.idAsignatura()));
        if (asignatura.getEstado() != EstadoAsignatura.ACTIVA) {
            throw new BusinessException("La asignatura " + asignatura.getNombre() + " no está ACTIVA");
        }

        Calificacion c = new Calificacion();
        c.setUsuario(estudiante);
        c.setAsignatura(asignatura);
        c.setNota(r.nota());
        c.setTipoEvaluacion(r.tipoEvaluacion().trim());
        c.setFecha(r.fecha() != null ? r.fecha() : LocalDate.now());
        c.setObservacion(r.observacion());
        return CalificacionResponse.from(calificaciones.saveAndFlush(c));
    }

    public CalificacionResponse actualizar(Integer id, CalificacionUpdateRequest r) {
        Calificacion c = calificaciones.findById(id)
                .orElseThrow(() -> new NotFoundException("No existe la calificación " + id));
        c.setNota(r.nota());
        c.setTipoEvaluacion(r.tipoEvaluacion().trim());
        if (r.fecha() != null) {
            c.setFecha(r.fecha());
        }
        c.setObservacion(r.observacion());
        return CalificacionResponse.from(calificaciones.saveAndFlush(c));
    }

    @Transactional(readOnly = true)
    public List<CalificacionResponse> listarPorEstudiante(Integer idEstudiante) {
        acceso.verificarAccesoAEstudiante(idEstudiante);
        return calificaciones.findByUsuario_IdOrderByFechaDescIdDesc(idEstudiante).stream()
                .map(CalificacionResponse::from).toList();
    }
}
