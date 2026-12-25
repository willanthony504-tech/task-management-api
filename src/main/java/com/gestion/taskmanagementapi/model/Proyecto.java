package com.gestion.taskmanagementapi.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "proyectos")
@JsonIgnoreProperties("tareas")
public class Proyecto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del proyecto es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
    private String name;
    private String description;
    private String createdAt;

    // Una lista para guardar todas las tareas que pertenecen a este proyecto
    @OneToMany(mappedBy = "proyecto", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties("proyecto")
    private List<Tarea> tareas = new ArrayList<>();

    // Constructor vacío (Obligatorio para JPA)
    public Proyecto() {}

    // Constructor con datos
    public Proyecto(String name, String description, String createdAt) {
        this.name = name;
        this.description = description;
        this.createdAt = createdAt;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public List<Tarea> getTareas(){return tareas;}

    public void setTareas(List<Tarea> tareas){this.tareas = tareas;}
}