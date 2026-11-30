package pe.edu.senati.citas_terapista_api.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Datos de entrada para el inicio de sesión de la terapista. */
public record LoginRequest(
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "Correo no válido")
        String email,

        @NotBlank(message = "La contraseña es obligatoria")
        String password) {
}
