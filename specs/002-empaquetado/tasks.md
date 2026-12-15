# Tasks 002 — Empaquetado y calidad para presentar el proyecto

Basado en specs/002-empaquetado/plan.md. Una tarea a la vez: tests primero,
después el código, marcar y parar. Antes de empezar: `./gradlew test` en verde.

- [x] **T0. Línea base.** (sin RF)
  - Ejecutar toda la suite y anotar el resultado.
  - Verificar si existe un test del caso límite de spec 001: token válido de un usuario
    borrado → 401. Si no existe, agregarlo aquí.
  - Hecho cuando: la suite pasa en verde (y el caso del token está cubierto).

- [ ] **T0.1. Cubrir RF-10, RF-11 y RF-12 de la spec 001 con REST Assured.** (sin RF propio)
  - Hoy esos tres requisitos solo tienen test unitario (`UsuarioServiceTest`,
    `ViajeServiceTest`, `GastoServiceTest`, `PresupuestoServiceTest`); falta el
    equivalente de integración en `RequisitosFuncionalesIntegrationTest`.
  - Tests a agregar: actualizar/borrar la cuenta de otro usuario vía HTTP → 404
    (RF-10, hecho); `GET /barateando/viajes` de un usuario con viajes propios y
    ajenos devuelve solo los propios (RF-11, hecho); igual para
    `GET /barateando/gastos` (hecho) y `GET /barateando/presupuestos`
    (RF-12, pendiente).
  - Hecho cuando: los tres tests nuevos pasan y la suite completa sigue en verde.

- [ ] **T1. Extraer la comprobación de participante.** RF-1
  - Crear `ViajeAcceso` y usarlo en `ViajeService`, `GastoService` y `PresupuestoService`.
  - Tests primero: test unitario de `ViajeAcceso` (participante pasa; no participante lanza
    `RecursoNoEncontradoException`). Los tests existentes de los tres servicios no deben cambiar.
  - Hecho cuando: los tests pasan y la comprobación existe en un solo lugar.

- [ ] **T2. `getAll()` por consulta de repositorio.** RF-2
  - Hacer primero `ViajeService`, luego `GastoService` y `PresupuestoService`.
  - Tests primero: tests de repositorio (no aparecen viajes de otros; usuario sin viajes →
    lista vacía). Los tests de integración existentes siguen en verde.
  - Hecho cuando: ningún `getAll()` usa `findAll()` y filtra en memoria.

- [ ] **T3. Secreto del JWT por variable de entorno.** RF-3
  - Test primero: el valor de `jwt.secret` se toma de la configuración de test.
  - Cambiar `application.properties` a `${JWT_SECRET}` y definir un valor para tests.
  - Agregar `.env.example` y `.env` en `.gitignore`.
  - Hecho cuando: la app no arranca sin la variable en `prod`, y los tests pasan.
  - Nota: el secreto actual ya estuvo en el historial de Git; si el repositorio es público,
    generar uno nuevo y no reutilizar el anterior.

- [ ] **T4. Perfiles `dev` y `prod`.** RF-4, RF-5
  - Crear `application-dev.properties` (H2) y `application-prod.properties` (PostgreSQL con
    variables de entorno). Los tests siguen en H2.
  - Hecho cuando: `dev` arranca sin configuración, `prod` conecta a PostgreSQL y la suite pasa.

- [ ] **T5. Docker Compose.** RF-7
  - `Dockerfile` de la aplicación y `docker-compose.yml` con PostgreSQL (healthcheck) y la API.
  - Hecho cuando: `docker compose up` levanta todo y se completa el flujo registro → login →
    crear viaje → añadir gasto; tras reiniciar los contenedores los datos siguen ahí.

- [ ] **T6. Swagger / OpenAPI.** RF-6
  - Verificar primero la versión de springdoc compatible con el Spring Boot del proyecto.
  - Agregar la dependencia, permitir las rutas de documentación en `SecurityConfig` y
    configurar el esquema de seguridad Bearer.
  - Test primero: las rutas de documentación no responden 401 sin token; las demás siguen
    protegidas.
  - Hecho cuando: `/swagger-ui/index.html` abre, se puede pegar el token y probar un endpoint.

- [ ] **T7. README.** RF-8
  - Descripción, tecnologías, cómo ejecutar (`dev` y Docker), variables de entorno,
    endpoints, tests. Incluir un ejemplo de registro, login y creación de viaje.
  - Hecho cuando: alguien ajeno puede ejecutar el proyecto siguiendo solo el README.

- [ ] **T8. CI con GitHub Actions.** RF-9
  - Workflow que ejecuta `./gradlew test` en cada push a la rama principal.
  - Hecho cuando: el workflow aparece en verde en GitHub.

- [ ] **T9. Cierre.** (sin RF)
  - Actualizar `Estado:` de las specs 001 y 002 a "implementado" y alinear numeración de
    tareas entre `plan.md` y `tasks.md` de la 001 (hoy el plan habla de T10 para los tests
    de controller y las tareas lo ponen en T12).
  - Resolver la duda abierta sobre el endpoint de participantes.
  - Quitar `Ejercicio.java` si ya no se usa.
  - Hecho cuando: los documentos reflejan el estado real del código.
