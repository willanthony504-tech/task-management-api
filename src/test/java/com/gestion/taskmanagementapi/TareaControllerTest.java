package com.gestion.taskmanagementapi;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TareaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void crearTareaConProyectoVacioDevuelve400() throws Exception {
        String json = """
                {
                  "title": "Prueba",
                  "description": "x",
                  "status": "PENDIENTE",
                  "dueDate": "2026-12-30",
                  "proyecto": {}
                }
                """;

        mockMvc.perform(post("/api/tareas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void crearTareaConProyectoInexistenteDevuelve404() throws Exception {
        String json = """
                {
                  "title": "Prueba",
                  "description": "x",
                  "status": "PENDIENTE",
                  "dueDate": "2026-12-30",
                  "proyecto": { "id": 99 }
                }
                """;

        mockMvc.perform(post("/api/tareas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound());
    }

    @Test
    void crearTareaValidaDevuelve200YElProyectoReal() throws Exception {
        String json = """
            {
              "title": "Tarea nueva",
              "description": "x",
              "status": "PENDIENTE",
              "dueDate": "2026-12-30",
              "proyecto": { "id": 1 }
            }
            """;

        mockMvc.perform(post("/api/tareas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Tarea nueva"))
                .andExpect(jsonPath("$.proyecto.name").value("Proyecto Web"));
    }

    @Test
    void moverTareaAProyectoInexistenteDevuelve404() throws Exception {
        String json = """
            {
              "title": "Tarea actualizada",
              "description": "x",
              "status": "PENDIENTE",
              "dueDate": "2026-12-30",
              "proyecto": { "id": 99 }
            }
            """;

        mockMvc.perform(put("/api/tareas/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isNotFound());


    }

    @Test
    void ponerFechaInvalidaDevuelve400() throws Exception {
        String json = """
            {
              "title": "Tarea actualizada",
              "description": "x",
              "status": "PENDIENTE",
              "dueDate": "mañana",
              "proyecto": { "id": 1 }
            }
            """;

        mockMvc.perform(put("/api/tareas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());


    }
}
