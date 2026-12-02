package co.edu.sena.educonecta.service;

import co.edu.sena.educonecta.domain.Calificacion;
import co.edu.sena.educonecta.domain.NivelAlerta;
import co.edu.sena.educonecta.domain.Usuario;
import co.edu.sena.educonecta.dto.Responses.MateriaPromedio;
import co.edu.sena.educonecta.dto.Responses.RadarResponse;
import co.edu.sena.educonecta.exception.NotFoundException;
import co.edu.sena.educonecta.repository.CalificacionRepository;
import co.edu.sena.educonecta.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** HU03: el estudiante (o su acudiente / profesor) consulta el Radar Académico. */
@Service
@Transactional(readOnly = true)
public class RadarService {

    private final UsuarioRepository usuarios;
    private final CalificacionRepository calificaciones;
    private final AccesoService acceso;

    public RadarService(UsuarioRepository usuarios, CalificacionRepository calificaciones, AccesoService acceso) {
        this.usuarios = usuarios;
        this.calificaciones = calificaciones;
        this.acceso = acceso;
    }

    public RadarResponse consultar(Integer idEstudiante) {
        acceso.verificarAccesoAEstudiante(idEstudiante);
        Usuario estudiante = usuarios.findById(idEstudiante)
                .orElseThrow(() -> new NotFoundException("No existe el usuario " + idEstudiante));

        List<Calificacion> notas = calificaciones.findByUsuario_IdOrderByFechaDescIdDesc(idEstudiante);
        if (notas.isEmpty()) {
            return new RadarResponse(idEstudiante, estudiante.nombreCompleto(), null, null, 0, List.of(),
                    "El estudiante aún no tiene calificaciones registradas");
        }

        BigDecimal promedio = RadarCalculator.promedio(notas.stream().map(Calificacion::getNota).toList());
        NivelAlerta nivel = RadarCalculator.clasificar(promedio);

        Map<String, List<BigDecimal>> porMateria = new LinkedHashMap<>();
        for (Calificacion c : notas) {
            porMateria.computeIfAbsent(c.getAsignatura().getNombre(), k -> new ArrayList<>()).add(c.getNota());
        }
        List<MateriaPromedio> atencion = new ArrayList<>();
        porMateria.forEach((materia, lista) -> {
            BigDecimal prom = RadarCalculator.promedio(lista);
            if (RadarCalculator.requiereAtencion(prom)) {
                atencion.add(new MateriaPromedio(materia, RadarCalculator.redondear(prom)));
            }
        });
        atencion.sort((a, b) -> a.promedio().compareTo(b.promedio()));

        return new RadarResponse(idEstudiante, estudiante.nombreCompleto(), RadarCalculator.redondear(promedio),
                nivel, notas.size(), atencion, null);
    }
}
