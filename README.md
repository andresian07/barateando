# Barateando

API REST para gestionar gastos de viajes compartidos entre varios participantes:
crear viajes, agregar gastos y presupuestos, y ver un resumen de cuánto se gastó.

> **Estado del proyecto:** en desarrollo activo. Este README se actualiza a medida
> que avanzan las tareas de `specs/002-empaquetado/tasks.md`, así que siempre
> refleja lo que realmente se puede probar hoy, no el objetivo final.

## Tecnologías

- Java 21
- Spring Boot 4.1.1 (Web, Data JPA, Validation, Security)
- JWT (jjwt) para autenticación
- H2 en memoria (base de datos actual; PostgreSQL llegará con los perfiles `dev`/`prod`)
- Gradle
- Tests: JUnit, MockMvc, REST Assured

## Cómo ejecutar

Requiere Java 21.

```bash
./gradlew bootRun       # Linux/Mac
gradlew.bat bootRun      # Windows
```

La app levanta en `http://localhost:8080` con una base H2 en memoria (se reinicia
en cada arranque). No hace falta configurar nada más por ahora.

> Nota: todavía no hay perfiles `dev`/`prod` ni Docker Compose (son las tareas T4
> y T5 de `specs/002-empaquetado`); por ahora solo existe esta configuración única.

## Cómo correr los tests

```bash
./gradlew test           # Linux/Mac
gradlew.bat test          # Windows
```

Incluye tests unitarios de servicios y tests de integración end-to-end con REST
Assured (`RequisitosFuncionalesIntegrationTest`) que levantan el servidor real y
prueban los flujos completos vía HTTP.

## Autenticación

Todos los endpoints excepto registro (`POST /barateando/usuarios`) y login
(`POST /barateando/login`) requieren un token JWT en el header:

```
Authorization: Bearer <token>
```

Un usuario solo puede ver, modificar o borrar sus propios recursos (viajes,
gastos, presupuestos, su propia cuenta). Intentar acceder a un recurso de otro
usuario devuelve `404 Not Found` (no `403`, para no revelar que el recurso existe).

### Ejemplo: registro, login y creación de viaje

```bash
# 1. Registrarse
curl -X POST http://localhost:8080/barateando/usuarios \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Andres","email":"andres@gmail.com","password":"password123"}'

# 2. Login
curl -X POST http://localhost:8080/barateando/login \
  -H "Content-Type: application/json" \
  -d '{"email":"andres@gmail.com","password":"password123"}'
# devuelve: {"token":"<jwt>"}

# 3. Crear un viaje (usando el token del paso anterior)
curl -X POST http://localhost:8080/barateando/viajes \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <jwt>" \
  -d '{"nombre":"Roma 2026","destino":"Roma","fechaInicio":"2026-06-01","fechaFin":"2026-06-10"}'
```

También hay una colección de Postman lista para usar en [`postman/barateando.postman_collection.json`](postman/barateando.postman_collection.json).

## Endpoints

### Usuarios (`/barateando/usuarios`)

| Método | Ruta   | Descripción                         | Requiere token |
|--------|--------|--------------------------------------|-----------------|
| POST   | `/`    | Registrar usuario                    | No              |
| GET    | `/`    | Listar usuarios                      | Sí              |
| GET    | `/{id}`| Obtener usuario por id                | Sí              |
| PUT    | `/{id}`| Actualizar usuario (solo el propio)  | Sí              |
| DELETE | `/{id}`| Borrar usuario (solo el propio)      | Sí              |

### Login (`/barateando/login`)

| Método | Ruta | Descripción                  | Requiere token |
|--------|------|-------------------------------|-----------------|
| POST   | `/`  | Login, devuelve el JWT         | No              |

### Viajes (`/barateando/viajes`)

| Método | Ruta                               | Descripción                              |
|--------|-------------------------------------|--------------------------------------------|
| POST   | `/`                                  | Crear viaje                                 |
| GET    | `/`                                  | Listar los viajes propios                   |
| GET    | `/{id}`                              | Obtener un viaje propio                     |
| PUT    | `/{id}`                              | Actualizar un viaje propio                  |
| DELETE | `/{id}`                              | Borrar un viaje propio                      |
| POST   | `/{viajeId}/participantes/{usuarioId}` | Agregar un participante al viaje          |
| GET    | `/{id}/resumen`                      | Resumen de gastos del viaje                 |
| GET    | `/{id}/gastos`                       | Listar los gastos de un viaje               |

Todos los endpoints de viajes requieren token y solo operan sobre viajes propios
(donde el usuario autenticado es participante).

### Gastos (`/barateando/gastos`)

| Método | Ruta    | Descripción              |
|--------|---------|---------------------------|
| POST   | `/`     | Crear gasto                |
| GET    | `/`     | Listar gastos propios       |
| GET    | `/{id}` | Obtener un gasto propio     |
| PUT    | `/{id}` | Actualizar un gasto propio  |
| DELETE | `/{id}` | Borrar un gasto propio      |

### Presupuestos (`/barateando/presupuestos`)

| Método | Ruta    | Descripción                    |
|--------|---------|----------------------------------|
| POST   | `/`     | Crear presupuesto                 |
| GET    | `/`     | Listar presupuestos propios        |
| GET    | `/{id}` | Obtener un presupuesto propio      |
| PUT    | `/{id}` | Actualizar un presupuesto propio   |
| DELETE | `/{id}` | Borrar un presupuesto propio       |

## Qué falta (hoja de ruta)

El detalle vivo está en `specs/002-empaquetado/tasks.md`. En resumen, pendiente:

- Tests de integración para RF-11 y RF-12 (listados filtrados por usuario).
- Secreto del JWT por variable de entorno (hoy está en el código fuente).
- Perfiles `dev` (H2) y `prod` (PostgreSQL).
- Docker Compose (app + PostgreSQL).
- Swagger / OpenAPI.
- CI con GitHub Actions.
