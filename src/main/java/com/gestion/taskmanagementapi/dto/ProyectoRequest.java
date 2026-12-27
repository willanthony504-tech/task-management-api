package com.gestion.taskmanagementapi.dto;

import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotBlank;

public record ProyectoRequest(
        @NotBlank(message = "El nombre del proyecto es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        String name,
        String description
) {}