package pe.edu.senati.citas_terapista_api.servicio.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.senati.citas_terapista_api.servicio.entity.Servicio;

/** Repositorio JPA para la tabla servicios. */
public interface ServicioRepository extends JpaRepository<Servicio, Long> {
}
