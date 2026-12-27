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

Controladores, repositorios y entidades, con DTO de entrada y un manejador global de errores:

```
controller/   Recibe las peticiones HTTP y valida la entrada
dto/          Datos de entrada de las tareas (TareaRequest)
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
| PUT | `/api/tareas/{id}` | Actualiza titulo, descripcion, estado, fecha y (opcional) proyecto |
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
  "proyectoId": 1
}
```

## Validaciones

- `title` (tarea): obligatorio, maximo 100 caracteres.
- `status` (tarea): debe ser `PENDIENTE` o `COMPLETADA`.
- `dueDate`: fecha con formato `AAAA-MM-DD`.
- `proyectoId`: obligatorio al crear; opcional al actualizar. Debe existir.
- `name` (proyecto): obligatorio, maximo 100 caracteres.

El `id` lo asigna siempre la base de datos.

## Manejo de errores

Los errores de la API usan este formato JSON:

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
| 400 | Falla una validacion (detalle en `errors`), falta `proyectoId` al crear, o el JSON o la fecha no se pueden leer |
| 404 | El proyecto o la tarea buscada no existe |
| 409 | La operacion choca con datos existentes en la base de datos |

## Pruebas

```bash
./mvnw test
```

Las pruebas con MockMvc cubren:

- Proyectos: proyecto inexistente (404), calculo del resumen y creacion que ignora el `id` enviado.
- Tareas: creacion sin proyecto (400), con proyecto inexistente (404) y valida (200); actualizacion con proyecto inexistente (404) y fecha invalida (400).

## Mejoras previstas

- DTOs para proyectos y para las respuestas.
- Base de datos persistente (PostgreSQL) con perfiles de desarrollo y produccion.
- Dockerfile e integracion continua con GitHub Actions.
