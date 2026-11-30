package pe.edu.senati.citas_terapista_api.horario.service;

import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_terapista_api.horario.dto.HorarioResponse;
import pe.edu.senati.citas_terapista_api.horario.entity.Horario;
import pe.edu.senati.citas_terapista_api.horario.repository.HorarioRepository;
import pe.edu.senati.citas_terapista_api.terapista.repository.TerapistaRepository;

/** Reglas de negocio para consultar el horario de atención de una terapista. */
@Service
public class HorarioService {

    private final HorarioRepository horarios;
    private final TerapistaRepository terapistas;

    public HorarioService(HorarioRepository horarios, TerapistaRepository terapistas) {
        this.horarios = horarios;
        this.terapistas = terapistas;
    }

    /** Devuelve los horarios de la terapista ordenados por día de la semana y hora de inicio. */
    public List<HorarioResponse> listarPorTerapista(Long terapistaId) {
        if (!terapistas.existsById(terapistaId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Terapista no encontrada");
        }

        return horarios.findByTerapistaId(terapistaId).stream()
                .sorted(Comparator.comparing(Horario::getDiaSemana)
                        .thenComparing(Horario::getHoraInicio))
                .map(this::toResponse)
                .toList();
    }

    private HorarioResponse toResponse(Horario horario) {
        return new HorarioResponse(
                horario.getDiaSemana(),
                nombreDia(horario.getDiaSemana()),
                horario.getHoraInicio(),
                horario.getHoraFin());
    }

    private String nombreDia(Integer diaSemana) {
        if (diaSemana == null) {
            return "Desconocido";
        }
        return switch (diaSemana) {
            case 1 -> "Lunes";
            case 2 -> "Martes";
            case 3 -> "Miércoles";
            case 4 -> "Jueves";
            case 5 -> "Viernes";
            case 6 -> "Sábado";
            case 7 -> "Domingo";
            default -> "Día " + diaSemana;
        };
    }
}
