package pe.edu.senati.citas_terapista_api.usuario.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.senati.citas_terapista_api.usuario.entity.Usuario;

/** Repositorio JPA para la tabla usuarios. */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);
}
