package pe.edu.senati.citas_terapista_api.cita.service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_terapista_api.cita.dto.ResumenMesResponse;
import pe.edu.senati.citas_terapista_api.cita.dto.ValoracionResponse;
import pe.edu.senati.citas_terapista_api.cita.entity.Cita;
import pe.edu.senati.citas_terapista_api.cita.repository.CitaRepository;
import pe.edu.senati.citas_terapista_api.terapista.repository.TerapistaRepository;

@Service
public class CitaResumenValoracionService {

    private final CitaRepository citaRepository;
    private final TerapistaRepository terapistaRepository;

    public CitaResumenValoracionService(
            CitaRepository citaRepository,
            TerapistaRepository terapistaRepository) {
        this.citaRepository = citaRepository;
        this.terapistaRepository = terapistaRepository;
    }

    public ResumenMesResponse obtenerResumenMes(Long terapistaId, String mesParam) {
        validarTerapistaExiste(terapistaId);

        YearMonth yearMonth;
        if (mesParam == null || mesParam.isBlank()) {
            yearMonth = YearMonth.now();
        } else {
            try {
                yearMonth = YearMonth.parse(mesParam.trim());
            } catch (DateTimeParseException ex) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Formato de mes inválido. Use YYYY-MM (ejemplo: 2026-11)");
            }
        }

        LocalDateTime inicioMes = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime finMes = yearMonth.plusMonths(1).atDay(1).atStartOfDay();

        List<Cita> citasDelMes = citaRepository
                .findByTerapistaIdAndHoraProgramadaGreaterThanEqualAndHoraProgramadaLessThan(
                        terapistaId, inicioMes, finMes);

        long totalCitas = citasDelMes.size();
        long atendidas = 0;
        long canceladas = 0;
        long reservadas = 0;
        long minutosAtendidos = 0;
        long sumaValoraciones = 0;
        long cantidadValoraciones = 0;

        for (Cita cita : citasDelMes) {
            String estado = cita.getEstado() != null
                    ? cita.getEstado().trim().toUpperCase(Locale.ROOT)
                    : "";

            if ("ATENDIDA".equals(estado)) {
                atendidas++;
                if (cita.getHoraInicio() != null && cita.getHoraFin() != null) {
                    long mins = Duration.between(cita.getHoraInicio(), cita.getHoraFin()).toMinutes();
                    if (mins > 0) {
                        minutosAtendidos += mins;
                    }
                } else if (cita.getServicio() != null && cita.getServicio().getDuracion() != null) {
                    minutosAtendidos += cita.getServicio().getDuracion();
                }
            } else if ("CANCELADA".equals(estado)) {
                canceladas++;
            } else if ("RESERVADA".equals(estado)) {
                reservadas++;
            }

            if (cita.getValoracion() != null) {
                sumaValoraciones += cita.getValoracion();
                cantidadValoraciones++;
            }
        }

        Double valoracionPromedio = cantidadValoraciones > 0
                ? Math.round(((double) sumaValoraciones / cantidadValoraciones) * 100.0) / 100.0
                : null;

        return new ResumenMesResponse(
                yearMonth.toString(),
                totalCitas,
                atendidas,
                canceladas,
                reservadas,
                valoracionPromedio,
                minutosAtendidos);
    }

    public List<ValoracionResponse> obtenerValoraciones(Long terapistaId) {
        validarTerapistaExiste(terapistaId);

        List<Cita> citasValoradas = citaRepository
                .findByTerapistaIdAndEstadoAndValoracionIsNotNullOrderByHoraProgramadaDesc(
                        terapistaId, "ATENDIDA");

        return citasValoradas.stream()
                .map(cita -> new ValoracionResponse(
                        cita.getId(),
                        cita.getHoraProgramada() != null
                                ? cita.getHoraProgramada().toLocalDate()
                                : LocalDate.now(),
                        cita.getCliente() != null ? cita.getCliente().getNombres() : "",
                        cita.getServicio() != null ? cita.getServicio().getTitulo() : "",
                        cita.getValoracion()))
                .toList();
    }

    private void validarTerapistaExiste(Long terapistaId) {
        if (!terapistaRepository.existsById(terapistaId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Terapista no encontrada con id: " + terapistaId);
        }
    }
}