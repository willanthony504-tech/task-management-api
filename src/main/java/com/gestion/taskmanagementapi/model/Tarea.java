package com.gestion.taskmanagementapi.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Entity
@Table(name = "tareas")
public class Tarea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El título es obligatorio")
    @Size(max = 100, message = "El título no puede superar los 100 carácteres")
    private String title;
    private String description;

    @NotBlank(message = "El estado es obligatorio")
    @Pattern(regexp = "PENDIENTE|COMPLETADA", message = "El estado debe ser PENDIENTE o COMPLETADA")
    private String status;
    private LocalDate dueDate;

    // RELACIÓN: Muchas tareas pertenecen a UN proyecto
    @ManyToOne
    @JoinColumn(name = "proyecto_id") // Crea la llave foránea
    private Proyecto proyecto;

    public Tarea(){}

    public Tarea (String title, String description, String status, LocalDate dueDate, Proyecto proyecto){
        this.title = title;
        this.description = description;
        this.status = status;
        this.dueDate = dueDate;
        this.proyecto = proyecto;
    }

    // Getters
    public Long getId(){
        return id;
    }

    public String getTitle(){
        return title;
    }

    public String getDescription(){
        return description;
    }

    public String getStatus(){
        return status;
    }

    public LocalDate getDueDate(){
        return dueDate;
    }

    public Proyecto getProyecto(){return proyecto;}

    // Setters
    public void setId(Long id) {
        this.id = id;
    }
    
    public void setTitle(String title){
        this.title = title;
    }

    public void setDescription(String description){
        this.description = description;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public void setProyecto(Proyecto proyecto){this.proyecto = proyecto;}


}