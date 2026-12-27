package com.gestion.taskmanagementapi.controller;

import com.gestion.taskmanagementapi.exception.BadRequestException;
import com.gestion.taskmanagementapi.exception.ResourceNotFoundException;
import com.gestion.taskmanagementapi.model.Proyecto;
import com.gestion.taskmanagementapi.repository.ProyectoRepository;
import com.gestion.taskmanagementapi.dto.ProyectoRequest;
import java.time.LocalDate;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.gestion.taskmanagementapi.model.Tarea;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/proyectos")
public class ProyectoController {

    private final ProyectoRepository proyectoRepository;

    // Constructor para inyectar el repositorio
    public ProyectoController(ProyectoRepository proyectoRepository) {
        this.proyectoRepository = proyectoRepository;
    }

    // GET
    @GetMapping
    public List<Proyecto> getAll() {
        return proyectoRepository.findAll();
    }

    @GetMapping("/{id}/tareas")
    public ResponseEntity<List<Tarea>>getTaskByproject(@PathVariable Long id){
        return proyectoRepository.findById(id)
                .map(p -> ResponseEntity.ok(p.getTareas()))
                .orElseThrow(() -> new ResourceNotFoundException("Proyecto con id " + id + " no encontrado"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Proyecto> getById(@PathVariable Long id) {
        return proyectoRepository.findById(id)
                .map(proyecto -> ResponseEntity.ok(proyecto))
                .orElseThrow(() -> new ResourceNotFoundException("Proyecto con id " + id + " no encontrado"));
    }

    @GetMapping("/{id}/resumen")
    public ResponseEntity<?> getResumeProject(@PathVariable Long id){
        return proyectoRepository.findById(id)
                .map(proyecto -> {
                    List<Tarea> tareas = proyecto.getTareas();
                    int total = tareas.size();

                    // Contamos cuántas tareas tiene el estado "COMPLETADA"
                    long completed = tareas.stream()
                            .filter(t -> "COMPLETADA".equalsIgnoreCase(t.getStatus()))
                            .count();

                    Long pending = total - completed;

                    // Calculamos el procentaje de avance
                    double progress = (total > 0) ? ((double) completed / total) * 100 : 0.0;

                    // Determinamos el estado del proyecto
                    String healthStatus = (progress == 100.0) ? "COMPLETADO" : (progress > 0 ? "EN PROGRESO" : "SIN INICIAR");

                    // Construimos la respuesta
                    Map<String, Object> resumen = new HashMap<>();
                    resumen.put("proyectoId", proyecto.getId());
                    resumen.put("nombreProyecto", proyecto.getName());
                    resumen.put("totalTareas", total);
                    resumen.put("tareasCompletadas", completed);
                    resumen.put("tareasPendientes", pending);
                    resumen.put("porcentajeProgreso", Math.round(progress * 100.0) / 100.0 + "%");
                    resumen.put("estadoSalud", healthStatus);

                    return ResponseEntity.ok(resumen);
                })
                .orElseThrow(() -> new ResourceNotFoundException("Proyecto con id " + id + " no encontrado"));
    }


    // POST
    @PostMapping
    public Proyecto createProject(@Valid @RequestBody ProyectoRequest request) {
        Proyecto proyecto = new Proyecto(
                request.name(),
                request.description(),
                LocalDate.now().toString()
        );
        return proyectoRepository.save(proyecto);
    }



    // PUT
    @PutMapping("/{id}")
    public ResponseEntity<Proyecto> updateProject(@PathVariable Long id,@Valid @RequestBody ProyectoRequest request) {
        return proyectoRepository.findById(id)
                .map(existingProject -> {
                    existingProject.setName(request.name());
                    existingProject.setDescription(request.description());

                    Proyecto updated = proyectoRepository.save(existingProject);
                    return ResponseEntity.ok(updated);
                })
                .orElseThrow(() -> new ResourceNotFoundException("Proyecto con id " + id + " no encontrado"));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        if (!proyectoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Proyecto con id " + id + " no encontrado");
        }
        proyectoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }



    }
