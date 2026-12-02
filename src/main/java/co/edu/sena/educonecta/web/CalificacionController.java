package co.edu.sena.educonecta.web;

import co.edu.sena.educonecta.dto.Requests.CalificacionRequest;
import co.edu.sena.educonecta.dto.Requests.CalificacionUpdateRequest;
import co.edu.sena.educonecta.dto.Responses.CalificacionResponse;
import co.edu.sena.educonecta.service.CalificacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** RF05 / HU02: solo el PROFESOR registra calificaciones. Las consultas están en /api/estudiantes/{id}. */
@RestController
@RequestMapping("/api/calificaciones")
@PreAuthorize("hasRole('PROFESOR')")
public class CalificacionController {

    private final CalificacionService calificaciones;

    public CalificacionController(CalificacionService calificaciones) {
        this.calificaciones = calificaciones;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CalificacionResponse registrar(@Valid @RequestBody CalificacionRequest request) {
        return calificaciones.registrar(request);
    }

    @PutMapping("/{id}")
    public CalificacionResponse actualizar(@PathVariable Integer id,
                                           @Valid @RequestBody CalificacionUpdateRequest request) {
        return calificaciones.actualizar(id, request);
    }
}
