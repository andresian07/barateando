# Spec 001 — Login con JWT y autorización por participante

Estado: borrador

## Contexto y objetivo
Hoy todas las rutas de la API (`/barateando/usuarios`, `/viajes`, `/gastos`,
`/presupuestos`) están abiertas: cualquiera puede ver o modificar los datos de
cualquier usuario. Necesitamos que solo usuarios autenticados puedan usar la
API, y que cada quien solo pueda ver/editar los viajes (y lo que cuelga de
ellos: gastos, presupuestos) donde participa.

## Usuarios / actores
- Usuario registrado de barateando (participa de uno o más viajes).
- Invitado sin cuenta: solo puede registrarse o loguearse.

## Requisitos funcionales (EARS)

- RF-1: EL SISTEMA permite crear una cuenta mediante `POST /barateando/usuarios`
  sin estar autenticado.
- RF-2: CUANDO un usuario envía email y password correctos a
  `POST /barateando/login`, EL SISTEMA devuelve un token JWT válido por 1 hora.
- RF-3: SI el password es incorrecto, ENTONCES EL SISTEMA responde 401 con un
  mensaje genérico, sin indicar si el email existe o no.
- RF-4: SI el email no existe, ENTONCES EL SISTEMA responde el mismo 401
  genérico que RF-3 (evita enumeración de usuarios).
- RF-5: EL SISTEMA exige un token JWT válido en cualquier ruta que no sea
  `POST /barateando/usuarios` o `POST /barateando/login`.
- RF-6: SI el token falta, es inválido o expiró, ENTONCES EL SISTEMA responde
  401 en cualquier ruta protegida.
- RF-7: CUANDO se crea un viaje (`POST /barateando/viajes`), EL SISTEMA agrega
  automáticamente al usuario autenticado como participante de ese viaje.
- RF-8: SI un usuario autenticado pide, actualiza o borra un viaje del que NO
  es participante, ENTONCES EL SISTEMA responde 404 Not Found (no revela que
  el viaje existe).
- RF-9: EL SISTEMA aplica la misma regla de RF-8 a gastos y presupuestos,
  usando el viaje al que pertenecen para decidir si el usuario es participante.
- RF-10: SI un usuario autenticado intenta actualizar o borrar una cuenta de
  `/barateando/usuarios` que no es la suya, ENTONCES EL SISTEMA responde 404
  (mismo criterio que RF-8: no revela que la cuenta existe).
- RF-11: CUANDO un usuario autenticado pide `GET /barateando/viajes`, EL
  SISTEMA devuelve únicamente los viajes donde participa (no todos los viajes
  existentes).
- RF-12: EL SISTEMA aplica la misma regla de RF-11 a `GET /barateando/gastos`
  y `GET /barateando/presupuestos`: solo se devuelven los que pertenecen a
  viajes donde el usuario autenticado participa.

## Requisitos no funcionales
- El password se guarda siempre hasheado con BCrypt (ya implementado).
- El token JWT expira a la hora exacta de emitido (sin refresh token en esta
  versión).
- Las sesiones son stateless: el servidor no guarda estado de sesión entre
  requests, todo viaja en el token.

## Casos límite
- Token válido pero el usuario fue borrado después de emitirse: tratar como
  no autenticado (401) en la siguiente request que lo use.
- Usuario participante de un viaje intenta editar un gasto de OTRO viaje
  donde no participa: 404, igual que RF-8/RF-9.
- Token manipulado o con firma inválida: 401, igual que RF-6.

## Fuera de alcance
- Recuperación de contraseña ("olvidé mi password").
- Refresh tokens / renovación automática.
- Roles o permisos distintos entre participantes de un mismo viaje (todos
  los participantes tienen los mismos permisos sobre el viaje).
- Invitar participantes a un viaje ya creado (por ahora solo se suma el
  creador).

## Criterios de finalización
- Todos los RF tienen un test de integración que los cubre.
- Probado manualmente: registro → login → acceso a viaje propio (200) →
  acceso a viaje ajeno (404) → request sin token (401).

## Dudas abiertas
(ninguna por ahora — completar si surge algo durante la implementación)
