package pe.edu.senati.citas_terapista_api.cita.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.senati.citas_terapista_api.cita.dto.CitaResponse;
import pe.edu.senati.citas_terapista_api.cita.service.CitaService;

@RestController
@RequestMapping("/api/terapistas/{terapistaId}/citas")
public class CitaController {

    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    @GetMapping
    public ResponseEntity<List<CitaResponse>> citasDelDia(
            @PathVariable Long terapistaId,
            @RequestParam(required = false) String fecha) {
        return ResponseEntity.ok(citaService.citasDelDia(terapistaId, fecha));
    }

    @GetMapping("/proximas")
    public ResponseEntity<List<CitaResponse>> proximas(@PathVariable Long terapistaId) {
        return ResponseEntity.ok(citaService.proximas(terapistaId));
    }
}