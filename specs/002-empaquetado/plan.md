# Plan 002 — Empaquetado y calidad para presentar el proyecto

Basado en specs/002-empaquetado/spec.md (todos los RF deben quedar cubiertos).

## Archivos nuevos

- `service/ViajeAcceso.java` (o nombre equivalente)
  Componente con un método tipo `verificarParticipante(ViajeEntity viaje)` que compara el
  usuario actual (`AutenticacionUtil`) con los participantes y lanza
  `RecursoNoEncontradoException` si no participa. Cubre: RF-1.

- `src/main/resources/application-dev.properties` y `application-prod.properties`
  `dev`: H2 en memoria, consola H2 habilitada. `prod`: PostgreSQL con URL, usuario y
  contraseña leídos de variables de entorno. Cubre: RF-4, RF-5.

- `Dockerfile` y `docker-compose.yml`
  Compose con un servicio PostgreSQL (con healthcheck) y la aplicación. Cubre: RF-7.

- `.env.example`
  Lista las variables necesarias sin valores reales. `.env` va en `.gitignore`. Cubre: RF-3, RF-7.

- `README.md`
  Descripción, tecnologías, cómo ejecutarlo (`dev` y Docker), variables de entorno,
  endpoints principales y tests. Cubre: RF-8.

- `.github/workflows/ci.yml`
  Ejecuta `./gradlew test` en cada push a la rama principal. Cubre: RF-9.

## Archivos que se modifican

- `service/ViajeService.java`, `GastoService.java`, `PresupuestoService.java`
  Reemplazar la comprobación repetida por `ViajeAcceso` (RF-1) y los `getAll()` por
  consultas de repositorio (RF-2).

- `persistence/repository/ViajeRepository.java`, `GastoRepository.java`,
  `PresupuestoRepository.java`
  Métodos de consulta por participante (por ejemplo `findByParticipantes_Id`, y para gasto y
  presupuesto por `viaje.participantes.id`). Cubre: RF-2.

- `src/main/resources/application.properties`
  Reemplazar el secreto escrito por `jwt.secret=${JWT_SECRET}`. Definir un valor de prueba
  solo para tests (por ejemplo en `src/test/resources`). Cubre: RF-3.

- `build.gradle`
  Agregar springdoc-openapi (versión compatible con el Spring Boot del proyecto). Cubre: RF-6.

- `security/SecurityConfig.java`
  Permitir sin token las rutas de documentación (`/v3/api-docs/**`, `/swagger-ui/**`).
  Cubre: RF-6.

## Decisiones técnicas

1. **Refactor antes que empaquetado.** Primero RF-1 y RF-2 con la suite existente como red
   de seguridad; si algo se rompe, se detecta antes de añadir infraestructura.
2. **Perfiles `dev` y `prod`** en vez de un solo archivo con todo: `dev` funciona sin
   instalar nada, `prod` usa PostgreSQL. Alternativa descartada: apuntar siempre a
   PostgreSQL, porque obliga a tener Docker para cualquier prueba rápida.
3. **Consultas derivadas de Spring Data** antes que `@Query` manual: son más cortas y se
   leen mejor. Si la consulta derivada resulta ilegible o ineficiente, pasar a `@Query`.
4. **Sin Flyway por ahora**: `ddl-auto` se mantiene. Se declara como fuera de alcance para
   no mezclar migraciones con el empaquetado.
5. **Secreto por variable de entorno** y no por archivo versionado, para que nunca esté en Git.

## Estrategia de tests
- RF-1 y RF-2: los tests existentes de servicios y de integración deben seguir en verde;
  agregar tests de repositorio para las nuevas consultas (viaje de otro usuario no aparece,
  usuario sin viajes devuelve lista vacía).
- RF-3: test que verifica que el secreto se lee de la propiedad configurada.
- RF-4 a RF-9: verificación manual descrita en cada tarea (arrancar con el perfil,
  `docker compose up`, abrir Swagger, ver CI en verde).
