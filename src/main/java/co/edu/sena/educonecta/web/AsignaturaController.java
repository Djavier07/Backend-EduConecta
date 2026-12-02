package co.edu.sena.educonecta.web;

import co.edu.sena.educonecta.dto.Requests.AsignaturaRequest;
import co.edu.sena.educonecta.dto.Responses.AsignaturaResponse;
import co.edu.sena.educonecta.service.GestionAcademicaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** RF04 */
@RestController
@RequestMapping("/api/asignaturas")
public class AsignaturaController {

    private final GestionAcademicaService gestion;

    public AsignaturaController(GestionAcademicaService gestion) {
        this.gestion = gestion;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public AsignaturaResponse crear(@Valid @RequestBody AsignaturaRequest request) {
        return gestion.crearAsignatura(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public AsignaturaResponse actualizar(@PathVariable Integer id, @Valid @RequestBody AsignaturaRequest request) {
        return gestion.actualizarAsignatura(id, request);
    }

    @GetMapping
    public List<AsignaturaResponse> listar() {
        return gestion.listarAsignaturas();
    }
}
