package com.portalink.cita;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CitasFlowTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    private String tokenEstudiante;
    private String tokenPsicologo;
    private final String lunes = LocalDate.now()
            .with(TemporalAdjusters.next(DayOfWeek.MONDAY)).toString();
    private final String sabado = LocalDate.now()
            .with(TemporalAdjusters.next(DayOfWeek.SATURDAY)).toString();

    @BeforeEach
    void preparar() throws Exception {
        String registro = """
                { "codigo": "EST-CITAS", "password": "clave123",
                  "nombreCompleto": "Diana Lopez", "grado": "11-04" }
                """;
        mvc.perform(post("/api/auth/registro")
                .contentType(MediaType.APPLICATION_JSON).content(registro));

        tokenEstudiante = login("EST-CITAS", "clave123");
        tokenPsicologo = login("PSICO-001", "Psico2026");
    }

    private String login(String codigo, String password) throws Exception {
        String body = "{ \"codigo\": \"" + codigo + "\", \"password\": \"" + password + "\" }";
        String resp = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(resp).get("token").asText();
    }

    private long solicitarCita(String hora) throws Exception {
        String body = "{ \"fecha\": \"" + lunes + "\", \"hora\": \"" + hora + "\", \"motivo\": \"Orientacion\" }";
        String resp = mvc.perform(post("/api/citas")
                        .header("Authorization", "Bearer " + tokenEstudiante)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("SOLICITADA"))
                .andReturn().getResponse().getContentAsString();
        return json.readTree(resp).get("id").asLong();
    }

    private JsonNode disponibilidad(String fecha) throws Exception {
        String resp = mvc.perform(get("/api/citas/disponibilidad")
                        .header("Authorization", "Bearer " + tokenEstudiante)
                        .param("fecha", fecha))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(resp).get("horasDisponibles");
    }

    @Test
    void disponibilidad_de_un_lunes_ofrece_franjas_y_no_los_sabados() throws Exception {
        assertThat(disponibilidad(lunes).toString()).contains("07:00");
        assertThat(disponibilidad(sabado)).isEmpty();
    }

    @Test
    void solicitar_cita_ocupa_la_franja_y_no_permite_duplicado() throws Exception {
        solicitarCita("07:00");

        assertThat(disponibilidad(lunes).toString()).doesNotContain("07:00");

        String body = "{ \"fecha\": \"" + lunes + "\", \"hora\": \"07:00\" }";
        mvc.perform(post("/api/citas")
                        .header("Authorization", "Bearer " + tokenEstudiante)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());

        mvc.perform(get("/api/citas/mias")
                        .header("Authorization", "Bearer " + tokenEstudiante))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fecha").value(lunes));
    }

    @Test
    void estudiante_no_puede_entrar_a_los_endpoints_del_psicologo() throws Exception {
        mvc.perform(get("/api/psicologo/citas")
                        .header("Authorization", "Bearer " + tokenEstudiante))
                .andExpect(status().isForbidden());
    }

    @Test
    void psicologo_acepta_y_finaliza_y_la_franja_se_libera() throws Exception {
        long id = solicitarCita("08:00");

        mvc.perform(get("/api/psicologo/citas").param("estado", "SOLICITADA")
                        .header("Authorization", "Bearer " + tokenPsicologo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estudianteNombre").value("Diana Lopez"));

        mvc.perform(post("/api/psicologo/citas/" + id + "/aceptar")
                        .header("Authorization", "Bearer " + tokenPsicologo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ACEPTADA"));

        mvc.perform(post("/api/psicologo/citas/" + id + "/finalizar")
                        .header("Authorization", "Bearer " + tokenPsicologo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("FINALIZADA"));

        assertThat(disponibilidad(lunes).toString()).contains("08:00");
    }

    @Test
    void el_estudiante_cancela_su_cita_y_la_franja_vuelve_a_estar_libre() throws Exception {
        long id = solicitarCita("09:30");
        assertThat(disponibilidad(lunes).toString()).doesNotContain("09:30");

        mvc.perform(post("/api/citas/" + id + "/cancelar")
                        .header("Authorization", "Bearer " + tokenEstudiante))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADA"));

        assertThat(disponibilidad(lunes).toString()).contains("09:30");
    }

    @Test
    void no_se_puede_pedir_cita_un_sabado() throws Exception {
        String body = "{ \"fecha\": \"" + sabado + "\", \"hora\": \"07:00\" }";
        mvc.perform(post("/api/citas")
                        .header("Authorization", "Bearer " + tokenEstudiante)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }
}
