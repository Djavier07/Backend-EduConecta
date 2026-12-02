package co.edu.sena.educonecta.service;

import co.edu.sena.educonecta.domain.Citacion;
import co.edu.sena.educonecta.domain.EstadoCitacion;
import co.edu.sena.educonecta.domain.Rol;
import co.edu.sena.educonecta.domain.Usuario;
import co.edu.sena.educonecta.dto.Requests.CambioEstadoRequest;
import co.edu.sena.educonecta.dto.Requests.CitacionRequest;
import co.edu.sena.educonecta.dto.Responses.CitacionResponse;
import co.edu.sena.educonecta.exception.BusinessException;
import co.edu.sena.educonecta.exception.NotFoundException;
import co.edu.sena.educonecta.repository.CitacionRepository;
import co.edu.sena.educonecta.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** RF08 / HU05. La citación queda asociada al estudiante; su acudiente la consulta a través del vínculo. */
@Service
@Transactional
public class CitacionService {

    private final CitacionRepository citaciones;
    private final UsuarioRepository usuarios;
    private final AccesoService acceso;

    public CitacionService(CitacionRepository citaciones, UsuarioRepository usuarios, AccesoService acceso) {
        this.citaciones = citaciones;
        this.usuarios = usuarios;
        this.acceso = acceso;
    }

    public CitacionResponse crear(CitacionRequest r) {
        Usuario estudiante = usuarios.findById(r.idUsuario())
                .orElseThrow(() -> new NotFoundException("No existe el usuario " + r.idUsuario()));
        if (estudiante.getRol() != Rol.ESTUDIANTE) {
            throw new BusinessException("La citación se asocia a un usuario con rol ESTUDIANTE");
        }
        Citacion c = new Citacion();
        c.setUsuario(estudiante);
        c.setFecha(r.fecha());
        c.setHora(r.hora());
        c.setMotivo(r.motivo().trim());
        c.setObservacion(r.observacion());
        c.setEstado(EstadoCitacion.PENDIENTE);
        return CitacionResponse.from(citaciones.save(c));
    }

    @Transactional(readOnly = true)
    public List<CitacionResponse> listarPorEstudiante(Integer idEstudiante) {
        acceso.verificarAccesoAEstudiante(idEstudiante);
        return citaciones.findByUsuario_IdOrderByFechaDescHoraDesc(idEstudiante).stream()
                .map(CitacionResponse::from).toList();
    }

    public CitacionResponse cambiarEstado(Integer id, CambioEstadoRequest r) {
        Citacion c = citaciones.findById(id)
                .orElseThrow(() -> new NotFoundException("No existe la citación " + id));
        c.setEstado(EnumParser.parse(EstadoCitacion.class, r.estado()));          // RN07
        return CitacionResponse.from(citaciones.save(c));
    }
}
