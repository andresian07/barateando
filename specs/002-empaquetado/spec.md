# Spec 002 — Empaquetado y calidad para presentar el proyecto

Estado: borrador

## Contexto y objetivo
La spec 001 dejó la API funcional y segura. Para poder mostrarla (GitHub, entrevistas)
faltan: un par de refactors que quitan duplicación y una consulta ineficiente, sacar el
secreto del JWT del código, una base de datos persistente, documentación de la API y un
README que permita levantar todo sin ayuda.

## Usuarios / actores
- Desarrollador que clona el repositorio y quiere ejecutarlo y probarlo.
- Reclutador o revisor que lee el README y la documentación de la API.

## Requisitos funcionales (EARS)

- RF-1: EL SISTEMA comprueba que el usuario actual es participante de un viaje en un único
  punto reutilizable, usado por `ViajeService`, `GastoService` y `PresupuestoService`.
- RF-2: CUANDO un usuario autenticado pide `GET /barateando/viajes`, `/gastos` o
  `/presupuestos`, EL SISTEMA obtiene solo los registros de sus viajes mediante consultas
  del repositorio, sin cargar todos los registros en memoria. El resultado visible no cambia
  respecto a RF-11 y RF-12 de la spec 001.
- RF-3: EL SISTEMA lee el secreto del JWT de una variable de entorno; si falta en el perfil
  de producción, la aplicación no arranca.
- RF-4: EL SISTEMA puede ejecutarse con PostgreSQL mediante un perfil `prod`, y los datos
  persisten entre reinicios.
- RF-5: EL SISTEMA puede ejecutarse con H2 en memoria mediante un perfil `dev` sin
  configuración adicional, y los tests siguen usando H2.
- RF-6: EL SISTEMA expone la documentación OpenAPI y una interfaz Swagger, con soporte para
  enviar el token JWT en las pruebas.
- RF-7: EL SISTEMA se levanta completo (aplicación + base de datos) con un único comando
  `docker compose up`.
- RF-8: EL REPOSITORIO incluye un README con descripción, tecnologías, cómo ejecutarlo,
  variables de entorno, lista de endpoints y cómo correr los tests.
- RF-9: CADA push a la rama principal ejecuta la suite de tests en CI.

## Requisitos no funcionales
- Ningún secreto real en el repositorio.
- Ninguna tarea rompe tests existentes: la suite pasa en verde al terminar cada una.
- Los refactors (RF-1, RF-2) no cambian el comportamiento observable de la API.

## Casos límite
- Un usuario sin viajes: los listados devuelven lista vacía, no error.
- Variable de entorno del secreto ausente en `dev` y en tests: usar un valor de prueba
  definido solo para esos perfiles.
- Base de datos PostgreSQL aún no disponible al arrancar la aplicación en Docker Compose:
  la aplicación espera (healthcheck) o reintenta.

## Fuera de alcance
- Migraciones con Flyway/Liquibase (se evalúan en una spec posterior).
- Paginación de listados.
- Refresh tokens, recuperación de contraseña y roles (siguen fuera, como en la spec 001).
- Despliegue en la nube (opcional, tras completar estas tareas).

## Criterios de finalización
- Todos los RF tienen un test o una verificación manual descrita en su tarea.
- `./gradlew test` en verde.
- `docker compose up` levanta la API y se puede hacer: registro → login → crear viaje →
  añadir gasto, con los datos persistiendo tras reiniciar.
- Un desconocido puede clonar el repo y ejecutarlo solo con el README.

## Dudas abiertas
- Versión de springdoc-openapi compatible con la versión de Spring Boot del proyecto
  (verificar antes de la tarea de Swagger).
- El endpoint para sumar participantes a un viaje existe, pero la spec 001 deja "invitar
  participantes" fuera de alcance: decidir si se documenta como parte del alcance actual.
