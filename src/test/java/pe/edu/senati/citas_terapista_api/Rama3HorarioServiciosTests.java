package pe.edu.senati.citas_terapista_api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class Rama3HorarioServiciosTests {

    @Autowired
    private MockMvc mockMvc;

    private static final String AUTH_TERAPISTA = "Basic " + Base64.getEncoder()
            .encodeToString("maria.gutierrez@terapias.pe:Clave123".getBytes(StandardCharsets.UTF_8));

    @Test
    void horarioTerapistaExistenteDevuelve200Ordenado() throws Exception {
        mockMvc.perform(get("/api/terapistas/1/horario").header("Authorization", AUTH_TERAPISTA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(6))
                .andExpect(jsonPath("$[0].diaSemana").value(1))
                .andExpect(jsonPath("$[0].dia").value("Lunes"))
                .andExpect(jsonPath("$[0].horaInicio").value("08:00:00"))
                .andExpect(jsonPath("$[0].horaFin").value("14:00:00"))
                .andExpect(jsonPath("$[5].diaSemana").value(6))
                .andExpect(jsonPath("$[5].dia").value("Sábado"));

        mockMvc.perform(get("/api/terapistas/6/horario").header("Authorization", AUTH_TERAPISTA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].diaSemana").value(6))
                .andExpect(jsonPath("$[0].dia").value("Sábado"))
                .andExpect(jsonPath("$[0].horaInicio").value("08:00:00"))
                .andExpect(jsonPath("$[0].horaFin").value("12:00:00"));
    }

    @Test
    void horarioTerapistaInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/api/terapistas/999/horario").header("Authorization", AUTH_TERAPISTA))
                .andExpect(status().isNotFound());
    }

    @Test
    void serviciosTerapistaExistenteDevuelve200() throws Exception {
        mockMvc.perform(get("/api/terapistas/1/servicios").header("Authorization", AUTH_TERAPISTA))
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
    void serviciosTerapistaInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/api/terapistas/999/servicios").header("Authorization", AUTH_TERAPISTA))
                .andExpect(status().isNotFound());
    }
}
