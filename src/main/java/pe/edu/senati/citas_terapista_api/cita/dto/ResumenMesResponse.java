package pe.edu.senati.citas_terapista_api.cita.dto;

public record ResumenMesResponse(
        String mes,
        long citas,
        long atendidas,
        long canceladas,
        long reservadas,
        Double valoracionPromedio,
        long minutosAtendidos) {
}