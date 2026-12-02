package co.edu.sena.educonecta.web;

import co.edu.sena.educonecta.dto.Responses.UsuarioResponse;
import co.edu.sena.educonecta.security.UsuarioPrincipal;
import co.edu.sena.educonecta.service.UsuarioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioService usuarios;

    public AuthController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    /** Devuelve el usuario autenticado (sirve para comprobar credenciales y rol). */
    @GetMapping("/me")
    public UsuarioResponse me() {
        return usuarios.obtener(UsuarioPrincipal.actual().getId());
    }
}
