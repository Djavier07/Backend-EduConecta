package co.edu.sena.educonecta.repository;

import co.edu.sena.educonecta.domain.Comunicacion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComunicacionRepository extends JpaRepository<Comunicacion, Integer> {

    @EntityGraph(attributePaths = {"remitente", "destinatario", "curso"})
    List<Comunicacion> findByDestinatario_IdOrderByFechaEnvioDesc(Integer idDestinatario);

    @EntityGraph(attributePaths = {"remitente", "destinatario", "curso"})
    List<Comunicacion> findByRemitente_IdOrderByFechaEnvioDesc(Integer idRemitente);
}
