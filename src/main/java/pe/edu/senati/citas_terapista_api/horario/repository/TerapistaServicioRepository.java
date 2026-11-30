package pe.edu.senati.citas_terapista_api.horario.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.senati.citas_terapista_api.horario.entity.TerapistaServicio;

/** Repositorio JPA para la tabla terapista_servicios. */
public interface TerapistaServicioRepository extends JpaRepository<TerapistaServicio, Long> {

    List<TerapistaServicio> findByTerapistaId(Long terapistaId);
}
