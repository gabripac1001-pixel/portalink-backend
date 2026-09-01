package com.portalink.admin;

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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AdminFlowTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    private String tokenAdmin;

    @BeforeEach
    void preparar() throws Exception {
        tokenAdmin = login("ADMIN-001", "Admin2026");
    }

    private String login(String codigo, String password) throws Exception {
        String body = "{ \"codigo\": \"" + codigo + "\", \"password\": \"" + password + "\" }";
        String resp = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(resp).get("token").asText();
    }

    private int loginStatus(String codigo, String password) throws Exception {
        String body = "{ \"codigo\": \"" + codigo + "\", \"password\": \"" + password + "\" }";
        return mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andReturn().getResponse().getStatus();
    }

    private long registrarEstudiante(String codigo) throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content("""
                { "codigo": "%s", "password": "clave123", "nombreCompleto": "Alumno %s", "grado": "11-01" }
                """.formatted(codigo, codigo)))
                .andExpect(status().isCreated());
        String lista = mvc.perform(get("/api/admin/estudiantes")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andReturn().getResponse().getContentAsString();
        for (JsonNode e : json.readTree(lista)) {
            if (e.get("codigo").asText().equals(codigo)) {
                return e.get("id").asLong();
            }
        }
        throw new IllegalStateException("no se encontro el estudiante " + codigo);
    }

    private long usuarioIdDe(String codigo) throws Exception {
        String lista = mvc.perform(get("/api/admin/usuarios")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andReturn().getResponse().getContentAsString();
        for (JsonNode u : json.readTree(lista)) {
            if (u.get("codigo").asText().equals(codigo)) {
                return u.get("id").asLong();
            }
        }
        throw new IllegalStateException("no se encontro el usuario " + codigo);
    }

    @Test
    void resumen_y_listados_responden() throws Exception {
        registrarEstudiante("EST-A1");

        mvc.perform(get("/api/admin/resumen").header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estudiantes").value(1))
                .andExpect(jsonPath("$.psicologos").value(1))
                .andExpect(jsonPath("$.citasPorEstado.SOLICITADA").exists());

        mvc.perform(get("/api/admin/usuarios").header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.codigo=='ADMIN-001')].rol").value(org.hamcrest.Matchers.hasItem("ADMIN")));
    }

    @Test
    void desactivar_y_reactivar_bloquea_y_restaura_el_login() throws Exception {
        registrarEstudiante("EST-A2");
        long uid = usuarioIdDe("EST-A2");

        mvc.perform(post("/api/admin/usuarios/" + uid + "/desactivar")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk());
        org.assertj.core.api.Assertions.assertThat(loginStatus("EST-A2", "clave123")).isEqualTo(403);

        mvc.perform(post("/api/admin/usuarios/" + uid + "/activar")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk());
        org.assertj.core.api.Assertions.assertThat(loginStatus("EST-A2", "clave123")).isEqualTo(200);
    }

    @Test
    void reset_password_permite_entrar_con_la_nueva() throws Exception {
        registrarEstudiante("EST-A3");
        long uid = usuarioIdDe("EST-A3");

        mvc.perform(post("/api/admin/usuarios/" + uid + "/reset-password")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"nuevaPassword\": \"nueva123\" }"))
                .andExpect(status().isOk());

        org.assertj.core.api.Assertions.assertThat(loginStatus("EST-A3", "clave123")).isEqualTo(401);
        org.assertj.core.api.Assertions.assertThat(loginStatus("EST-A3", "nueva123")).isEqualTo(200);
    }

    @Test
    void editar_estudiante_actualiza_los_datos() throws Exception {
        long id = registrarEstudiante("EST-A4");

        mvc.perform(put("/api/admin/estudiantes/" + id)
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "nombreCompleto": "Nombre Corregido", "telefono": "3001234567",
                                  "fechaNacimiento": "2009-01-15", "grado": "11-08" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreCompleto").value("Nombre Corregido"))
                .andExpect(jsonPath("$.grado").value("11-08"));
    }

    @Test
    void crear_psicologo_y_editar_sus_horarios() throws Exception {
        String creado = mvc.perform(post("/api/admin/psicologos")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "codigo": "PSICO-2", "password": "psico2clave", "nombreCompleto": "Segundo Orientador" }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numHorarios").value(5))
                .andReturn().getResponse().getContentAsString();
        long pid = json.readTree(creado).get("id").asLong();

        org.assertj.core.api.Assertions.assertThat(loginStatus("PSICO-2", "psico2clave")).isEqualTo(200);

        mvc.perform(put("/api/admin/psicologos/" + pid + "/horarios")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "horarios": [
                                  { "diaSemana": "MONDAY", "horaInicio": "08:00", "horaFin": "12:00" },
                                  { "diaSemana": "WEDNESDAY", "horaInicio": "13:00", "horaFin": "17:00" }
                                ]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].diaSemana").value("MONDAY"));
    }

    @Test
    void horario_de_fin_de_semana_es_400() throws Exception {
        String creado = mvc.perform(post("/api/admin/psicologos")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"codigo\": \"PSICO-3\", \"password\": \"psico3clave\", \"nombreCompleto\": \"Tercero\" }"))
                .andReturn().getResponse().getContentAsString();
        long pid = json.readTree(creado).get("id").asLong();

        mvc.perform(put("/api/admin/psicologos/" + pid + "/horarios")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"horarios\": [ { \"diaSemana\": \"SATURDAY\", \"horaInicio\": \"08:00\", \"horaFin\": \"12:00\" } ] }"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void admin_borra_un_cuestionario_con_todo_lo_suyo() throws Exception {
        String tokenPsi = login("PSICO-001", "Psico2026");
        long estId = registrarEstudiante("EST-A5");
        String codigoEst = "EST-A5";

        String cue = mvc.perform(post("/api/psicologo/cuestionarios")
                        .header("Authorization", "Bearer " + tokenPsi)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "titulo": "Para borrar", "preguntas": [
                                  { "tipo": "ABIERTA", "enunciado": "algo?" } ] }
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long cid = json.readTree(cue).get("id").asLong();

        mvc.perform(post("/api/psicologo/cuestionarios/" + cid + "/asignar")
                        .header("Authorization", "Bearer " + tokenPsi)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"estudianteCodigos\": [\"" + codigoEst + "\"] }"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/admin/cuestionarios").header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Para borrar"))
                .andExpect(jsonPath("$[0].numAsignados").value(1));

        mvc.perform(delete("/api/admin/cuestionarios/" + cid)
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/admin/cuestionarios").header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        String tokenEst = login(codigoEst, "clave123");
        mvc.perform(get("/api/cuestionarios/mios").header("Authorization", "Bearer " + tokenEst))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void el_admin_no_puede_desactivarse_a_si_mismo() throws Exception {
        long uid = usuarioIdDe("ADMIN-001");
        mvc.perform(post("/api/admin/usuarios/" + uid + "/desactivar")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isBadRequest());
    }

    @Test
    void otros_roles_no_entran_al_panel_admin() throws Exception {
        registrarEstudiante("EST-A6");
        String tokenEst = login("EST-A6", "clave123");
        String tokenPsi = login("PSICO-001", "Psico2026");

        mvc.perform(get("/api/admin/resumen").header("Authorization", "Bearer " + tokenEst))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/resumen").header("Authorization", "Bearer " + tokenPsi))
                .andExpect(status().isForbidden());
    }
}
