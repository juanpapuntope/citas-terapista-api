package pe.edu.senati.citas_terapista_api.cita.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.edu.senati.citas_terapista_api.cita.entity.Cita;

/** Repositorio JPA para la tabla citas. */
public interface CitaRepository extends JpaRepository<Cita, Long> {

    List<Cita> findByTerapistaIdAndHoraProgramadaBetweenOrderByHoraProgramadaAsc(
            Long terapistaId, LocalDateTime desde, LocalDateTime hasta);

    List<Cita> findTop10ByTerapistaIdAndEstadoAndHoraProgramadaGreaterThanEqualOrderByHoraProgramadaAsc(
            Long terapistaId, String estado, LocalDateTime desde);

    List<Cita> findByTerapistaIdAndHoraProgramadaGreaterThanEqualAndHoraProgramadaLessThan(
            Long terapistaId, LocalDateTime inicioMes, LocalDateTime finMes);

    List<Cita> findByTerapistaIdAndEstadoAndValoracionIsNotNullOrderByHoraProgramadaDesc(
            Long terapistaId, String estado);
}