package pe.edu.senati.citas_terapista_api.auth.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.senati.citas_terapista_api.auth.dto.LoginRequest;
import pe.edu.senati.citas_terapista_api.auth.dto.LoginResponse;
import pe.edu.senati.citas_terapista_api.auth.service.AuthService;

/** Controlador REST para autenticación de terapistas. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
