package co.edu.sena.educonecta.repository;

import co.edu.sena.educonecta.domain.AlertaAcademica;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertaAcademicaRepository extends JpaRepository<AlertaAcademica, Integer> {

    @EntityGraph(attributePaths = "usuario")
    List<AlertaAcademica> findByUsuario_IdOrderByFechaGeneradoDescIdDesc(Integer idUsuario);
}
