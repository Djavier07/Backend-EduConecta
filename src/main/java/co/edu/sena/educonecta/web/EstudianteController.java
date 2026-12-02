package co.edu.sena.educonecta.web;

import co.edu.sena.educonecta.dto.Responses.AlertaResponse;
import co.edu.sena.educonecta.dto.Responses.CalificacionResponse;
import co.edu.sena.educonecta.dto.Responses.CitacionResponse;
import co.edu.sena.educonecta.dto.Responses.RadarResponse;
import co.edu.sena.educonecta.service.AlertaService;
import co.edu.sena.educonecta.service.CalificacionService;
import co.edu.sena.educonecta.service.CitacionService;
import co.edu.sena.educonecta.service.RadarService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Consultas sobre un estudiante. Pueden verlas el propio estudiante, su acudiente vinculado y los
 * profesores; el control está en AccesoService (devuelve 403 en otro caso).
 */
@RestController
@RequestMapping("/api/estudiantes/{idEstudiante}")
public class EstudianteController {

    private final CalificacionService calificaciones;
    private final RadarService radar;
    private final AlertaService alertas;
    private final CitacionService citaciones;

    public EstudianteController(CalificacionService calificaciones, RadarService radar,
                                AlertaService alertas, CitacionService citaciones) {
        this.calificaciones = calificaciones;
        this.radar = radar;
        this.alertas = alertas;
        this.citaciones = citaciones;
    }

    @GetMapping("/calificaciones")
    public List<CalificacionResponse> calificaciones(@PathVariable Integer idEstudiante) {
        return calificaciones.listarPorEstudiante(idEstudiante);
    }

    @GetMapping("/radar")
    public RadarResponse radar(@PathVariable Integer idEstudiante) {
        return radar.consultar(idEstudiante);
    }

    @GetMapping("/alertas")
    public List<AlertaResponse> alertas(@PathVariable Integer idEstudiante) {
        return alertas.listarPorEstudiante(idEstudiante);
    }

    @GetMapping("/citaciones")
    public List<CitacionResponse> citaciones(@PathVariable Integer idEstudiante) {
        return citaciones.listarPorEstudiante(idEstudiante);
    }
}
