# Barateando

API REST de gastos de viaje compartidos. Java 21, Spring Boot, Gradle, Spring Data JPA,
Spring Security con JWT (jjwt), Bean Validation, Lombok. Tests con JUnit, MockMvc y REST Assured.

## Cómo se trabaja en este proyecto

El proyecto se desarrolla con specs. La fuente de verdad está en `specs/`:

- `specs/001-login-jwt/`: login con JWT y autorización por participante (implementado).
- `specs/002-empaquetado/`: refactors y empaquetado para dejar el proyecto presentable (en curso).

Cada spec tiene `spec.md` (qué), `plan.md` (cómo y por qué) y `tasks.md` (pasos).

Reglas:

1. **Una tarea a la vez**, en el orden de `tasks.md`. Al terminar una, marcarla `[x]` y parar.
2. **Tests primero**: escribir el test que falla, el código mínimo para ponerlo en verde, y refactorizar.
3. **No avanzar con la suite en rojo.** Antes de marcar una tarea, ejecutar `./gradlew test` (en Windows: `gradlew.bat test`).
4. **No modificar specs ya implementados** (por ejemplo `001-login-jwt`) sin preguntar antes. Si algo no cuadra con el código, avisar y proponer el cambio.
5. **Un cambio, un commit**, con mensaje en español que diga qué se hizo (como el historial actual).
6. No subir secretos al repositorio (claves JWT, contraseñas de base de datos).

## Convenciones de código

- Paquete base `barateando`, organizado por capas: `web` (controller, dto, exception), `service`, `persistence` (entity, repository), `security`.
- Los controllers nunca exponen entidades: usan DTOs (`Request`, `Update`, `Dto`).
- Las reglas de negocio y de acceso viven en los services.
- Recurso inexistente o ajeno: `RecursoNoEncontradoException` (404), nunca 403.
- Dinero con `BigDecimal`.
- Nombres de dominio y mensajes en español.

## Sobre cómo ayudar

El objetivo es que el dueño del proyecto entienda y escriba el código. Primero guiar y explicar el porqué
de cada decisión; entregar el código completo solo si se pide.
