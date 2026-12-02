package co.edu.sena.educonecta.service;

import co.edu.sena.educonecta.domain.Comunicacion;
import co.edu.sena.educonecta.domain.Curso;
import co.edu.sena.educonecta.domain.Usuario;
import co.edu.sena.educonecta.dto.Requests.ComunicacionRequest;
import co.edu.sena.educonecta.dto.Responses.ComunicacionResponse;
import co.edu.sena.educonecta.exception.BusinessException;
import co.edu.sena.educonecta.exception.NotFoundException;
import co.edu.sena.educonecta.repository.ComunicacionRepository;
import co.edu.sena.educonecta.repository.CursoRepository;
import co.edu.sena.educonecta.repository.UsuarioRepository;
import co.edu.sena.educonecta.security.UsuarioPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * RF09. Solo registra la comunicación. El envío de notificaciones externas (correo, SMS, WhatsApp)
 * NO se hace aquí ni en PostgreSQL (RN13): es una responsabilidad futura del backend, que podrá
 * consultar las comunicaciones en estado ENVIADA y decidir el canal.
 */
@Service
@Transactional
public class ComunicacionService {

    private final ComunicacionRepository comunicaciones;
    private final UsuarioRepository usuarios;
    private final CursoRepository cursos;

    public ComunicacionService(ComunicacionRepository comunicaciones, UsuarioRepository usuarios,
                               CursoRepository cursos) {
        this.comunicaciones = comunicaciones;
        this.usuarios = usuarios;
        this.cursos = cursos;
    }

    public ComunicacionResponse enviar(ComunicacionRequest r) {
        Integer idRemitente = UsuarioPrincipal.actual().getId();
        if (idRemitente.equals(r.idDestinatario())) {
            throw new BusinessException("No puedes enviarte una comunicación a ti mismo");
        }
        Usuario remitente = usuarios.getReferenceById(idRemitente);
        Usuario destinatario = usuarios.findById(r.idDestinatario())
                .orElseThrow(() -> new NotFoundException("No existe el usuario " + r.idDestinatario()));
        Curso curso = cursos.findById(r.idCurso())
                .orElseThrow(() -> new NotFoundException("No existe el curso " + r.idCurso()));

        Comunicacion c = new Comunicacion();
        c.setRemitente(remitente);
        c.setDestinatario(destinatario);
        c.setCurso(curso);
        c.setAsunto(r.asunto().trim());
        c.setMensaje(r.mensaje());
        return ComunicacionResponse.from(comunicaciones.save(c));
    }

    @Transactional(readOnly = true)
    public List<ComunicacionResponse> recibidas() {
        return comunicaciones.findByDestinatario_IdOrderByFechaEnvioDesc(UsuarioPrincipal.actual().getId())
                .stream().map(ComunicacionResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ComunicacionResponse> enviadas() {
        return comunicaciones.findByRemitente_IdOrderByFechaEnvioDesc(UsuarioPrincipal.actual().getId())
                .stream().map(ComunicacionResponse::from).toList();
    }
}
