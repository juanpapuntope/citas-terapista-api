package pe.edu.senati.citas_terapista_api.horario.dto;

import java.math.BigDecimal;

/** Servicio asignado a la terapista expuesto por la API. */
public record ServicioTerapistaResponse(
        Long id,
        String titulo,
        Integer duracion,
        BigDecimal costo) {
}
