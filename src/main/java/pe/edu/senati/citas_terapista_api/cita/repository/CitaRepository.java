package pe.edu.senati.citas_terapista_api.cita.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.senati.citas_terapista_api.cita.entity.Cita;

/** Repositorio JPA para la tabla citas. */
public interface CitaRepository extends JpaRepository<Cita, Long> {
}
