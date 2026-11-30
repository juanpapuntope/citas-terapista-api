package pe.edu.senati.citas_terapista_api;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.senati.citas_terapista_api.usuario.repository.UsuarioRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class Rama1LoginPerfilTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarios;

    private static String basic(String email, String password) {
        String raw = email + ":" + password;
        return "Basic " + Base64.getEncoder().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void inicioDevuelveOk() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("OK"))
                .andExpect(jsonPath("$.perfil").value("demo"));
    }

    @Test
    void loginMariaDevuelve200SinPassword() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"maria.gutierrez@terapias.pe","password":"Clave123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuarioId").value(4))
                .andExpect(jsonPath("$.email").value("maria.gutierrez@terapias.pe"))
                .andExpect(jsonPath("$.rol").value("TERAPISTA"))
                .andExpect(jsonPath("$.terapistaId").value(1))
                .andExpect(jsonPath("$.nombre").value("María Gutiérrez León"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void loginNuevoTerapistaSinPerfilDevuelve403() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"nuevo.terapista@terapias.pe","password":"Clave123"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void loginDiegoInactivoDevuelve403() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"diego.ramirez@terapias.pe","password":"Clave123"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void loginGerenteRolNoPermitidoDevuelve403() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"gerente@terapias.pe","password":"Clave123"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void loginCredencialesIncorrectasDevuelve401() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"maria.gutierrez@terapias.pe","password":"Incorrecta"}
                                """))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"no.existe@terapias.pe","password":"Clave123"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginDatosInvalidosDevuelve400() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"correo-invalido","password":""}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void perfilExistenteYNoExistente() throws Exception {
        String authMaria = basic("maria.gutierrez@terapias.pe", "Clave123");

        mockMvc.perform(get("/api/terapistas/2").header("Authorization", authMaria))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.usuarioId").value(5))
                .andExpect(jsonPath("$.nombres").value("Carlos"))
                .andExpect(jsonPath("$.dni").value("42368904"))
                .andExpect(jsonPath("$.activo").value(true));

        mockMvc.perform(get("/api/terapistas/999").header("Authorization", authMaria))
                .andExpect(status().isNotFound());
    }

    @Test
    void seguridadBasicaBCryptYRoles() throws Exception {
        // Todas las contraseñas migradas empiezan con $2
        assertTrue(usuarios.findAll().stream().allMatch(u -> u.getPassword().startsWith("$2")));

        // Sin autenticación -> 401
        mockMvc.perform(get("/api/terapistas/1"))
                .andExpect(status().isUnauthorized());

        // Basic Auth correcto (TERAPISTA) -> 200
        mockMvc.perform(get("/api/terapistas/1")
                        .header("Authorization", basic("maria.gutierrez@terapias.pe", "Clave123")))
                .andExpect(status().isOk());

        // Basic Auth con contraseña equivocada -> 401
        mockMvc.perform(get("/api/terapistas/1")
                        .header("Authorization", basic("maria.gutierrez@terapias.pe", "Incorrecta")))
                .andExpect(status().isUnauthorized());

        // Basic Auth con otro rol (CLIENTE) -> 403
        mockMvc.perform(get("/api/terapistas/1")
                        .header("Authorization", basic("ana.quispe@correo.com", "Clave123")))
                .andExpect(status().isForbidden());

        // Basic Auth con usuario inactivo -> 401
        mockMvc.perform(get("/api/terapistas/1")
                        .header("Authorization", basic("diego.ramirez@terapias.pe", "Clave123")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void actualizarPerfilYValidaciones() throws Exception {
        String authMaria = basic("maria.gutierrez@terapias.pe", "Clave123");

        mockMvc.perform(put("/api/terapistas/1")
                        .header("Authorization", authMaria)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombres":"María","apellidos":"Gutiérrez León","telefono":"987100299"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.telefono").value("987100299"))
                .andExpect(jsonPath("$.dni").value("41257893"))
                .andExpect(jsonPath("$.activo").value(true));

        // Restaurar teléfono original
        mockMvc.perform(put("/api/terapistas/1")
                        .header("Authorization", authMaria)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombres":"María","apellidos":"Gutiérrez León","telefono":"987100201"}
                                """))
                .andExpect(status().isOk());

        // Nombres vacíos -> 400
        mockMvc.perform(put("/api/terapistas/1")
                        .header("Authorization", authMaria)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombres":"","apellidos":"Gutiérrez León","telefono":"987100201"}
                                """))
                .andExpect(status().isBadRequest());

        // Teléfono inválido -> 400
        mockMvc.perform(put("/api/terapistas/1")
                        .header("Authorization", authMaria)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombres":"María","apellidos":"Gutiérrez León","telefono":"812345678"}
                                """))
                .andExpect(status().isBadRequest());

        // Terapista inexistente -> 404
        mockMvc.perform(put("/api/terapistas/999")
                        .header("Authorization", authMaria)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombres":"María","apellidos":"Gutiérrez León","telefono":"987100201"}
                                """))
                .andExpect(status().isNotFound());
    }
}
