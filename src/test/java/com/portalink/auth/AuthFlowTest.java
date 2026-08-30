package com.portalink.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthFlowTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Test
    void registro_login_y_ruta_protegida_funcionan_de_punta_a_punta() throws Exception {
        String registro = """
                {
                  "codigo": "2026-1101",
                  "password": "clave123",
                  "nombreCompleto": "Ana Perez",
                  "telefono": "3001234567",
                  "fechaNacimiento": "2008-05-10",
                  "grado": "11-01"
                }
                """;
        mvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON).content(registro))
                .andExpect(status().isCreated());

        String login = """
                { "codigo": "2026-1101", "password": "clave123" }
                """;
        String cuerpo = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON).content(login))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("ESTUDIANTE"))
                .andExpect(jsonPath("$.nombre").value("Ana Perez"))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn().getResponse().getContentAsString();

        JsonNode nodo = json.readTree(cuerpo);
        String token = nodo.get("token").asText();

        mvc.perform(get("/api/estudiantes/yo").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("2026-1101"))
                .andExpect(jsonPath("$.grado").value("11-01"));
    }

    @Test
    void ruta_protegida_sin_token_devuelve_401() throws Exception {
        mvc.perform(get("/api/estudiantes/yo"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void codigo_repetido_devuelve_409() throws Exception {
        String body = """
                {
                  "codigo": "2026-9999",
                  "password": "clave123",
                  "nombreCompleto": "Luis Gomez",
                  "grado": "11-02"
                }
                """;
        mvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").isNotEmpty());
    }

    @Test
    void login_con_password_incorrecta_devuelve_401() throws Exception {
        String registro = """
                {
                  "codigo": "2026-1234",
                  "password": "correcta1",
                  "nombreCompleto": "Sofia Ruiz",
                  "grado": "11-03"
                }
                """;
        mvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON).content(registro))
                .andExpect(status().isCreated());

        String login = """
                { "codigo": "2026-1234", "password": "equivocada" }
                """;
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON).content(login))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").isNotEmpty());
    }
}
