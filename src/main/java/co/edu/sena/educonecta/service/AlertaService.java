package co.edu.sena.educonecta.service;

import co.edu.sena.educonecta.domain.AlertaAcademica;
import co.edu.sena.educonecta.domain.EstadoAlerta;
import co.edu.sena.educonecta.dto.Requests.CambioEstadoRequest;
import co.edu.sena.educonecta.dto.Responses.AlertaResponse;
import co.edu.sena.educonecta.exception.BusinessException;
import co.edu.sena.educonecta.exception.NotFoundException;
import co.edu.sena.educonecta.repository.AlertaAcademicaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * HU04. Las alertas las genera el trigger del Radar; aquí solo se consultan y el profesor
 * las marca como atendidas o cerradas. El envío de notificaciones externas queda para el backend (RN13).
 */
@Service
@Transactional
public class AlertaService {

    private final AlertaAcademicaRepository alertas;
    private final AccesoService acceso;

    public AlertaService(AlertaAcademicaRepository alertas, AccesoService acceso) {
        this.alertas = alertas;
        this.acceso = acceso;
    }

    @Transactional(readOnly = true)
    public List<AlertaResponse> listarPorEstudiante(Integer idEstudiante) {
        acceso.verificarAccesoAEstudiante(idEstudiante);
        return alertas.findByUsuario_IdOrderByFechaGeneradoDescIdDesc(idEstudiante).stream()
                .map(AlertaResponse::from).toList();
    }

    public AlertaResponse cambiarEstado(Integer idAlerta, CambioEstadoRequest r) {
        AlertaAcademica a = alertas.findById(idAlerta)
                .orElseThrow(() -> new NotFoundException("No existe la alerta " + idAlerta));
        EstadoAlerta nuevo = EnumParser.parse(EstadoAlerta.class, r.estado());
        if (nuevo == EstadoAlerta.PENDIENTE) {
            throw new BusinessException("Una alerta solo puede pasar a ATENDIDA o CERRADA");
        }
        a.setEstado(nuevo);
        return AlertaResponse.from(alertas.save(a));
    }
}
