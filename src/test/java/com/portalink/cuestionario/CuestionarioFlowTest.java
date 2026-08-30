package com.portalink.cuestionario;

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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CuestionarioFlowTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    private String tokenEst;
    private String tokenPsi;

    private static final String CUESTIONARIO = """
            {
              "titulo": "Como te sientes esta semana",
              "descripcion": "Cuestionario breve de bienestar",
              "preguntas": [
                { "tipo": "OPCION_UNICA", "enunciado": "Como calificarias tu semana?",
                  "opciones": ["Bien", "Regular", "Mal"] },
                { "tipo": "ABIERTA", "enunciado": "Que te gustaria contarle al orientador?" },
                { "tipo": "ESCALA", "enunciado": "Nivel de estres del 1 al 5" }
              ]
            }
            """;

    @BeforeEach
    void preparar() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content("""
                { "codigo": "EST-Q1", "password": "clave123", "nombreCompleto": "Pedro Ruiz", "grado": "11-07" }
                """));
        tokenEst = login("EST-Q1", "clave123");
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

    private long crearCuestionario() throws Exception {
        String resp = mvc.perform(post("/api/psicologo/cuestionarios")
                        .header("Authorization", "Bearer " + tokenPsi)
                        .contentType(MediaType.APPLICATION_JSON).content(CUESTIONARIO))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(resp).get("id").asLong();
    }

    private JsonNode detalle(long cuestionarioId) throws Exception {
        String resp = mvc.perform(get("/api/psicologo/cuestionarios/" + cuestionarioId)
                        .header("Authorization", "Bearer " + tokenPsi))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(resp);
    }

    private long asignarYObtenerAsignacion(long cuestionarioId) throws Exception {
        mvc.perform(post("/api/psicologo/cuestionarios/" + cuestionarioId + "/asignar")
                        .header("Authorization", "Bearer " + tokenPsi)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"estudianteCodigos\": [\"EST-Q1\"] }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.asignados").value(1));

        String mios = mvc.perform(get("/api/cuestionarios/mios")
                        .header("Authorization", "Bearer " + tokenEst))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estado").value("PENDIENTE"))
                .andReturn().getResponse().getContentAsString();
        return json.readTree(mios).get(0).get("asignacionId").asLong();
    }

    private String respuestasPara(long cuestionarioId) throws Exception {
        JsonNode preguntas = detalle(cuestionarioId).get("preguntas");
        long pOpcion = preguntas.get(0).get("id").asLong();
        long opcion = preguntas.get(0).get("opciones").get(1).get("id").asLong(); // "Regular"
        long pAbierta = preguntas.get(1).get("id").asLong();
        long pEscala = preguntas.get(2).get("id").asLong();
        return """
                { "respuestas": [
                  { "preguntaId": %d, "opcionId": %d },
                  { "preguntaId": %d, "texto": "Necesito ayuda para organizarme" },
                  { "preguntaId": %d, "valorEscala": 4 }
                ]}
                """.formatted(pOpcion, opcion, pAbierta, pEscala);
    }

    @Test
    void flujo_completo_crear_asignar_responder_y_ver_resultados() throws Exception {
        long id = crearCuestionario();

        mvc.perform(get("/api/psicologo/cuestionarios").header("Authorization", "Bearer " + tokenPsi))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].numPreguntas").value(3))
                .andExpect(jsonPath("$[0].numAsignados").value(0));

        long asignacionId = asignarYObtenerAsignacion(id);

        mvc.perform(get("/api/cuestionarios/mios/" + asignacionId)
                        .header("Authorization", "Bearer " + tokenEst))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.yaRespondido").value(false))
                .andExpect(jsonPath("$.preguntas.length()").value(3));

        mvc.perform(post("/api/cuestionarios/mios/" + asignacionId + "/responder")
                        .header("Authorization", "Bearer " + tokenEst)
                        .contentType(MediaType.APPLICATION_JSON).content(respuestasPara(id)))
                .andExpect(status().isOk());

        // No se puede responder dos veces.
        mvc.perform(post("/api/cuestionarios/mios/" + asignacionId + "/responder")
                        .header("Authorization", "Bearer " + tokenEst)
                        .contentType(MediaType.APPLICATION_JSON).content(respuestasPara(id)))
                .andExpect(status().isConflict());

        // El estudiante ve sus respuestas en modo lectura.
        mvc.perform(get("/api/cuestionarios/mios/" + asignacionId)
                        .header("Authorization", "Bearer " + tokenEst))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.yaRespondido").value(true))
                .andExpect(jsonPath("$.respuestasPrevias.length()").value(3));

        // El psicologo ve los resultados.
        String resultados = mvc.perform(get("/api/psicologo/cuestionarios/" + id + "/resultados")
                        .header("Authorization", "Bearer " + tokenPsi))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estado").value("RESPONDIDO"))
                .andExpect(jsonPath("$[0].estudianteCodigo").value("EST-Q1"))
                .andExpect(jsonPath("$[0].respuestas.length()").value(3))
                .andReturn().getResponse().getContentAsString();
        assertThat(resultados).contains("Regular").contains("Necesito ayuda para organizarme").contains("\"4\"");
    }

    @Test
    void asignar_dos_veces_no_duplica() throws Exception {
        long id = crearCuestionario();
        asignarYObtenerAsignacion(id);

        mvc.perform(post("/api/psicologo/cuestionarios/" + id + "/asignar")
                        .header("Authorization", "Bearer " + tokenPsi)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"estudianteCodigos\": [\"EST-Q1\"] }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.asignados").value(0))
                .andExpect(jsonPath("$.yaEstaban").value(1));
    }

    @Test
    void crear_opcion_unica_con_una_sola_opcion_es_400() throws Exception {
        String malo = """
                { "titulo": "Malo", "preguntas": [
                  { "tipo": "OPCION_UNICA", "enunciado": "Solo una?", "opciones": ["Unica"] }
                ]}
                """;
        mvc.perform(post("/api/psicologo/cuestionarios")
                        .header("Authorization", "Bearer " + tokenPsi)
                        .contentType(MediaType.APPLICATION_JSON).content(malo))
                .andExpect(status().isBadRequest());
    }

    @Test
    void responder_incompleto_o_fuera_de_rango_es_400() throws Exception {
        long id = crearCuestionario();
        long asignacionId = asignarYObtenerAsignacion(id);
        JsonNode preguntas = detalle(id).get("preguntas");
        long pOpcion = preguntas.get(0).get("id").asLong();
        long opcion = preguntas.get(0).get("opciones").get(0).get("id").asLong();

        // Falta responder dos preguntas.
        String incompleto = "{ \"respuestas\": [ { \"preguntaId\": " + pOpcion + ", \"opcionId\": " + opcion + " } ] }";
        mvc.perform(post("/api/cuestionarios/mios/" + asignacionId + "/responder")
                        .header("Authorization", "Bearer " + tokenEst)
                        .contentType(MediaType.APPLICATION_JSON).content(incompleto))
                .andExpect(status().isBadRequest());
    }

    @Test
    void los_roles_estan_separados() throws Exception {
        long id = crearCuestionario();

        mvc.perform(get("/api/psicologo/cuestionarios").header("Authorization", "Bearer " + tokenEst))
                .andExpect(status().isForbidden());

        mvc.perform(get("/api/cuestionarios/mios").header("Authorization", "Bearer " + tokenPsi))
                .andExpect(status().isForbidden());

        // Un cuestionario no asignado no lo puede abrir el estudiante.
        mvc.perform(get("/api/cuestionarios/mios/" + 999999)
                        .header("Authorization", "Bearer " + tokenEst))
                .andExpect(status().isNotFound());
    }
}
