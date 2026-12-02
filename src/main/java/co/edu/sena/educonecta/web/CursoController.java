package co.edu.sena.educonecta.web;

import co.edu.sena.educonecta.dto.Requests.CursoAsignaturaRequest;
import co.edu.sena.educonecta.dto.Requests.CursoRequest;
import co.edu.sena.educonecta.dto.Responses.CursoAsignaturaResponse;
import co.edu.sena.educonecta.dto.Responses.CursoResponse;
import co.edu.sena.educonecta.dto.Responses.MatriculaResponse;
import co.edu.sena.educonecta.service.GestionAcademicaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** RF02 y RF04 (relación curso-asignatura). */
@RestController
@RequestMapping("/api/cursos")
public class CursoController {

    private final GestionAcademicaService gestion;

    public CursoController(GestionAcademicaService gestion) {
        this.gestion = gestion;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public CursoResponse crear(@Valid @RequestBody CursoRequest request) {
        return gestion.crearCurso(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public CursoResponse actualizar(@PathVariable Integer id, @Valid @RequestBody CursoRequest request) {
        return gestion.actualizarCurso(id, request);
    }

    @GetMapping
    public List<CursoResponse> listar() {
        return gestion.listarCursos();
    }

    @GetMapping("/{id}")
    public CursoResponse obtener(@PathVariable Integer id) {
        return gestion.obtenerCurso(id);
    }

    @PostMapping("/{id}/asignaturas")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public CursoAsignaturaResponse asociarAsignatura(@PathVariable Integer id,
                                                     @Valid @RequestBody CursoAsignaturaRequest request) {
        return gestion.asociarAsignatura(id, request);
    }

    @GetMapping("/{id}/asignaturas")
    public List<CursoAsignaturaResponse> asignaturas(@PathVariable Integer id) {
        return gestion.listarAsignaturasDeCurso(id);
    }

    @GetMapping("/{id}/matriculas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PROFESOR')")
    public List<MatriculaResponse> matriculas(@PathVariable Integer id) {
        return gestion.listarMatriculas(id);
    }
}
