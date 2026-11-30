package pe.edu.senati.citas_terapista_api.terapista.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.senati.citas_terapista_api.terapista.entity.Terapista;

/** Repositorio JPA para la tabla terapistas. */
public interface TerapistaRepository extends JpaRepository<Terapista, Long> {

    Optional<Terapista> findByUsuarioId(Long usuarioId);
}
