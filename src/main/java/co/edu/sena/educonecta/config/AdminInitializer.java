package co.edu.sena.educonecta.config;

import co.edu.sena.educonecta.domain.Rol;
import co.edu.sena.educonecta.domain.Usuario;
import co.edu.sena.educonecta.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Crea el primer ADMINISTRADOR si la base de datos no tiene ninguno (HU01 necesita un admin para empezar). */
@Component
public class AdminInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final String correo;
    private final String password;

    public AdminInitializer(UsuarioRepository usuarios, PasswordEncoder encoder,
                            @Value("${educonecta.admin.correo}") String correo,
                            @Value("${educonecta.admin.password}") String password) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.correo = correo;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (usuarios.existsByRol(Rol.ADMINISTRADOR)) {
            return;
        }
        Usuario admin = new Usuario();
        admin.setNombre("Administrador");
        admin.setApellido("EduConecta");
        admin.setCorreo(correo);
        admin.setPassword(encoder.encode(password));
        admin.setRol(Rol.ADMINISTRADOR);
        usuarios.save(admin);
        log.info("Administrador inicial creado: {} (cambia la contraseña por defecto)", correo);
    }
}
