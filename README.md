# Task Management API

API REST para gestionar proyectos y sus tareas. Además del CRUD, calcula el **progreso y el estado de salud de cada proyecto** (`/resumen`), con validaciones de datos y respuestas de error uniformes.

## Tecnologias

- Java 17+
- Spring Boot 3.2 (Spring Web, Spring Data JPA, Validation)
- H2 en memoria
- Maven (con Maven Wrapper)
- springdoc-openapi (Swagger UI)
- JUnit 5 y MockMvc

## Arquitectura

Patron de tres capas, mas un manejador global de errores:

```
controller/   Recibe las peticiones HTTP y valida la entrada
repository/   Acceso a datos con Spring Data JPA
model/        Entidades JPA: Proyecto (1) ── (N) Tarea
exception/    Excepciones propias y GlobalExceptionHandler
```

## Como ejecutarlo

```bash
./mvnw spring-boot:run
```

En Windows (PowerShell): `.\mvnw.cmd spring-boot:run`

| Recurso | URL |
|---|---|
| API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI (JSON) | http://localhost:8080/v3/api-docs |

Al iniciar se cargan datos de ejemplo desde `src/main/resources/data.sql` (un proyecto y dos tareas). Como la base es H2 en memoria, los datos se reinician cada vez que se detiene la aplicacion.

## Endpoints

### Proyectos

| Metodo | Ruta | Descripcion |
|---|---|---|
| GET | `/api/proyectos` | Lista los proyectos |
| GET | `/api/proyectos/{id}` | Obtiene un proyecto |
| POST | `/api/proyectos` | Crea un proyecto |
| PUT | `/api/proyectos/{id}` | Actualiza un proyecto |
| DELETE | `/api/proyectos/{id}` | Elimina un proyecto (y sus tareas) |
| GET | `/api/proyectos/{id}/tareas` | Lista las tareas de un proyecto |
| GET | `/api/proyectos/{id}/resumen` | Progreso y estado de salud del proyecto |

### Tareas

| Metodo | Ruta | Descripcion |
|---|---|---|
| GET | `/api/tareas` | Lista las tareas |
| GET | `/api/tareas/{id}` | Obtiene una tarea |
| GET | `/api/tareas/estado/{status}` | Filtra por estado, sin distinguir mayusculas |
| POST | `/api/tareas` | Crea una tarea asociada a un proyecto existente |
| PUT | `/api/tareas/{id}` | Actualiza titulo, descripcion, estado y fecha |
| DELETE | `/api/tareas/{id}` | Elimina una tarea |

### Ejemplo: resumen de un proyecto

`GET /api/proyectos/1/resumen`

```json
{
  "proyectoId": 1,
  "nombreProyecto": "Proyecto Web",
  "totalTareas": 2,
  "tareasCompletadas": 1,
  "tareasPendientes": 1,
  "porcentajeProgreso": "50.0%",
  "estadoSalud": "EN PROGRESO"
}
```

`estadoSalud` puede ser `SIN INICIAR`, `EN PROGRESO` o `COMPLETADO`.

### Ejemplo: crear una tarea

`POST /api/tareas`

```json
{
  "title": "Disenar UI",
  "description": "Maquetado inicial",
  "status": "PENDIENTE",
  "dueDate": "2026-12-25",
  "proyecto": { "id": 1 }
}
```

## Validaciones

- `Tarea.title`: obligatorio, maximo 100 caracteres.
- `Tarea.status`: debe ser `PENDIENTE` o `COMPLETADA`.
- `Tarea.proyecto`: obligatorio al crear, con un `id` de un proyecto existente.
- `Proyecto.name`: obligatorio, maximo 100 caracteres.

El `id` enviado al crear una tarea se ignora: lo asigna la base de datos.

## Manejo de errores

Todos los errores usan el mismo formato JSON:

```json
{
  "timestamp": "2026-12-25T17:00:00.000",
  "status": 404,
  "error": "Not Found",
  "message": "Proyecto con id 99 no encontrado",
  "path": "/api/tareas"
}
```

| Codigo | Cuando ocurre |
|---|---|
| 400 | Falla una validacion (el detalle por campo viene en `errors`), o falta el proyecto de la tarea |
| 404 | El proyecto o la tarea buscada no existe |
| 409 | La operacion choca con datos existentes en la base de datos |

## Pruebas

```bash
./mvnw test
```

Las pruebas con MockMvc cubren la creacion de tareas:

- Proyecto vacio: responde 400.
- Proyecto inexistente: responde 404.
- Caso valido: responde 200 y devuelve el proyecto real de la base de datos.

## Mejoras previstas

- Base de datos persistente (PostgreSQL) con perfiles de desarrollo y produccion.
- DTOs para separar los datos de entrada de las entidades.
- `dueDate` como `LocalDate` en lugar de `String`.
- Dockerfile e integracion continua con GitHub Actions.
