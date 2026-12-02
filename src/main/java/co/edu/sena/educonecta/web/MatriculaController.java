package co.edu.sena.educonecta.web;

import co.edu.sena.educonecta.dto.Requests.CambioEstadoRequest;
import co.edu.sena.educonecta.dto.Requests.MatriculaRequest;
import co.edu.sena.educonecta.dto.Responses.MatriculaResponse;
import co.edu.sena.educonecta.service.GestionAcademicaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** RF03 */
@RestController
@RequestMapping("/api/matriculas")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class MatriculaController {

    private final GestionAcademicaService gestion;

    public MatriculaController(GestionAcademicaService gestion) {
        this.gestion = gestion;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MatriculaResponse matricular(@Valid @RequestBody MatriculaRequest request) {
        return gestion.matricular(request);
    }

    @PatchMapping("/{id}/estado")
    public MatriculaResponse cambiarEstado(@PathVariable Integer id, @Valid @RequestBody CambioEstadoRequest request) {
        return gestion.cambiarEstadoMatricula(id, request);
    }
}
