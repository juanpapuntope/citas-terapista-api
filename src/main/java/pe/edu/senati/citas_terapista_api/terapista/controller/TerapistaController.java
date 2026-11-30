package pe.edu.senati.citas_terapista_api.terapista.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.senati.citas_terapista_api.terapista.dto.TerapistaResponse;
import pe.edu.senati.citas_terapista_api.terapista.dto.TerapistaUpdateRequest;
import pe.edu.senati.citas_terapista_api.terapista.service.TerapistaService;

/** Controlador REST para consultar y editar el perfil de la terapista. */
@RestController
@RequestMapping("/api/terapistas")
public class TerapistaController {

    private final TerapistaService terapistaService;

    public TerapistaController(TerapistaService terapistaService) {
        this.terapistaService = terapistaService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<TerapistaResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(terapistaService.obtenerPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TerapistaResponse> actualizarPerfil(
            @PathVariable Long id,
            @Valid @RequestBody TerapistaUpdateRequest request) {
        return ResponseEntity.ok(terapistaService.actualizarPerfil(id, request));
    }
}
