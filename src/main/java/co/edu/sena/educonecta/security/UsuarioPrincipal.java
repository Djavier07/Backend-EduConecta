package co.edu.sena.educonecta.security;

import co.edu.sena.educonecta.domain.Rol;
import co.edu.sena.educonecta.domain.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/** Usuario autenticado: lleva el id y el rol para evitar consultas extra en cada petición. */
public class UsuarioPrincipal implements UserDetails {

    private final Integer id;
    private final String correo;
    private final String password;
    private final Rol rol;

    public UsuarioPrincipal(Usuario u) {
        this.id = u.getId();
        this.correo = u.getCorreo();
        this.password = u.getPassword();
        this.rol = u.getRol();
    }

    /** Usuario de la petición actual. */
    public static UsuarioPrincipal actual() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return (UsuarioPrincipal) principal;
    }

    public Integer getId() {
        return id;
    }

    public Rol getRol() {
        return rol;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return correo;
    }
}
