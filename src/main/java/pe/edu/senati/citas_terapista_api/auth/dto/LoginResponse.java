package pe.edu.senati.citas_terapista_api.auth.dto;

/** Datos de sesión devueltos al autenticar una terapista (sin contraseña). */
public record LoginResponse(
        Long usuarioId,
        String email,
        String rol,
        Long terapistaId,
        String nombre,
        String token,
        long expiraEnMinutos) {
}
