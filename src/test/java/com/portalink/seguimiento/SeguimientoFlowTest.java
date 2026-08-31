package com.portalink.seguimiento;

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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SeguimientoFlowTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    private String tokenEst;
    private String tokenPsi;
    private final String lunes = LocalDate.now()
            .with(TemporalAdjusters.next(DayOfWeek.MONDAY)).toString();

    @BeforeEach
    void preparar() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content("""
                { "codigo": "EST-SEG", "password": "clave123", "nombreCompleto": "Elena Diaz", "grado": "11-05" }
                """));
        tokenEst = login("EST-SEG", "clave123");
        tokenPsi = login("PSICO-001", "Psico2026");
    }

    private String login(String codigo, String password) throws Exception {
        String body = "{ \"codigo\": \"" + codigo + "\", \"password\": \"" + password + "\" }";
        String resp = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(resp).get("token").asText();
    }

    private long crearCita() throws Exception {
        String body = "{ \"fecha\": \"" + lunes + "\", \"hora\": \"07:00\", \"motivo\": \"seguimiento\" }";
        String resp = mvc.perform(post("/api/citas")
                        .header("Authorization", "Bearer " + tokenEst)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(resp).get("id").asLong();
    }

    @Test
    void psicologo_registra_observacion_y_recomendacion_y_el_estudiante_solo_ve_la_recomendacion() throws Exception {
        long citaId = crearCita();

        mvc.perform(post("/api/psicologo/estudiantes/EST-SEG/observaciones")
                        .header("Authorization", "Bearer " + tokenPsi)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"texto\": \"El estudiante se mostro receptivo\", \"citaId\": " + citaId + " }"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.citaEtiqueta").exists());

        String rec = mvc.perform(post("/api/psicologo/estudiantes/EST-SEG/recomendaciones")
                        .header("Authorization", "Bearer " + tokenPsi)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "titulo": "Rutina de estudio", "texto": "Divide el estudio en bloques de 25 minutos." }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.leida").value(false))
                .andReturn().getResponse().getContentAsString();
        long recId = json.readTree(rec).get("id").asLong();

        // Vista de seguimiento del psicologo: ve todo.
        mvc.perform(get("/api/psicologo/estudiantes/EST-SEG/seguimiento")
                        .header("Authorization", "Bearer " + tokenPsi))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estudiante.codigo").value("EST-SEG"))
                .andExpect(jsonPath("$.citas.length()").value(1))
                .andExpect(jsonPath("$.observaciones.length()").value(1))
                .andExpect(jsonPath("$.recomendaciones.length()").value(1));

        // El estudiante ve la recomendacion, pero NO tiene acceso al seguimiento ni a las observaciones.
        mvc.perform(get("/api/recomendaciones/mias")
                        .header("Authorization", "Bearer " + tokenEst))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Rutina de estudio"))
                .andExpect(jsonPath("$[0].leida").value(false));

        mvc.perform(get("/api/psicologo/estudiantes/EST-SEG/seguimiento")
                        .header("Authorization", "Bearer " + tokenEst))
                .andExpect(status().isForbidden());

        // El estudiante marca la recomendacion como leida.
        mvc.perform(post("/api/recomendaciones/mias/" + recId + "/marcar-leida")
                        .header("Authorization", "Bearer " + tokenEst))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.leida").value(true));

        // El psicologo ahora ve que fue leida.
        mvc.perform(get("/api/psicologo/estudiantes/EST-SEG/seguimiento")
                        .header("Authorization", "Bearer " + tokenPsi))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recomendaciones[0].leida").value(true));
    }

    @Test
    void una_cita_de_otro_estudiante_no_se_puede_asociar() throws Exception {
        long citaId = crearCita();

        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content("""
                { "codigo": "OTRO-EST", "password": "clave123", "nombreCompleto": "Otro Alumno", "grado": "11-06" }
                """));

        mvc.perform(post("/api/psicologo/estudiantes/OTRO-EST/observaciones")
                        .header("Authorization", "Bearer " + tokenPsi)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"texto\": \"nota\", \"citaId\": " + citaId + " }"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void el_estudiante_no_puede_marcar_una_recomendacion_ajena() throws Exception {
        String rec = mvc.perform(post("/api/psicologo/estudiantes/EST-SEG/recomendaciones")
                        .header("Authorization", "Bearer " + tokenPsi)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"titulo\": \"t\", \"texto\": \"x\" }"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long recId = json.readTree(rec).get("id").asLong();

        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content("""
                { "codigo": "AJENO", "password": "clave123", "nombreCompleto": "Ajeno", "grado": "11-07" }
                """));
        String tokenAjeno = login("AJENO", "clave123");

        mvc.perform(post("/api/recomendaciones/mias/" + recId + "/marcar-leida")
                        .header("Authorization", "Bearer " + tokenAjeno))
                .andExpect(status().isForbidden());
    }

    @Test
    void el_psicologo_puede_borrar_una_recomendacion() throws Exception {
        String rec = mvc.perform(post("/api/psicologo/estudiantes/EST-SEG/recomendaciones")
                        .header("Authorization", "Bearer " + tokenPsi)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"titulo\": \"borrame\", \"texto\": \"x\" }"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long recId = json.readTree(rec).get("id").asLong();

        mvc.perform(delete("/api/psicologo/recomendaciones/" + recId)
                        .header("Authorization", "Bearer " + tokenPsi))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/recomendaciones/mias")
                        .header("Authorization", "Bearer " + tokenEst))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void observacion_sin_texto_es_400() throws Exception {
        mvc.perform(post("/api/psicologo/estudiantes/EST-SEG/observaciones")
                        .header("Authorization", "Bearer " + tokenPsi)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"texto\": \"  \" }"))
                .andExpect(status().isBadRequest());
    }
}
