package co.edu.sena.educonecta.web;

import co.edu.sena.educonecta.dto.Requests.CambioEstadoRequest;
import co.edu.sena.educonecta.dto.Requests.CitacionRequest;
import co.edu.sena.educonecta.dto.Responses.CitacionResponse;
import co.edu.sena.educonecta.service.CitacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** RF08: el profesor crea y gestiona citaciones. Se consultan en /api/estudiantes/{id}/citaciones. */
@RestController
@RequestMapping("/api/citaciones")
@PreAuthorize("hasRole('PROFESOR')")
public class CitacionController {

    private final CitacionService citaciones;

    public CitacionController(CitacionService citaciones) {
        this.citaciones = citaciones;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CitacionResponse crear(@Valid @RequestBody CitacionRequest request) {
        return citaciones.crear(request);
    }

    @PatchMapping("/{id}/estado")
    public CitacionResponse cambiarEstado(@PathVariable Integer id, @Valid @RequestBody CambioEstadoRequest request) {
        return citaciones.cambiarEstado(id, request);
    }
}
