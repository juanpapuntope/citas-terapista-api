package pe.edu.senati.citas_terapista_api.cliente.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.senati.citas_terapista_api.cliente.entity.Cliente;

/** Repositorio JPA para la tabla clientes. */
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}
