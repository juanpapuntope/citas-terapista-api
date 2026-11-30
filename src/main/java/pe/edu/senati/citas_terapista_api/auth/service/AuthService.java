package pe.edu.senati.citas_terapista_api.auth.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_terapista_api.auth.dto.LoginRequest;
import pe.edu.senati.citas_terapista_api.auth.dto.LoginResponse;
import pe.edu.senati.citas_terapista_api.terapista.entity.Terapista;
import pe.edu.senati.citas_terapista_api.terapista.repository.TerapistaRepository;
import pe.edu.senati.citas_terapista_api.usuario.entity.Usuario;
import pe.edu.senati.citas_terapista_api.usuario.repository.UsuarioRepository;

/** Reglas de autenticación para la API de terapistas. */
@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final TerapistaRepository terapistas;
    private final PasswordEncoder encoder;

    public AuthService(
            UsuarioRepository usuarios,
            TerapistaRepository terapistas,
            PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.terapistas = terapistas;
        this.encoder = encoder;
    }

    /** Valida credenciales con BCrypt, estado activo y perfil de terapista, devolviendo su sesión. */
    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarios.findByEmail(request.email().trim())
                .filter(u -> encoder.matches(request.password(), u.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Correo o contraseña incorrectos"));

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El usuario está inactivo");
        }

        String rol = usuario.getRol().getNombre();
        if (!"TERAPISTA".equals(rol)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Esta API es solo para terapistas (rol: " + rol + ")");
        }

        Terapista terapista = terapistas.findByUsuarioId(usuario.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "La cuenta aún no tiene datos de terapista"));

        if (!Boolean.TRUE.equals(terapista.getActivo())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "La terapista está inactiva. Consulte con el Gerente");
        }

        String nombreCompleto = terapista.getNombres() + " " + terapista.getApellidos();
        return new LoginResponse(usuario.getId(), usuario.getEmail(), rol, terapista.getId(), nombreCompleto);
    }
}
