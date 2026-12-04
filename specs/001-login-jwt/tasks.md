# Tasks 001 — Login con JWT y autorización por participante

Basado en specs/001-login-jwt/plan.md. Una tarea a la vez: tests primero,
después el código, marcar y parar.

- [x] **T1. Configuración del secreto y expiración del JWT.** RNF (expiración)
  - Agregar `jwt.secret` y `jwt.expiration-ms=3600000` a `application.properties`.
  - Hecho cuando: el contexto de Spring arranca sin error y se puede leer
    ambos valores con `@Value` en un test mínimo.

- [x] **T2. `JwtService`: generar y validar tokens.** RF-2, RF-6
  - Tests primero: generar token y extraer el email correcto; token expirado
    lanza excepción; token con firma/formato inválido lanza excepción.
  - Hecho cuando: los tests unitarios de `JwtService` pasan.

- [x] **T3. `UsuarioDetailsService`: cargar usuario por email.** RF-2, RF-3, RF-4
  - Tests: email existente devuelve `UserDetails` con el password hasheado
    correcto; email inexistente lanza `UsernameNotFoundException`.
  - Hecho cuando: los tests pasan.

- [x] **T4. `RestAuthenticationEntryPoint`: 401 en JSON.** RF-6
  - Test: invocar el entry point y comprobar status 401 + body JSON (no HTML).
  - Hecho cuando: el test pasa.

- [x] **T5. `JwtAuthFilter`: autenticar desde el header.** RF-5, RF-6
  - Tests: request con token válido deja al usuario autenticado en el
    `SecurityContext`; request sin header no autentica a nadie (y no revienta);
    request con token inválido no autentica a nadie.
  - Hecho cuando: los tests pasan.

- [x] **T6. `SecurityConfig`: activar el `SecurityFilterChain`.** RF-1, RF-5, RF-6
  - Depende de T4 y T5 (los usa para configurarlos).
  - Tests con `MockMvc`: `POST /barateando/usuarios` sin token no da 401;
    `GET /barateando/viajes` sin token da 401; con token válido no da 401.
  - Hecho cuando: los tests pasan. (Nota: en este punto los tests *viejos*
    de los demás controllers van a empezar a fallar — es esperado, T12 los
    arregla.)

- [x] **T7. `AuthController` + login.** RF-2, RF-3, RF-4
  - Depende de T2 y T3.
  - Tests: login con credenciales correctas devuelve 200 y un token;
    password incorrecto devuelve 401 con mensaje genérico; email inexistente
    devuelve el mismo 401 genérico (comparar que el mensaje sea idéntico al
    caso anterior).
  - Hecho cuando: los tests pasan.

- [x] **T8. `AutenticacionUtil`: obtener el usuario actual.** (sin RF propio,
  lo usan T9, T10 y T11)
  - Test: con un `SecurityContext` simulado (email conocido), devuelve el
    `UsuarioEntity` correcto; sin autenticación, lanza una excepción clara.
  - Hecho cuando: el test pasa.

- [x] **T9. `ViajeService`: participante automático + chequeo de acceso.** RF-7, RF-8, RF-11
  - Depende de T8.
  - Tests: crear un viaje agrega al creador como participante; pedir/editar/
    borrar un viaje donde el usuario actual NO participa devuelve 404 (vía
    `RecursoNoEncontradoException`); donde SÍ participa, funciona normal;
    `getAll()` devuelve solo los viajes donde el usuario actual participa.
  - Hecho cuando: los tests pasan.

- [x] **T10. `UsuarioService`: solo podés tocar tu propia cuenta.** RF-10
  - Depende de T8.
  - Tests: actualizar/borrar tu propia cuenta funciona normal; actualizar/
    borrar la cuenta de otro usuario devuelve 404.
  - Hecho cuando: los tests pasan.

- [x] **T11. `GastoService` y `PresupuestoService`: mismo chequeo vía viaje.** RF-9, RF-12
  - Depende de T8 y T9 (reusa el mismo criterio de "es participante").
  - `GastoService` ya tiene el chequeo en `get`/`update`/`delete` (confirmado
    2026-11-23) — falta solo `getAll()` filtrado (RF-12).
  - `PresupuestoService` no tiene nada: falta inyectar `AutenticacionUtil` y
    agregar el chequeo en `get`/`update`/`delete`, más `getAll()` filtrado.
  - Tests: acceder a un gasto/presupuesto de un viaje ajeno devuelve 404; de
    un viaje propio funciona normal; `getAll()` de gastos y presupuestos
    devuelve solo los de viajes donde el usuario actual participa.
  - Hecho cuando: los tests pasan.

- [x] **T12. Actualizar los tests de controller existentes.** (sin RF nuevo,
  evita que T6 deje el build roto)
  - Decidir primero: `@WithMockUser` o generar un token real con `JwtService`
    en el setup de cada test.
  - Actualizar `UsuarioControllerTest`, `ViajeControllerTest`,
    `GastoControllerTest`, `PresupuestoControllerTest` para que autentiquen
    antes de cada request.
  - Hecho cuando: toda la suite de tests pasa en verde.
