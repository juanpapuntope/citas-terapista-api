package pe.edu.senati.citas_terapista_api.cita.controller;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.senati.citas_terapista_api.cita.dto.ResumenMesResponse;
import pe.edu.senati.citas_terapista_api.cita.dto.ValoracionResponse;
import pe.edu.senati.citas_terapista_api.cita.service.CitaResumenValoracionService;

@RestController
@RequestMapping("/api/terapistas/{terapistaId}")
public class CitaResumenValoracionController {

    private final CitaResumenValoracionService resumenValoracionService;

    public CitaResumenValoracionController(CitaResumenValoracionService resumenValoracionService) {
        this.resumenValoracionService = resumenValoracionService;
    }

    @GetMapping("/resumen")
    public ResumenMesResponse obtenerResumenMes(
            @PathVariable Long terapistaId,
            @RequestParam(name = "mes", required = false) String mes) {
        return resumenValoracionService.obtenerResumenMes(terapistaId, mes);
    }

    @GetMapping("/valoraciones")
    public List<ValoracionResponse> obtenerValoraciones(@PathVariable Long terapistaId) {
        return resumenValoracionService.obtenerValoraciones(terapistaId);
    }
}