package co.edu.sena.educonecta.repository;

import co.edu.sena.educonecta.domain.Matricula;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MatriculaRepository extends JpaRepository<Matricula, Integer> {

    /** RN03: no repetir la combinación usuario-curso. */
    boolean existsByUsuario_IdAndCurso_Id(Integer idUsuario, Integer idCurso);

    @EntityGraph(attributePaths = {"usuario", "curso"})
    List<Matricula> findByCurso_Id(Integer idCurso);
}
