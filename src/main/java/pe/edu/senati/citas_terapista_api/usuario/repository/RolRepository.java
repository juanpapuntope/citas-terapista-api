package pe.edu.senati.citas_terapista_api.usuario.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.senati.citas_terapista_api.usuario.entity.Rol;

/** Repositorio JPA para la tabla roles. */
public interface RolRepository extends JpaRepository<Rol, Long> {
}
