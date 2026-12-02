package co.edu.sena.educonecta.web;

import co.edu.sena.educonecta.dto.Requests.CambioEstadoRequest;
import co.edu.sena.educonecta.dto.Responses.AlertaResponse;
import co.edu.sena.educonecta.service.AlertaService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** HU04: el profesor da seguimiento a las alertas generadas por el Radar. */
@RestController
@RequestMapping("/api/alertas")
@PreAuthorize("hasRole('PROFESOR')")
public class AlertaController {

    private final AlertaService alertas;

    public AlertaController(AlertaService alertas) {
        this.alertas = alertas;
    }

    @PatchMapping("/{id}/estado")
    public AlertaResponse cambiarEstado(@PathVariable Integer id, @Valid @RequestBody CambioEstadoRequest request) {
        return alertas.cambiarEstado(id, request);
    }
}
