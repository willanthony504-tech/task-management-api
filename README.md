# Task Management API

API REST para gestionar proyectos y sus tareas. Además del CRUD, calcula el **progreso y el estado de salud de cada proyecto**, con validaciones y respuestas de error uniformes.

## Tecnologias

- Java 17, Spring Boot 3.2 (Web, Data JPA, Validation)
- H2 (desarrollo y pruebas) y PostgreSQL (perfil `prod`)
- Maven, JUnit 5 y MockMvc
- Docker y GitHub Actions
- Swagger UI (springdoc-openapi)

## Arquitectura

```
controller/   Recibe las peticiones HTTP
dto/          Datos de entrada (TareaRequest, ProyectoRequest)
repository/   Acceso a datos con Spring Data JPA
model/        Entidades: Proyecto (1) ── (N) Tarea
exception/    Excepciones y GlobalExceptionHandler
```

## Como ejecutarlo

### Modo desarrollo (H2)

```bash
./mvnw spring-boot:run
```

En Windows: `.\mvnw.cmd spring-boot:run`. Carga datos de ejemplo y se reinicia al detenerlo.

### Con Docker y PostgreSQL (Docker Desktop)

Reemplaza `TU_CLAVE` por una contraseña propia.

```bash
docker run --name tareas-db -e POSTGRES_PASSWORD=TU_CLAVE -e POSTGRES_DB=tareas -p 5433:5432 -d postgres:17
docker build -t task-api .
docker run --name task-api -p 8080:8080 -e SPRING_PROFILES_ACTIVE=prod -e DB_URL=jdbc:postgresql://host.docker.internal:5433/tareas -e DB_USER=postgres -e DB_PASSWORD=TU_CLAVE task-api
```

Swagger UI: http://localhost:8080/swagger-ui.html

## Endpoints

| Metodo | Ruta | Descripcion |
|---|---|---|
| GET, POST | `/api/proyectos` | Lista o crea proyectos |
| GET, PUT, DELETE | `/api/proyectos/{id}` | Consulta, actualiza o elimina (con sus tareas) |
| GET | `/api/proyectos/{id}/tareas` | Tareas de un proyecto |
| GET | `/api/proyectos/{id}/resumen` | Progreso y estado de salud |
| GET, POST | `/api/tareas` | Lista o crea tareas |
| GET, PUT, DELETE | `/api/tareas/{id}` | Consulta, actualiza o elimina |
| GET | `/api/tareas/estado/{status}` | Filtra por estado |

### Crear una tarea

```json
{
  "title": "Disenar UI",
  "description": "Maquetado inicial",
  "status": "PENDIENTE",
  "dueDate": "2026-12-30",
  "proyectoId": 1
}
```

## Validaciones y errores

- `title` y `name`: obligatorios, maximo 100 caracteres.
- `status`: `PENDIENTE` o `COMPLETADA`.
- `dueDate`: formato `AAAA-MM-DD`.
- `proyectoId`: obligatorio al crear, opcional al actualizar.
- `id` y `createdAt`: los asigna el servidor.

| Codigo | Cuando ocurre |
|---|---|
| 400 | Datos invalidos o JSON ilegible |
| 404 | El proyecto o la tarea no existe |
| 409 | Conflicto con datos existentes |

## Pruebas

```bash
./mvnw test
```

GitHub Actions las ejecuta en cada push.

## Mejoras previstas

- DTOs para las respuestas.
- Docker Compose para levantar todo con un comando.
