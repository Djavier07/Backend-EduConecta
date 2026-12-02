package co.edu.sena.educonecta.service;

import co.edu.sena.educonecta.domain.*;
import co.edu.sena.educonecta.dto.Requests.*;
import co.edu.sena.educonecta.dto.Responses.*;
import co.edu.sena.educonecta.exception.BusinessException;
import co.edu.sena.educonecta.exception.ConflictException;
import co.edu.sena.educonecta.exception.NotFoundException;
import co.edu.sena.educonecta.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** RF02, RF03 y RF04: cursos, asignaturas, matrículas y la relación curso-asignatura. */
@Service
@Transactional
public class GestionAcademicaService {

    private final CursoRepository cursos;
    private final AsignaturaRepository asignaturas;
    private final CursoAsignaturaRepository cursoAsignaturas;
    private final MatriculaRepository matriculas;
    private final UsuarioRepository usuarios;

    public GestionAcademicaService(CursoRepository cursos, AsignaturaRepository asignaturas,
                                   CursoAsignaturaRepository cursoAsignaturas, MatriculaRepository matriculas,
                                   UsuarioRepository usuarios) {
        this.cursos = cursos;
        this.asignaturas = asignaturas;
        this.cursoAsignaturas = cursoAsignaturas;
        this.matriculas = matriculas;
        this.usuarios = usuarios;
    }

    // ---------------------------------------------------------------- cursos (RF02)

    public CursoResponse crearCurso(CursoRequest r) {
        Curso c = new Curso();
        aplicar(c, r);
        return CursoResponse.from(cursos.save(c));
    }

    public CursoResponse actualizarCurso(Integer id, CursoRequest r) {
        Curso c = buscarCurso(id);
        aplicar(c, r);
        return CursoResponse.from(cursos.save(c));
    }

    @Transactional(readOnly = true)
    public List<CursoResponse> listarCursos() {
        return cursos.findAll().stream().map(CursoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CursoResponse obtenerCurso(Integer id) {
        return CursoResponse.from(buscarCurso(id));
    }

    private void aplicar(Curso c, CursoRequest r) {
        c.setYear(r.year());
        c.setGrado(r.grado().trim());
        c.setJornada(r.jornada().trim());
        if (r.estado() != null) {
            c.setEstado(r.estado());
        }
    }

    // ---------------------------------------------------------------- asignaturas (RF04)

    public AsignaturaResponse crearAsignatura(AsignaturaRequest r) {
        if (asignaturas.existsByNombreIgnoreCase(r.nombre().trim())) {
            throw new ConflictException("Ya existe la asignatura " + r.nombre().trim());
        }
        Asignatura a = new Asignatura();
        aplicar(a, r);
        return AsignaturaResponse.from(asignaturas.save(a));
    }

    public AsignaturaResponse actualizarAsignatura(Integer id, AsignaturaRequest r) {
        Asignatura a = buscarAsignatura(id);
        if (asignaturas.existsByNombreIgnoreCaseAndIdNot(r.nombre().trim(), id)) {
            throw new ConflictException("Ya existe la asignatura " + r.nombre().trim());
        }
        aplicar(a, r);
        return AsignaturaResponse.from(asignaturas.save(a));
    }

    @Transactional(readOnly = true)
    public List<AsignaturaResponse> listarAsignaturas() {
        return asignaturas.findAll().stream().map(AsignaturaResponse::from).toList();
    }

    private void aplicar(Asignatura a, AsignaturaRequest r) {
        a.setNombre(r.nombre().trim());
        a.setDescripcion(r.descripcion());
        if (r.estado() != null) {
            a.setEstado(r.estado());
        }
    }

    // ---------------------------------------------------------------- curso-asignatura (RF04, RN04)

    public CursoAsignaturaResponse asociarAsignatura(Integer idCurso, CursoAsignaturaRequest r) {
        Curso curso = buscarCurso(idCurso);
        Asignatura asignatura = buscarAsignatura(r.idAsignatura());
        if (cursoAsignaturas.existsByCurso_IdAndAsignatura_IdAndPeriodoAndYear(
                idCurso, r.idAsignatura(), r.periodo().trim(), r.year())) {
            throw new ConflictException("La asignatura ya está asociada al curso en ese periodo y año");
        }
        CursoAsignatura ca = new CursoAsignatura();
        ca.setCurso(curso);
        ca.setAsignatura(asignatura);
        ca.setPeriodo(r.periodo().trim());
        ca.setYear(r.year());
        return CursoAsignaturaResponse.from(cursoAsignaturas.save(ca));
    }

    @Transactional(readOnly = true)
    public List<CursoAsignaturaResponse> listarAsignaturasDeCurso(Integer idCurso) {
        buscarCurso(idCurso);
        return cursoAsignaturas.findByCurso_Id(idCurso).stream().map(CursoAsignaturaResponse::from).toList();
    }

    // ---------------------------------------------------------------- matrículas (RF03, RN03)

    public MatriculaResponse matricular(MatriculaRequest r) {
        Usuario usuario = usuarios.findById(r.idUsuario())
                .orElseThrow(() -> new NotFoundException("No existe el usuario " + r.idUsuario()));
        Curso curso = buscarCurso(r.idCurso());
        if (usuario.getRol() != Rol.ESTUDIANTE) {
            throw new BusinessException("Solo se pueden matricular usuarios con rol ESTUDIANTE");
        }
        if (curso.getEstado() != EstadoCurso.ACTIVO) {
            throw new BusinessException("El curso " + curso.getId() + " no está ACTIVO");
        }
        if (matriculas.existsByUsuario_IdAndCurso_Id(r.idUsuario(), r.idCurso())) {
            throw new ConflictException("El usuario ya está matriculado en ese curso");
        }
        Matricula m = new Matricula();
        m.setUsuario(usuario);
        m.setCurso(curso);
        return MatriculaResponse.from(matriculas.save(m));
    }

    public MatriculaResponse cambiarEstadoMatricula(Integer id, CambioEstadoRequest r) {
        Matricula m = matriculas.findById(id)
                .orElseThrow(() -> new NotFoundException("No existe la matrícula " + id));
        m.setEstado(EnumParser.parse(EstadoMatricula.class, r.estado()));
        return MatriculaResponse.from(matriculas.save(m));
    }

    @Transactional(readOnly = true)
    public List<MatriculaResponse> listarMatriculas(Integer idCurso) {
        buscarCurso(idCurso);
        return matriculas.findByCurso_Id(idCurso).stream().map(MatriculaResponse::from).toList();
    }

    // ---------------------------------------------------------------- helpers

    private Curso buscarCurso(Integer id) {
        return cursos.findById(id).orElseThrow(() -> new NotFoundException("No existe el curso " + id));
    }

    private Asignatura buscarAsignatura(Integer id) {
        return asignaturas.findById(id).orElseThrow(() -> new NotFoundException("No existe la asignatura " + id));
    }
}
