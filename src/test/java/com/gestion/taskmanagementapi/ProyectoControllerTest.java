package com.gestion.taskmanagementapi;

import jakarta.persistence.Id;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProyectoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void buscarProyectoInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/api/proyectos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void resumenCalculaElProgreso() throws Exception {
        mockMvc.perform(get("/api/proyectos/1/resumen"))
                .andExpect(status().isOk())
                 .andExpect(jsonPath("$.totalTareas").value(2))
                .andExpect(jsonPath("$.tareasCompletadas").value(1))
                .andExpect(jsonPath("$.estadoSalud").value("EN PROGRESO"));
    }

    @Test
    void crearProyectoIgnoraElIdEnviado() throws Exception {
        String json = """
                {
                  "id": 1,
                  "name": "Proyecto Nuevo",
                  "description": "x",
                  "createdAt": "2026-12-26"
                  }
                """;

        mockMvc.perform(post("/api/proyectos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(not(1)))
                .andExpect(jsonPath("$.name").value("Proyecto Nuevo"));
    }
}
