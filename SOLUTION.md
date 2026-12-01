# Solución del proyecto Capgemini Test

## Arquitectura

El proyecto usa una arquitectura por capas con algunos elementos de puertos y adaptadores:

- **Controllers:** reciben y validan solicitudes HTTP (`controllers`).
- **Services:** coordinan reglas de negocio y persistencia (`services`).
- **Domain:** contiene las entidades y roles (`domain`).
- **Repositories:** acceso a PostgreSQL con Spring Data JPA (`repositories`).
- **Adapters:** comunicación HTTP con integraciones externas (`adapters`).
- **Application/config:** eventos de dominio y configuración técnica (`application`, `config`).

No se utilizo una arquitectura hexagonal estricta y las entidades de dominio utilizan JPA. Las interfaces `ExternalServices.DniValidator` y `ExternalServices.Notifier` permiten sustituir los adaptadores externos en pruebas.

## Patrones utilizados

- **Strategy:** `NotificationChannel` define el canal, `EmailNotificationChannel` y `SmsNotificationChannel` implementan las notificaciones por rol. `NotificationHttpAdapter` selecciona la estrategia registrada, evitando utilizar un `switch` central que tenga que modificarse por cada canal nuevo.
- **Adapter / Ports and Adapters:** `DniHttpAdapter` y los canales de notificación convierten las llamadas de la aplicación en solicitudes HTTP al MockServer. Las interfaces de `ExternalServices` desacoplan el servicio.
- **Domain Event y listener transaccional:** al guardar el usuario se publica `UserSavedEvent`. `UserNotificationHandler` escucha el evento después de confirmar la transacción (`AFTER_COMMIT`), para que la notificación no se envíe si falla el guardado.
- **Ejecución asíncrona:** las notificaciones se procesan con `@Async` y un `ThreadPoolTaskExecutor` limitado. Esto separa el tiempo de respuesta del envío, aunque su cola exista en memoria y no sea persistente.

## Pruebas cubiertas

Se verifica con `mvn test` y da como resultado **23 pruebas: 0 fallos y 0 errores**.

| Tipo | Cobertura |
|---|---|
| Unitarias (13) | Reglas de `UserService`, roles, ruteo de email/SMS y adaptador DNI (`PATCH`, respuesta 200 y rechazo 409), y comportamiento del listener de notificaciones. |
| Integración (2) | Persistencia y consulta por sala; verificación de email únicos aplicados por PostgreSQL. |
| Aceptación con Cucumber (7) | Alta y consulta de admin, alta de superadmin y SMS, nombre/email/rol/DNI inválidos y email duplicado sin distinguir mayúsculas. |
| Contexto de Spring (1) | Comprueba que la aplicación pueda iniciar su contexto. |

La prueba de unicidad con email únicos provoca intencionalmente un `SQLState 23505` para verificar la restricción de base de datos. El log de Hibernate puede mostrarlo como `ERROR`, aunque la prueba pase ya que se espera esa excepción.

## Iniciar los servicios

Desde la carpeta raíz del proyecto ejecutar:

```bash
docker compose -f docker/docker-compose.yml up --build
```

Compose inicia PostgreSQL, MockServer y Spring Boot. La aplicación espera el healthcheck de PostgreSQL y el arranque de MockServer. Para detener los servicios conservando los datos:

```bash
docker compose -f docker/docker-compose.yml down
```

Para ejecutar solo las pruebas solo se necesita PostgreSQL, no es necesario levantar el servicio `app` ni MockServer:

```bash
docker compose -f docker/docker-compose.yml up -d postgres
mvn test
```

## Swagger / OpenAPI

Con Spring Boot en ejecución:

- Swagger UI: <http://localhost:8080/swagger-ui/index.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>

La API de usuarios documentada expone:

- `POST /rooms/1/users`: crea un usuario y devuelve `201 Created` con el ID.
- `GET /rooms/1/users/{id}`: obtiene un usuario de la sala 1.
