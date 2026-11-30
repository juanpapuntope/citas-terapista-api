package pe.edu.senati.citas_terapista_api.terapista.dto;

/** Datos del perfil de la terapista expuestos por la API. */
public record TerapistaResponse(
        Long id,
        Long usuarioId,
        String nombres,
        String apellidos,
        String dni,
        String telefono,
        Boolean activo) {
}
