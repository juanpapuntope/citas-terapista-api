package pe.edu.senati.citas_terapista_api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
class Rama3HorarioServiciosTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String loginJwt(String email, String password) throws Exception {
        String cuerpo = objectMapper.writeValueAsString(
                java.util.Map.of("email", email, "password", password));

        String respuesta = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode json = objectMapper.readTree(respuesta);
        return "Bearer " + json.get("token").asText();
    }

    @Test
    void sinTokenDevuelve401() throws Exception {
        mockMvc.perform(get("/api/terapistas/1/horario"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/terapistas/1/servicios"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void horarioPropioConJwtDevuelve200Ordenado() throws Exception {
        String bearerMaria = loginJwt("maria.gutierrez@terapias.pe", "Clave123");

        mockMvc.perform(get("/api/terapistas/1/horario").header("Authorization", bearerMaria))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(6))
                .andExpect(jsonPath("$[0].diaSemana").value(1))
                .andExpect(jsonPath("$[0].dia").value("Lunes"))
                .andExpect(jsonPath("$[0].horaInicio").value("08:00:00"))
                .andExpect(jsonPath("$[0].horaFin").value("14:00:00"))
                .andExpect(jsonPath("$[5].diaSemana").value(6))
                .andExpect(jsonPath("$[5].dia").value("Sábado"));
    }

    @Test
    void serviciosPropiosConJwtDevuelve200() throws Exception {
        String bearerMaria = loginJwt("maria.gutierrez@terapias.pe", "Clave123");

        mockMvc.perform(get("/api/terapistas/1/servicios").header("Authorization", bearerMaria))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Fisioterapia"))
                .andExpect(jsonPath("$[0].duracion").value(50))
                .andExpect(jsonPath("$[0].costo").value(110.00))
                .andExpect(jsonPath("$[1].id").value(5))
                .andExpect(jsonPath("$[2].id").value(7));
    }

    @Test
    void accesoAIdDeOtraTerapistaDevuelve403Bola() throws Exception {
        String bearerMaria = loginJwt("maria.gutierrez@terapias.pe", "Clave123");

        mockMvc.perform(get("/api/terapistas/2/horario").header("Authorization", bearerMaria))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/terapistas/2/servicios").header("Authorization", bearerMaria))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/terapistas/999/horario").header("Authorization", bearerMaria))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/terapistas/999/servicios").header("Authorization", bearerMaria))
                .andExpect(status().isForbidden());
    }
}
