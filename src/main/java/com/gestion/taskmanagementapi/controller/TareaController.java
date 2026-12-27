package com.gestion.taskmanagementapi.controller;

import com.gestion.taskmanagementapi.exception.ResourceNotFoundException;
import com.gestion.taskmanagementapi.model.Proyecto;
import com.gestion.taskmanagementapi.model.Tarea;
import com.gestion.taskmanagementapi.repository.ProyectoRepository;
import com.gestion.taskmanagementapi.repository.TareaRepository;
import com.gestion.taskmanagementapi.dto.TareaRequest;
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
    public Tarea createTask(@Valid @RequestBody TareaRequest request){
        Long proyectoId = request.proyectoId();
        if (proyectoId == null) {
            throw new BadRequestException("Debes indicar el proyectoId");
        }

        Proyecto proyecto = proyectoRepository.findById(proyectoId)
                .orElseThrow(() -> new ResourceNotFoundException("Proyecto con id " + proyectoId + " no encontrado"));
        Tarea tarea = new Tarea(request.title(),request.description(), request.status(), request.dueDate(), proyecto);
        return tareaRepository.save(tarea);
    }


    // PUT
    @PutMapping("/{id}")
    public ResponseEntity<Tarea> updateTask(@PathVariable Long id, @Valid @RequestBody TareaRequest request) {
        return tareaRepository.findById(id)
                .map(existingTask -> {
                    existingTask.setTitle(request.title());
                    existingTask.setDescription(request.description());
                    existingTask.setStatus(request.status());
                    existingTask.setDueDate(request.dueDate());

                    Long proyectoId = request.proyectoId();
                    if (proyectoId != null) {   // si no llega, conserva el actual
                        Proyecto proyecto = proyectoRepository.findById(proyectoId)
                                .orElseThrow(() -> new ResourceNotFoundException("Proyecto con id " + proyectoId + " no encontrado"));
                        existingTask.setProyecto(proyecto);
                    }

                    return ResponseEntity.ok(tareaRepository.save(existingTask));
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

