package co.edu.sena.educonecta.service;

import co.edu.sena.educonecta.domain.Rol;
import co.edu.sena.educonecta.domain.Usuario;
import co.edu.sena.educonecta.dto.Requests.UsuarioRequest;
import co.edu.sena.educonecta.dto.Responses.UsuarioResponse;
import co.edu.sena.educonecta.exception.BusinessException;
import co.edu.sena.educonecta.exception.ConflictException;
import co.edu.sena.educonecta.exception.NotFoundException;
import co.edu.sena.educonecta.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** RF01 / HU01: registrar y gestionar usuarios. */
@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    public UsuarioResponse crear(UsuarioRequest r) {
        if (r.password() == null || r.password().isBlank()) {
            throw new BusinessException("La contraseña es obligatoria");
        }
        String correo = normalizar(r.correo());
        if (usuarios.existsByCorreoIgnoreCase(correo)) {                       // RN02
            throw new ConflictException("Ya existe un usuario con el correo " + correo);
        }
        Usuario u = new Usuario();
        u.setNombre(r.nombre().trim());
        u.setApellido(r.apellido().trim());
        u.setCorreo(correo);
        u.setPassword(encoder.encode(r.password()));
        u.setRol(r.rol());
        return UsuarioResponse.from(usuarios.save(u));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(Rol rol) {
        List<Usuario> lista = rol == null ? usuarios.findAll() : usuarios.findByRol(rol);
        return lista.stream().map(UsuarioResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Integer id) {
        return UsuarioResponse.from(buscar(id));
    }

    public UsuarioResponse actualizar(Integer id, UsuarioRequest r) {
        Usuario u = buscar(id);
        String correo = normalizar(r.correo());
        if (!correo.equalsIgnoreCase(u.getCorreo()) && usuarios.existsByCorreoIgnoreCase(correo)) {
            throw new ConflictException("Ya existe un usuario con el correo " + correo);
        }
        u.setNombre(r.nombre().trim());
        u.setApellido(r.apellido().trim());
        u.setCorreo(correo);
        u.setRol(r.rol());
        if (r.password() != null && !r.password().isBlank()) {
            u.setPassword(encoder.encode(r.password()));
        }
        return UsuarioResponse.from(usuarios.save(u));
    }

    /** Vincula un acudiente con un estudiante a su cargo (permite a HU05 saber qué citaciones ve). */
    public void vincularAcudiente(Integer idAcudiente, Integer idEstudiante) {
        Usuario acudiente = buscar(idAcudiente);
        Usuario estudiante = buscar(idEstudiante);
        if (acudiente.getRol() != Rol.ACUDIENTE) {
            throw new BusinessException("El usuario " + idAcudiente + " no tiene rol ACUDIENTE");
        }
        if (estudiante.getRol() != Rol.ESTUDIANTE) {
            throw new BusinessException("El usuario " + idEstudiante + " no tiene rol ESTUDIANTE");
        }
        acudiente.getEstudiantes().add(estudiante);
    }

    private Usuario buscar(Integer id) {
        return usuarios.findById(id).orElseThrow(() -> new NotFoundException("No existe el usuario " + id));
    }

    private static String normalizar(String correo) {
        return correo.trim().toLowerCase();
    }
}
