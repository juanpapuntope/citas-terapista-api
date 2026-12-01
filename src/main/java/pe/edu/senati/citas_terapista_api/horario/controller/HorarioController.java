package pe.edu.senati.citas_terapista_api.horario.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.senati.citas_terapista_api.horario.dto.HorarioResponse;
import pe.edu.senati.citas_terapista_api.horario.dto.ServicioTerapistaResponse;
import pe.edu.senati.citas_terapista_api.horario.service.HorarioService;
import pe.edu.senati.citas_terapista_api.horario.service.ServicioTerapistaService;
import pe.edu.senati.citas_terapista_api.seguridad.SesionActual;

/** Controlador REST para consultar horarios y servicios de una terapista. */
@RestController
@RequestMapping("/api/terapistas")
public class HorarioController {

    private final HorarioService horarioService;
    private final ServicioTerapistaService servicioTerapistaService;

    public HorarioController(
            HorarioService horarioService,
            ServicioTerapistaService servicioTerapistaService) {
        this.horarioService = horarioService;
        this.servicioTerapistaService = servicioTerapistaService;
    }

    @GetMapping("/{id}/horario")
    public ResponseEntity<List<HorarioResponse>> obtenerHorario(@PathVariable Long id) {
        SesionActual.exigirPropio("terapistaId", id);
        return ResponseEntity.ok(horarioService.listarPorTerapista(id));
    }

    @GetMapping("/{id}/servicios")
    public ResponseEntity<List<ServicioTerapistaResponse>> obtenerServicios(@PathVariable Long id) {
        SesionActual.exigirPropio("terapistaId", id);
        return ResponseEntity.ok(servicioTerapistaService.listarPorTerapista(id));
    }
}
