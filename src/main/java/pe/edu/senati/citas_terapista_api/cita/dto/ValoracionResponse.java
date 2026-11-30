package pe.edu.senati.citas_terapista_api.cita.dto;

import java.time.LocalDate;

public record ValoracionResponse(
        Long citaId,
        LocalDate fecha,
        String cliente,
        String servicio,
        Integer valoracion) {
}