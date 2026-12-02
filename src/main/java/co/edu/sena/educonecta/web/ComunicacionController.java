package co.edu.sena.educonecta.web;

import co.edu.sena.educonecta.dto.Requests.ComunicacionRequest;
import co.edu.sena.educonecta.dto.Responses.ComunicacionResponse;
import co.edu.sena.educonecta.service.ComunicacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** RF09: profesores y administradores registran comunicaciones; todos consultan las que recibieron. */
@RestController
@RequestMapping("/api/comunicaciones")
public class ComunicacionController {

    private final ComunicacionService comunicaciones;

    public ComunicacionController(ComunicacionService comunicaciones) {
        this.comunicaciones = comunicaciones;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PROFESOR', 'ADMINISTRADOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public ComunicacionResponse enviar(@Valid @RequestBody ComunicacionRequest request) {
        return comunicaciones.enviar(request);
    }

    @GetMapping("/recibidas")
    public List<ComunicacionResponse> recibidas() {
        return comunicaciones.recibidas();
    }

    @GetMapping("/enviadas")
    @PreAuthorize("hasAnyRole('PROFESOR', 'ADMINISTRADOR')")
    public List<ComunicacionResponse> enviadas() {
        return comunicaciones.enviadas();
    }
}
