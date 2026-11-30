package pe.edu.senati.citas_terapista_api.horario.dto;

import java.time.LocalTime;

/** Horario de atención de la terapista expuesto por la API. */
public record HorarioResponse(
        Integer diaSemana,
        String dia,
        LocalTime horaInicio,
        LocalTime horaFin) {
}
