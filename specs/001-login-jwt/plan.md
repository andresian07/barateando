# Plan 001 — Login con JWT y autorización por participante

Basado en specs/001-login-jwt/spec.md (todos los RF deben quedar cubiertos).

## Archivos nuevos

- `security/JwtService.java`
  Genera y valida tokens JWT (HS256). Dos métodos: `generarToken(String email)`
  y `validarYObtenerEmail(String token)` (lanza excepción si el token es
  inválido o expiró). Cubre: RF-2, RF-6.

- `security/UsuarioDetailsService.java`
  Implementa `UserDetailsService` de Spring Security: busca un `UsuarioEntity`
  por email y lo envuelve en un `UserDetails`. Lo usa el login para validar
  password. Cubre: RF-2, RF-3, RF-4.

- `security/JwtAuthFilter.java`
  Filtro (`OncePerRequestFilter`) que corre en cada request: lee el header
  `Authorization: Bearer <token>`, lo valida con `JwtService`, y si es válido
  carga el usuario y lo deja en el `SecurityContext`. Si no hay header, deja
  pasar sin autenticar (Spring Security decide después si la ruta lo requiere).
  Cubre: RF-5, RF-6.

- `security/RestAuthenticationEntryPoint.java`
  Qué hace Spring Security cuando una ruta protegida recibe un request sin
  autenticar: por defecto redirige a una página de login HTML, que no tiene
  sentido en una API REST. Este componente reemplaza ese comportamiento por
  una respuesta JSON con 401. Cubre: RF-6.

- `security/AutenticacionUtil.java`
  Componente chico con un método `usuarioActual()` que lee el email del
  `SecurityContext` (lo puso `JwtAuthFilter`) y devuelve el `UsuarioEntity`
  correspondiente. Lo usan los services para saber "quién está pidiendo esto".
  Cubre: RF-7, RF-8, RF-9.

- `web/controller/AuthController.java`
  Expone `POST /barateando/login`. Recibe `LoginRequest` (email, password),
  usa `AuthenticationManager` para validar credenciales contra
  `UsuarioDetailsService`, y si son correctas devuelve `LoginResponse` con el
  JWT. Si fallan (password incorrecto O email inexistente), responde 401 con
  el mismo mensaje genérico en ambos casos. Cubre: RF-2, RF-3, RF-4.

- `web/dto/LoginRequest.java` — record (email, password).
- `web/dto/LoginResponse.java` — record (token).

## Archivos que se modifican

- `security/SecurityConfig.java`
  Se agrega el `SecurityFilterChain`: `/barateando/usuarios` (solo POST) y
  `/barateando/login` públicos, todo lo demás exige autenticación. Sesiones
  stateless (sin cookies), CSRF desactivado (no aplica sin sesión ni
  formularios), se registra `JwtAuthFilter` y `RestAuthenticationEntryPoint`.
  También se agrega el bean `AuthenticationManager` que necesita
  `AuthController`. Cubre: RF-1, RF-5, RF-6.

- `service/ViajeService.java`
  - `crear()`: agrega a `AutenticacionUtil.usuarioActual()` como participante
    del viaje recién creado. Cubre RF-7.
  - `get()`, `update()`, `delete()`: después de encontrar el viaje, si el
    usuario actual no está en `viaje.getParticipantes()`, lanza
    `RecursoNoEncontradoException` (la misma excepción que "no existe": así
    RF-8 sale gratis, reusando el `GlobalExceptionHandler` que ya existe).

- `service/GastoService.java` y `service/PresupuestoService.java`
  Mismo chequeo que en `ViajeService`, pero mirando `gasto.getViaje()` /
  `presupuesto.getViaje()` en vez del viaje directo. Cubre RF-9.

- `service/UsuarioService.java`
  `update()` y `eliminar()`: comparan el id del usuario encontrado con
  `AutenticacionUtil.usuarioActual().getId()`; si no coinciden, lanzan
  `RecursoNoEncontradoException` (mismo criterio que RF-8). Cubre RF-10.

- `src/main/resources/application.properties`
  Se agregan `jwt.secret` y `jwt.expiration-ms=3600000` (1 hora, RF-2/RNF).

## Decisiones técnicas

1. **Dónde se verifica "¿sos participante?"**: dentro de cada Service (no en
   el Controller ni en un filtro aparte). Alternativa descartada: un
   `@PreAuthorize` con una expresión SpEL por ruta — se descarta porque la
   regla depende de datos (participantes de un viaje) que SpEL no puede
   consultar sin escribir igual un método Java, así que es más claro
   escribirlo directo en el Service donde ya está la lógica de negocio.

2. **Identidad del usuario = email, no id**: el JWT guarda el email como
   "subject" porque es el dato que el usuario usa para loguearse. Alternativa
   descartada: guardar el id directamente en el token — se descarta porque
   complicaría invalidar tokens si un email cambia, y el email ya es único
   en la base (`UsuarioEntity`).

3. **Reusar `RecursoNoEncontradoException` para "no sos participante"**: en
   vez de crear una excepción nueva tipo `AccesoDenegadoException`, se reusa
   la que ya existe. Alternativa descartada: excepción nueva con status 403
   — se descarta porque la spec (RF-8/RF-9) pide explícitamente responder
   404, no 403, para no revelar que el recurso existe.

## Decisión: tests existentes

Ya existen tests de controller (`UsuarioControllerTest`, `ViajeControllerTest`,
etc.) escritos asumiendo que las rutas son públicas. Al activar el
`SecurityFilterChain`, esos tests van a empezar a fallar con 401, porque no
mandan token. Se decidió incluir su actualización como tarea propia (ver
tasks.md, T10), y elegir ahí entre `@WithMockUser` o un token real.

## Estrategia de tests
Tests de integración con `MockMvc` + `spring-security-test`, uno por RF:
registro público, login OK devuelve token, login con password incorrecto,
login con email inexistente (mismo mensaje que el anterior), request sin
token a ruta protegida (401), request con token a viaje ajeno (404), request
con token a viaje propio (200), creación de viaje agrega al creador como
participante.
