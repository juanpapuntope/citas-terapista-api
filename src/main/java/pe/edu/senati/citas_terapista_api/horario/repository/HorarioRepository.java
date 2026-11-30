package pe.edu.senati.citas_terapista_api.horario.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.senati.citas_terapista_api.horario.entity.Horario;

/** Repositorio JPA para la tabla horarios. */
public interface HorarioRepository extends JpaRepository<Horario, Long> {

    List<Horario> findByTerapistaId(Long terapistaId);
}
