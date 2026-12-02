package co.edu.sena.educonecta.repository;

import co.edu.sena.educonecta.domain.Calificacion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CalificacionRepository extends JpaRepository<Calificacion, Integer> {

    @EntityGraph(attributePaths = {"usuario", "asignatura"})
    List<Calificacion> findByUsuario_IdOrderByFechaDescIdDesc(Integer idUsuario);
}
