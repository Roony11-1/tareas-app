# Tareas App

Gestor de proyectos y tareas con backend Java + Spring Boot y persistencia local en SQLite. La autenticación se implementa con **Spring Authorization Server** (OAuth 2.0) y **Spring OAuth2 Resource Server** en el mismo servicio.

## Estado actual

- Backend disponible en `tareas-service/` (API REST, seguridad OAuth2, migraciones Flyway).
- Frontend SPA (`tareas-web/`, React + TypeScript + Vite) planificado según [docs/gestion.md](docs/gestion.md); aún no está en el repositorio.

## Requisitos

- **JDK 25** (el `pom.xml` fija `release 25`; Maven Wrapper usa el `JAVA_HOME` actual).
- **Maven 3.10+** o usar el wrapper incluido (`mvnw` / `mvnw.cmd`).
- **Node.js + pnpm** (solo cuando se agregue el frontend).

En Windows/PowerShell, si el JDK 25 no es el predeterminado:

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot"
```

## Arranque del backend

```powershell
cd tareas-service
.\mvnw.cmd spring-boot:run
```

El servicio queda en `http://localhost:8080`. Al iniciar, Flyway aplica las migraciones (`V1`–`V12`) sobre `tareas-service/data/tareas.db` y se siembra el cliente OAuth2 público `tareas-web`.

### Variables de entorno

| Variable | Valor por defecto | Descripción |
| :--- | :--- | :--- |
| `SERVER_PORT` | `8080` | Puerto HTTP del backend. |
| `SPRING_DATASOURCE_URL` | `jdbc:sqlite:./data/tareas.db` | Ruta/URL del archivo SQLite. |
| `AUTH_JWT_SECRET` | Secreto Base64 de ejemplo | Clave HS256 (mínimo 32 bytes decodificados). **Cambiar en producción.** |
| `AUTH_ISSUER` | `http://localhost:8080` | Issuer OAuth2/JWT; debe coincidir con la URL pública del backend. |
| `AUTH_CLIENT_ID` | `tareas-web` | `client_id` del cliente OAuth2 público de la SPA. |
| `APP_ADMIN_USERNAME` / `APP_ADMIN_PASSWORD` | `admin` / `admin` | Administrador inicial que crea `AdminBootstrapRunner` al arrancar si no existe ningún `ADMIN`. Cambiar en producción. |

Los TTLs se configuran en `tareas-service/src/main/resources/application.yml` (`app.auth.token.access-token-ttl: 15m`, `refresh-token-ttl: 7d`).

## Autenticación (OAuth 2.0 con Spring Authorization Server)

- **Cliente:** `tareas-web`, público (`ClientAuthenticationMethod.NONE`, sin secreto), grants `refresh_token` y `password` (custom, uso interno del login propio), scopes `read`/`write`, `reuseRefreshTokens=false`.
- **Access token:** JWT HS256 con `sub = userId`, `username`, `role`, `authorities`, `uid`, `iss`, `exp`, `iat`, `jti`.
- **Refresh token:** opaco, persistido por SAS en `oauth2_authorization`; rota en cada renovación.
- **Revocación:** el `JwtDecoder` valida el issuer y consulta `OAuth2AuthorizationService` para rechazar access tokens revocados o inexistentes. El logout elimina la autorización OAuth2.

### Endpoints propios de la SPA (`/api/v1/auth/*`)

| Método y ruta | Autenticación | Request | Respuesta |
| :--- | :--- | :--- | :--- |
| `POST /api/v1/auth/register` | Pública | `{username, password, displayName?, email?}` | `201` `{id, username, displayName, email, role, status}` · `400` validación · `409` username duplicado |
| `POST /api/v1/auth/login` | Pública | `{username, password}` | `200` `{userId, accessToken, refreshToken, accessTokenExpiresAt}` · `401` credenciales inválidas |
| `POST /api/v1/auth/refresh` | Pública | `{refreshToken}` | `200` `{accessToken, refreshToken, accessTokenExpiresAt}` · `401` refresh inválido/expirado/rotado/revocado |
| `POST /api/v1/auth/logout` | `Authorization: Bearer <accessToken>` | `{refreshToken?, allSessions?}` (opcional) | `204` · `401` sin token o token revocado |

### Endpoints estándar de SAS

| Método y ruta | Descripción |
| :--- | :--- |
| `POST /oauth2/token` | Token endpoint OAuth 2.0; soporta `grant_type=refresh_token` con `client_id=tareas-web` sin secreto. |
| `GET /.well-known/oauth-authorization-server` | Metadata OAuth 2.0. |
| `GET /.well-known/openid-configuration` | Metadata OpenID Connect. |
| `GET /oauth2/jwks` | JWKS expuesto por SAS (los tokens de la app se validan con HS256 y `AUTH_JWT_SECRET`). |

Ejemplo de refresh por el endpoint estándar:

```powershell
$body = "grant_type=refresh_token&refresh_token=$refreshToken&client_id=tareas-web"
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/oauth2/token" `
  -ContentType "application/x-www-form-urlencoded" -Body $body
```

La reutilización de un refresh token ya rotado devuelve `401` en `/api/v1/auth/refresh` y `400 invalid_grant` en `/oauth2/token`.

### Endpoints de salud y documentación

- `GET /actuator/health` (público)
- `GET /swagger-ui.html` y `GET /v3/api-docs` (públicos)

## Base de datos y migraciones

Flyway en `tareas-service/src/main/resources/db/migration`:

| Migración | Contenido |
| :--- | :--- |
| `V1__create_auth_credentials.sql` | Credenciales (hash BCrypt). |
| `V2__create_auth_sessions.sql` | Legado de sesiones; la tabla permanece por historial pero ya no se usa. |
| `V3__create_users.sql` | Usuarios (`username` único, estado). |
| `V4__create_oauth2_registered_client.sql` | Clientes OAuth2 registrados de SAS. |
| `V5__create_oauth2_authorization.sql` | Autorizaciones y tokens OAuth2 de SAS. |
| `V6__create_oauth2_authorization_consent.sql` | Consentimientos OAuth2 de SAS. |
| `V7__add_user_profile_and_role.sql` | Perfil (`display_name`, `email`, `created_at`, `deleted_at`) y rol global en `users`. |
| `V8__create_projects.sql` | Proyectos (`status`, fechas, `created_by` FK a `users`, `deleted_at`) e índice por creador. |
| `V9__create_project_members.sql` | Miembros del proyecto (`project_id` FK, `user_id` FK, `role`, `joined_at`, `removed_at`, único `(project_id, user_id)`). |
| `V10__create_epics.sql` | Épicas (`project_id` FK, nombre, descripción, `deleted_at`) e índice por proyecto. |
| `V11__create_tasks.sql` | Tareas y subtareas (`project_id`, `epic_id`, `parent_task_id`, estado, prioridad, fechas, `deleted_at`) + asignados `task_assignees` con PK compuesta e índices. |
| `V12__create_milestones.sql` | Hitos (`project_id` FK, nombre, descripción, `due_date`, `deleted_at`) e índice por proyecto. |

El dominio de gestión se agrupa en el módulo `projects` (`src/main/java/.../projects/core/domain/models/{project,member,epic,task,milestone}`) con relaciones JPA internas; las referencias a `User` se guardan como `UUID` sin asociación cruzada. Todos los esquemas de dominio se crean en `V8`–`V12` según [docs/gestion.md](docs/gestion.md).

## Pruebas

```powershell
cd tareas-service
.\mvnw.cmd test
```

Para no tocar la base local durante pruebas o desarrollo, sobrescribir el datasource:

```powershell
.\mvnw.cmd test "-Dspring.datasource.url=jdbc:sqlite:C:/ruta/temporal/tareas-test.db"
```

## Documentación

- [docs/arquitectura.md](docs/arquitectura.md) — arquitectura, stack y diseño de autenticación OAuth2.
- [docs/especificacion-requerimientos-software.md](docs/especificacion-requerimientos-software.md) — especificación de requerimientos.
- [docs/gestion.md](docs/gestion.md) — tareas, criterios de aceptación y registro de avance.
