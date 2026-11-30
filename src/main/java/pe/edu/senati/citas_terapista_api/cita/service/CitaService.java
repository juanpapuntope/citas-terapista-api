package pe.edu.senati.citas_terapista_api.cita.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_terapista_api.cita.dto.CitaResponse;
import pe.edu.senati.citas_terapista_api.cita.entity.Cita;
import pe.edu.senati.citas_terapista_api.cita.repository.CitaRepository;
import pe.edu.senati.citas_terapista_api.terapista.repository.TerapistaRepository;

@Service
public class CitaService {

    private final CitaRepository citas;
    private final TerapistaRepository terapistas;

    public CitaService(CitaRepository citas, TerapistaRepository terapistas) {
        this.citas = citas;
        this.terapistas = terapistas;
    }

    @Transactional(readOnly = true)
    public List<CitaResponse> citasDelDia(Long terapistaId, String fecha) {
        validarTerapista(terapistaId);
        LocalDate dia = parsearFecha(fecha);
        return citas.findByTerapistaIdAndHoraProgramadaBetweenOrderByHoraProgramadaAsc(
                        terapistaId, dia.atStartOfDay(), dia.atTime(23, 59, 59))
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<CitaResponse> proximas(Long terapistaId) {
        validarTerapista(terapistaId);
        return citas.findTop10ByTerapistaIdAndEstadoAndHoraProgramadaGreaterThanEqualOrderByHoraProgramadaAsc(
                        terapistaId, "RESERVADA", LocalDateTime.now())
                .stream().map(this::toResponse).toList();
    }

    private void validarTerapista(Long terapistaId) {
        if (!terapistas.existsById(terapistaId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Terapista no encontrada");
        }
    }

    private LocalDate parsearFecha(String fecha) {
        if (fecha == null || fecha.isBlank()) {
            return LocalDate.now();
        }
        try {
            return LocalDate.parse(fecha.trim());
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Fecha no válida. Use el formato AAAA-MM-DD");
        }
    }

    private CitaResponse toResponse(Cita c) {
        return new CitaResponse(
                c.getId(),
                c.getHoraProgramada(),
                c.getCliente().getId(),
                c.getCliente().getNombres() + " " + c.getCliente().getApellidos(),
                c.getServicio().getId(),
                c.getServicio().getTitulo(),
                c.getEstado(),
                c.getHoraInicio(),
                c.getHoraFin());
    }
}