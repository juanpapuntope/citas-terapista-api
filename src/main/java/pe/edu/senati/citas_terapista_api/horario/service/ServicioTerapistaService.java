package pe.edu.senati.citas_terapista_api.horario.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_terapista_api.horario.dto.ServicioTerapistaResponse;
import pe.edu.senati.citas_terapista_api.horario.entity.TerapistaServicio;
import pe.edu.senati.citas_terapista_api.horario.repository.TerapistaServicioRepository;
import pe.edu.senati.citas_terapista_api.servicio.entity.Servicio;
import pe.edu.senati.citas_terapista_api.terapista.repository.TerapistaRepository;

/** Reglas de negocio para consultar los servicios asignados a una terapista. */
@Service
public class ServicioTerapistaService {

    private final TerapistaServicioRepository terapistaServicios;
    private final TerapistaRepository terapistas;

    public ServicioTerapistaService(
            TerapistaServicioRepository terapistaServicios,
            TerapistaRepository terapistas) {
        this.terapistaServicios = terapistaServicios;
        this.terapistas = terapistas;
    }

    /** Devuelve los servicios que atiende la terapista o lanza 404 si no existe. */
    public List<ServicioTerapistaResponse> listarPorTerapista(Long terapistaId) {
        if (!terapistas.existsById(terapistaId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Terapista no encontrada");
        }

        return terapistaServicios.findByTerapistaId(terapistaId).stream()
                .map(TerapistaServicio::getServicio)
                .map(this::toResponse)
                .toList();
    }

    private ServicioTerapistaResponse toResponse(Servicio servicio) {
        return new ServicioTerapistaResponse(
                servicio.getId(),
                servicio.getTitulo(),
                servicio.getDuracion(),
                servicio.getCosto());
    }
}
