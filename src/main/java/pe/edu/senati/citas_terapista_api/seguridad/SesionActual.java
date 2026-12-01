package pe.edu.senati.citas_terapista_api.seguridad;

import io.jsonwebtoken.Claims;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

/** Utilidad para leer los claims del JWT autenticado y validar propiedad (OWASP API1 - BOLA). */
public final class SesionActual {

    private SesionActual() {
    }

    /** Devuelve el id del usuario autenticado desde el token JWT. */
    public static Long usuarioId() {
        return id("usuarioId");
    }

    /** Devuelve el rol del usuario autenticado desde el token JWT. */
    public static String rol() {
        return claims().get("rol", String.class);
    }

    /** Devuelve un claim numérico (por ejemplo {@code terapistaId} o {@code usuarioId}) como {@code Long}. */
    public static Long id(String nombre) {
        Number valor = claims().get(nombre, Number.class);
        return valor != null ? valor.longValue() : null;
    }

    /**
     * Verifica que el claim {@code nombre} del token coincida con {@code idDeLaRuta}.
     * Si no coincide, lanza 403 Forbidden para evitar acceso a recursos ajenos (BOLA).
     */
    public static void exigirPropio(String nombre, Long idDeLaRuta) {
        Long idDelToken = id(nombre);
        if (idDelToken == null || !idDelToken.equals(idDeLaRuta)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo puedes ver o cambiar tus propios datos");
        }
    }

    private static Claims claims() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion == null || !(autenticacion.getDetails() instanceof Claims datos)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Falta el token o no es válido. Inicia sesión otra vez");
        }
        return datos;
    }
}
