package co.edu.sena.educonecta.web;

import co.edu.sena.educonecta.domain.Rol;
import co.edu.sena.educonecta.dto.Requests.UsuarioRequest;
import co.edu.sena.educonecta.dto.Responses.UsuarioResponse;
import co.edu.sena.educonecta.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** RF01 / HU01: solo el ADMINISTRADOR gestiona usuarios. */
@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class UsuarioController {

    private final UsuarioService usuarios;

    public UsuarioController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse crear(@Valid @RequestBody UsuarioRequest request) {
        return usuarios.crear(request);
    }

    @GetMapping
    public List<UsuarioResponse> listar(@RequestParam(required = false) Rol rol) {
        return usuarios.listar(rol);
    }

    @GetMapping("/{id}")
    public UsuarioResponse obtener(@PathVariable Integer id) {
        return usuarios.obtener(id);
    }

    @PutMapping("/{id}")
    public UsuarioResponse actualizar(@PathVariable Integer id, @Valid @RequestBody UsuarioRequest request) {
        return usuarios.actualizar(id, request);
    }

    /** Vincula un acudiente con un estudiante a su cargo. */
    @PostMapping("/{idAcudiente}/estudiantes/{idEstudiante}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void vincular(@PathVariable Integer idAcudiente, @PathVariable Integer idEstudiante) {
        usuarios.vincularAcudiente(idAcudiente, idEstudiante);
    }
}
