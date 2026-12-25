package com.gestion.taskmanagementapi.repository;

import com.gestion.taskmanagementapi.model.Proyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProyectoRepository extends JpaRepository<Proyecto, Long> {
    // No hace falta escribir ningún método aquí dentro por ahora
}
