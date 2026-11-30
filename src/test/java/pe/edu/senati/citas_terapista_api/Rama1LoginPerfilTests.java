package pe.edu.senati.citas_terapista_api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class Rama1LoginPerfilTests {

    @Autowired
    private MockMvc mockMvc;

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
        mockMvc.perform(get("/api/terapistas/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.usuarioId").value(5))
                .andExpect(jsonPath("$.nombres").value("Carlos"))
                .andExpect(jsonPath("$.dni").value("42368904"))
                .andExpect(jsonPath("$.activo").value(true));

        mockMvc.perform(get("/api/terapistas/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void actualizarPerfilYValidaciones() throws Exception {
        mockMvc.perform(put("/api/terapistas/1")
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
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombres":"María","apellidos":"Gutiérrez León","telefono":"987100201"}
                                """))
                .andExpect(status().isOk());

        // Nombres vacíos -> 400
        mockMvc.perform(put("/api/terapistas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombres":"","apellidos":"Gutiérrez León","telefono":"987100201"}
                                """))
                .andExpect(status().isBadRequest());

        // Teléfono inválido -> 400
        mockMvc.perform(put("/api/terapistas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombres":"María","apellidos":"Gutiérrez León","telefono":"812345678"}
                                """))
                .andExpect(status().isBadRequest());

        // Terapista inexistente -> 404
        mockMvc.perform(put("/api/terapistas/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombres":"María","apellidos":"Gutiérrez León","telefono":"987100201"}
                                """))
                .andExpect(status().isNotFound());
    }
}
