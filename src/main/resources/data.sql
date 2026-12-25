INSERT INTO proyectos (name, description, created_at)
VALUES ('Proyecto Web', 'Desarrollo del sitio principal', '2026-12-17');

INSERT INTO tareas (title, description, status, due_date, proyecto_id)
VALUES ('Disenar UI', 'Maquetado inicial', 'PENDIENTE', '2026-12-25', 1);

INSERT INTO tareas (title, description, status, due_date, proyecto_id)
VALUES ('Crear Base de Datos', 'Tablas e H2 configuradas', 'COMPLETADA', '2026-12-20', 1);