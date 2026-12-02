package co.edu.sena.educonecta.repository;

import co.edu.sena.educonecta.domain.Rol;
import co.edu.sena.educonecta.domain.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByRol(Rol rol);

    List<Usuario> findByRol(Rol rol);

    @Query("select count(u) > 0 from Usuario u join u.estudiantes e "
            + "where u.id = :idAcudiente and e.id = :idEstudiante")
    boolean acudienteTieneEstudiante(@Param("idAcudiente") Integer idAcudiente,
                                     @Param("idEstudiante") Integer idEstudiante);
}
