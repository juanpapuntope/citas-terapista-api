package pe.edu.senati.citas_terapista_api.cita.dto;

import java.time.LocalDateTime;

public record CitaResponse(
        Long id,
        LocalDateTime horaProgramada,
        Long clienteId,
        String cliente,
        Long servicioId,
        String servicio,
        String estado,
        LocalDateTime horaInicio,
        LocalDateTime horaFin) {
}