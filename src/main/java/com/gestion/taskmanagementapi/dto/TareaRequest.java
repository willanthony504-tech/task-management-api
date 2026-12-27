package com.gestion.taskmanagementapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TareaRequest(
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 100, message = "El título no puede superar los 100 carácteres")
        String title,
        String description,

        @NotBlank(message = "El estado es obligatorio")
        @Pattern(regexp = "PENDIENTE|COMPLETADA", message = "El estado debe ser PENDIENTE o COMPLETADA")
        String status,
        LocalDate dueDate,

        Long proyectoId
) {}