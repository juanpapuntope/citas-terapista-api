package pe.edu.senati.citas_terapista_api.terapista.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_terapista_api.terapista.dto.TerapistaResponse;
import pe.edu.senati.citas_terapista_api.terapista.dto.TerapistaUpdateRequest;
import pe.edu.senati.citas_terapista_api.terapista.entity.Terapista;
import pe.edu.senati.citas_terapista_api.terapista.repository.TerapistaRepository;

/** Reglas de negocio para consulta y actualización del perfil de terapista. */
@Service
public class TerapistaService {

    private final TerapistaRepository terapistas;

    public TerapistaService(TerapistaRepository terapistas) {
        this.terapistas = terapistas;
    }

    /** Obtiene el perfil de la terapista por id o lanza 404 si no existe. */
    public TerapistaResponse obtenerPorId(Long id) {
        return toResponse(buscarTerapista(id));
    }

    /** Actualiza únicamente nombres, apellidos y teléfono de la terapista. */
    @Transactional
    public TerapistaResponse actualizarPerfil(Long id, TerapistaUpdateRequest request) {
        Terapista terapista = buscarTerapista(id);
        terapista.setNombres(request.nombres().trim());
        terapista.setApellidos(request.apellidos().trim());
        terapista.setTelefono(request.telefono());
        return toResponse(terapistas.save(terapista));
    }

    private Terapista buscarTerapista(Long id) {
        return terapistas.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Terapista no encontrada"));
    }

    private TerapistaResponse toResponse(Terapista terapista) {
        return new TerapistaResponse(
                terapista.getId(),
                terapista.getUsuarioId(),
                terapista.getNombres(),
                terapista.getApellidos(),
                terapista.getDni(),
                terapista.getTelefono(),
                terapista.getActivo());
    }
}
