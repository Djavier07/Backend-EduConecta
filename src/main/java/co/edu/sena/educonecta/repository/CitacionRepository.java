package co.edu.sena.educonecta.repository;

import co.edu.sena.educonecta.domain.Citacion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CitacionRepository extends JpaRepository<Citacion, Integer> {

    @EntityGraph(attributePaths = "usuario")
    List<Citacion> findByUsuario_IdOrderByFechaDescHoraDesc(Integer idUsuario);
}
