package co.edu.sena.educonecta.repository;

import co.edu.sena.educonecta.domain.Curso;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CursoRepository extends JpaRepository<Curso, Integer> {
}
