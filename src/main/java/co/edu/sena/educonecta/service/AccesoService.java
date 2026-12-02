package co.edu.sena.educonecta.service;

import co.edu.sena.educonecta.domain.Rol;
import co.edu.sena.educonecta.exception.NotFoundException;
import co.edu.sena.educonecta.repository.UsuarioRepository;
import co.edu.sena.educonecta.security.UsuarioPrincipal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

/**
 * Quién puede ver los datos académicos de un estudiante:
 * el propio estudiante, un acudiente vinculado a él, o un profesor.
 */
@Service
public class AccesoService {

    private final UsuarioRepository usuarios;

    public AccesoService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    public void verificarAccesoAEstudiante(Integer idEstudiante) {
        UsuarioPrincipal actual = UsuarioPrincipal.actual();
        if (!usuarios.existsById(idEstudiante)) {
            throw new NotFoundException("No existe el usuario " + idEstudiante);
        }
        boolean permitido = switch (actual.getRol()) {
            case PROFESOR -> true;
            case ESTUDIANTE -> actual.getId().equals(idEstudiante);
            case ACUDIENTE -> usuarios.acudienteTieneEstudiante(actual.getId(), idEstudiante);
            case ADMINISTRADOR -> false;
        };
        if (!permitido) {
            throw new AccessDeniedException("Sin acceso a la información de este estudiante");
        }
    }

    public boolean esProfesor() {
        return UsuarioPrincipal.actual().getRol() == Rol.PROFESOR;
    }
}
