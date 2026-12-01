package pe.edu.senati.citas_terapista_api.auth.service;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_terapista_api.auth.dto.LoginRequest;
import pe.edu.senati.citas_terapista_api.auth.dto.LoginResponse;
import pe.edu.senati.citas_terapista_api.seguridad.JwtService;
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
    private final JwtService jwt;

    public AuthService(
            UsuarioRepository usuarios,
            TerapistaRepository terapistas,
            PasswordEncoder encoder,
            JwtService jwt) {
        this.usuarios = usuarios;
        this.terapistas = terapistas;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    /** Valida credenciales con BCrypt, estado activo y perfil de terapista, devolviendo su sesión y token. */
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
        String token = jwt.generar(usuario.getEmail(), Map.of(
                "usuarioId", usuario.getId(),
                "rol", rol,
                "terapistaId", terapista.getId()));

        return new LoginResponse(usuario.getId(), usuario.getEmail(), rol,
                terapista.getId(), nombreCompleto, token, jwt.getMinutos());
    }
}