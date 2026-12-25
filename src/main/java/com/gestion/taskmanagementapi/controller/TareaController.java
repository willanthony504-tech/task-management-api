package com.gestion.taskmanagementapi.controller;

import com.gestion.taskmanagementapi.exception.ResourceNotFoundException;
import com.gestion.taskmanagementapi.model.Proyecto;
import com.gestion.taskmanagementapi.model.Tarea;
import com.gestion.taskmanagementapi.repository.ProyectoRepository;
import com.gestion.taskmanagementapi.repository.TareaRepository;
import jakarta.validation.Valid;
import com.gestion.taskmanagementapi.exception.BadRequestException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("/api/tareas")
public class TareaController {
    private final TareaRepository tareaRepository;
    private final ProyectoRepository proyectoRepository;

    public TareaController(TareaRepository tareaRepository, ProyectoRepository proyectoRepository){
        this.tareaRepository = tareaRepository;
        this.proyectoRepository = proyectoRepository;
    }

    // GET
    @GetMapping
    public List<Tarea> getAll(){
        return tareaRepository.findAll();
    }


    @GetMapping("/{id}")
    public Tarea getById(@PathVariable Long id){
        return tareaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea con id " + id + " no encontrada"));
    }

    @GetMapping("/estado/{status}")
    public List<Tarea> getByStatus(@PathVariable String status){
        return tareaRepository.findByStatusIgnoreCase(status);
    }


    // POST
    @PostMapping
    public Tarea createTask(@Valid @RequestBody Tarea tarea){
        if (tarea.getProyecto() == null || tarea.getProyecto().getId() == null) {
            throw new BadRequestException("Debes indicar el proyecto de la tarea con su id, por ejemplo: \"proyecto\": { \"id\": 1 }");
        }

        Long proyectoId = tarea.getProyecto().getId();

        Proyecto proyecto = proyectoRepository.findById(proyectoId)
                .orElseThrow(() -> new ResourceNotFoundException("Proyecto con id " + proyectoId + " no encontrado"));

        tarea.setId(null);
        tarea.setProyecto(proyecto);
        return tareaRepository.save(tarea);
    }


    // PUT
    @PutMapping("/{id}")
    public ResponseEntity<Tarea> updateTask(@PathVariable Long id, @Valid @RequestBody Tarea taskDetails){
        return tareaRepository.findById(id)
                .map(existingTask ->{
            existingTask.setTitle(taskDetails.getTitle());
            existingTask.setDescription(taskDetails.getDescription());
            existingTask.setStatus(taskDetails.getStatus());
            existingTask.setDueDate(taskDetails.getDueDate());
            Tarea updated = tareaRepository.save(existingTask);
            return ResponseEntity.ok(updated);
        })
                .orElseThrow(() -> new ResourceNotFoundException("Tarea con id " + id + " no encontrada"));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id){
        if (!tareaRepository.existsById(id)){
            throw new ResourceNotFoundException("Tarea con id " + id + " no encontrada");
        }
        tareaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }



}

