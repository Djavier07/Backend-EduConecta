package co.edu.sena.educonecta.repository;

import co.edu.sena.educonecta.domain.CursoAsignatura;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CursoAsignaturaRepository extends JpaRepository<CursoAsignatura, Integer> {

    /** RN04: no repetir curso-asignatura-periodo-año. */
    boolean existsByCurso_IdAndAsignatura_IdAndPeriodoAndYear(Integer idCurso, Integer idAsignatura,
                                                              String periodo, Integer year);

    @EntityGraph(attributePaths = {"curso", "asignatura"})
    List<CursoAsignatura> findByCurso_Id(Integer idCurso);
}
