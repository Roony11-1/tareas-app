# Gestión del proyecto — Tareas App

Documento de gestión y seguimiento del avance. Cada tarea es clickeable y tiene sus propios criterios de aceptación, también clickeables. Las tareas están desglosadas por **módulo backend**, **endpoint** y **pantalla frontend** para que cada ítem sea verificable de forma concreta.

- **Fuentes:** [Especificación de requerimientos de software](especificacion-requerimientos-software.md) · [Arquitectura y stack tecnológico](arquitectura.md)
- **Cómo usar:** marcar `- [x]` en la tarea y en cada criterio al cumplirlo. La tarea padre solo se marca completa cuando **todos** sus criterios están en `- [x]`.
- **Premarcado inicial (29-12-2026):** se premarcó `[x]` solo lo verificable en el código existente en el repo (backend `tareas-service`, módulos de auth/usuarios). Es evidencia de código, no de ejecución: no se corrió la aplicación ni existen tests del login todavía. Si algo no funciona al probarlo, basta con desmarcarlo.
- **Revisión (31-12-2026):** lista desglosada por módulo/endpoint/pantalla. Se detectó y **corrigió** el import de `RequestBody` en `AuthController` (ahora usa `org.springframework.web.bind.annotation.RequestBody`); T-15 queda pendiente solo de la prueba manual del endpoint.
- **Migración a Spring Authorization Server (31-12-2026):** se reemplazó la emisión/validación propia de JWT y la tabla `auth_sessions` por Spring Authorization Server (SAS) con persistencia JDBC en SQLite: cliente público `tareas-web`, emisión de access token JWT HS256 y refresh token opaco con rotación, validación de revocación contra `oauth2_authorization`, endpoints propios `/api/v1/auth/*` y endpoint estándar `/oauth2/token`. Flujos verificados manualmente por HTTP (registro, login, refresh propio y estándar, reutilización de refresh, logout y revocación). Las migraciones de dominio de T-06 se renumeraron a partir de `V8`.

---

## 0. Convenciones de diseño (contrato de referencia)

Esta sección define los nombres concretos que usan las tareas de las secciones siguientes. Si una tarea cambia una convención, debe actualizarse aquí.

### 0.1 Convenciones REST y errores

- **Base URL:** `/api/v1`. Todos los recursos protegidos requieren `Authorization: Bearer <accessToken>`.
- **Formato:** JSON; DTOs como `record` en `api/dto`; mappers manuales DTO ↔ entidad (sin entidades JPA en controllers).
- **IDs:** UUID en path (`@PathVariable UUID`). Recurso inexistente, eliminado lógicamente o de otro proyecto → **404**; recurso existente sin permiso → **403**.
- **Errores:** `ProblemDetail` (RFC 7807) con `type`, `title`, `status`, `detail`, `instance` y `traceId`; en validación se agrega `errors: [{field, message}]`.
- **Códigos:** `400` validación/entrada inválida · `401` no autenticado o token inválido/expirado/revocado · `403` autenticado sin permiso (incluye `ADMIN` en proyectos y `VIEWER` escribiendo) · `404` no existe/eliminado · `409` conflicto de regla de negocio (duplicado, último `OWNER`, épica con tareas, transición de estado inválida).
- **Estructura backend por módulo:** `io.github.roony11_1.tareas_service.<modulo>/{api,core/application/handlers,core/application/exceptions,core/domain/models,core/domain/repository,infrastructure/persistence}`. Módulos: `auth`, `users`, `projects`; el módulo `projects` agrupa en subpaquetes por agregado (`project`, `member`, `epic`, `task`, `milestone`) dentro de `projects/core/domain/models` el dominio de proyectos, miembros, épicas, tareas e hitos con relaciones JPA entre agregados; compartido en `shared/{config,infrastructure,web}`.
- **Referencias entre módulos:** las relaciones JPA (`@ManyToOne`/`@OneToMany`) solo se usan dentro del mismo módulo; las referencias a entidades de otro módulo (por ejemplo `User` desde `projects`) se persisten como `UUID` (`created_by`, `user_id`) sin asociación JPA cruzada.
- **Estructura frontend:** `tareas-web/src/modules/<modulo>/{pages,components,hooks,services}` para `auth`, `projects`, `epics`, `tasks`, `milestones`, `members`, `profile`, `admin`; compartido en `tareas-web/src/shared/{api,components,guards,hooks,types}`.

### 0.2 Enumerados

| Enum | Valores |
| :--- | :--- |
| `GlobalRole` | `ADMIN`, `USER` |
| `UserStatus` | `ACTIVE`, `DISABLED` |
| `ProjectStatus` | `PLANNED`, `IN_PROGRESS`, `PAUSED`, `COMPLETED`, `ARCHIVED` |
| `ProjectRole` | `OWNER`, `COORDINATOR`, `COLLABORATOR`, `VIEWER` |
| `TaskStatus` | `PENDING`, `IN_PROGRESS`, `IN_REVIEW`, `COMPLETED`, `CANCELLED` |
| `TaskPriority` | `LOW`, `MEDIUM`, `HIGH`, `URGENT` |

### 0.3 Matriz de permisos

**Roles globales**

| Ámbito | `ADMIN` | `USER` |
| :--- | :--- | :--- |
| `/api/v1/admin/**` | Permitido | 403 |
| `/api/v1/projects/**` (y subrecursos) | 403 siempre | Según rol de proyecto |
| `/api/v1/users/me` | Permitido | Permitido |
| Ser miembro de un proyecto | Prohibido (409 al intentar agregarlo) | Permitido |

**Roles de proyecto** (✓ permitido, ✗ 403)

| Acción | `OWNER` (Propietario) | `COORDINATOR` (Coordinador) | `COLLABORATOR` (Colaborador) | `VIEWER` (Observador) |
| :--- | :---: | :---: | :---: | :---: |
| Ver proyecto, miembros, progreso | ✓ | ✓ | ✓ | ✓ |
| Editar proyecto (info/estado/fechas) | ✓ | ✗ | ✗ | ✗ |
| Eliminar proyecto (lógica/definitiva) | ✓ | ✗ | ✗ | ✗ |
| Agregar/retirar miembros y cambiar roles | ✓ | ✗ | ✗ | ✗ |
| Ver épicas, tareas, subtareas, hitos | ✓ | ✓ | ✓ | ✓ |
| Crear/editar/eliminar épicas | ✓ | ✓ | ✓ | ✗ |
| Crear/editar tareas y subtareas | ✓ | ✓ | ✓ | ✗ |
| Eliminar tareas y subtareas | ✓ | ✓ | ✗ | ✗ |
| Cambiar estado de tarea | ✓ (cualquiera) | ✓ (cualquiera) | ✓ (solo tareas asignadas a él) | ✗ |
| Modificar asignados de tarea | ✓ | ✓ | ✗ | ✗ |
| Crear/editar/eliminar hitos | ✓ | ✓ | ✗ | ✗ |

- Debe existir **siempre al menos un `OWNER` activo** por proyecto (retirar, degradar o eliminar al último → 409).
- `ADMIN` no puede ser miembro ni participar en proyectos; la regla se valida en backend, no solo en UI.

### 0.4 Transiciones de estado de tarea

| Desde | Hacia (permitidos) |
| :--- | :--- |
| `PENDING` | `IN_PROGRESS`, `CANCELLED` |
| `IN_PROGRESS` | `IN_REVIEW`, `PENDING`, `CANCELLED` |
| `IN_REVIEW` | `COMPLETED`, `IN_PROGRESS`, `CANCELLED` |
| `COMPLETED` | `IN_PROGRESS` (reapertura) |
| `CANCELLED` | `PENDING` (reapertura) |

Cualquier otra transición → **409**. El estado inicial al crear una tarea/subtarea es `PENDING`.

### 0.5 Índice de endpoints

| Módulo | Método y ruta | Tarea |
| :--- | :--- | :--- |
| Auth | `POST /api/v1/auth/login` | T-15 |
| Auth | `POST /api/v1/auth/register` | T-18 |
| Auth | `POST /api/v1/auth/refresh` | T-16 |
| Auth | `POST /api/v1/auth/logout` | T-17 |
| Auth (SAS) | `POST /oauth2/token` · `GET /.well-known/oauth-authorization-server` · `GET /.well-known/openid-configuration` · `GET /oauth2/jwks` | T-08, T-16 |
| Usuarios | `GET /api/v1/users/me` · `PATCH /api/v1/users/me` · `PUT /api/v1/users/me/password` | T-19 |
| Admin | `GET /api/v1/admin/users` · `GET /api/v1/admin/users/{userId}` · `PATCH .../status` · `PATCH .../role` · `DELETE .../{userId}` | T-20 |
| Proyectos | `GET/POST /api/v1/projects` · `GET/PATCH/DELETE /api/v1/projects/{projectId}` · `DELETE .../permanent` | T-21, T-22 |
| Progreso | `GET /api/v1/projects/{projectId}/progress` | T-29 |
| Miembros | `GET/POST /api/v1/projects/{projectId}/members` · `PATCH/DELETE .../members/{userId}` · `GET .../members/progress` | T-23, T-27 |
| Épicas | `GET/POST /api/v1/projects/{projectId}/epics` · `GET/PATCH/DELETE /api/v1/projects/{projectId}/epics/{epicId}` · `DELETE .../permanent` | T-24 |
| Tareas | `GET/POST /api/v1/projects/{projectId}/tasks` · `GET/PATCH/DELETE /api/v1/projects/{projectId}/tasks/{taskId}` · `DELETE .../permanent` · `PATCH .../status` · `PUT .../assignees` | T-25, T-27 |
| Subtareas | `GET/POST /api/v1/projects/{projectId}/tasks/{taskId}/subtasks` · `PATCH/DELETE /api/v1/projects/{projectId}/tasks/{taskId}/subtasks/{subtaskId}` | T-26 |
| Hitos | `GET/POST /api/v1/projects/{projectId}/milestones` · `PATCH/DELETE /api/v1/projects/{projectId}/milestones/{milestoneId}` · `DELETE .../permanent` | T-28 |
| Actuator | `GET /actuator/health` (público) | T-12 |

### 0.6 Índice de pantallas (frontend)

| Ruta | Pantalla / componente | Rol que accede | Tarea |
| :--- | :--- | :--- | :--- |
| `/login` | `LoginPage` | Público | T-36 |
| `/register` | `RegisterPage` | Público | T-36 |
| `/` | Redirección por rol | Autenticado | T-31, T-37 |
| `/projects` | `ProjectsPage` | `USER` | T-37 |
| `/projects/:projectId` | `ProjectDashboardPage` (tab Resumen) | Miembro del proyecto | T-38 |
| `/projects/:projectId/tasks` | `TasksPage` (lista/board + filtros) | Miembro del proyecto | T-39 |
| `/projects/:projectId/tasks/:taskId` | `TaskDetailPage` (detalle + subtareas) | Miembro del proyecto | T-39 |
| `/projects/:projectId/epics` | `EpicsPage` (tab Épicas) | Miembro del proyecto | T-38 |
| `/projects/:projectId/milestones` | `MilestonesPage` (tab Hitos) | Miembro del proyecto | T-38 |
| `/projects/:projectId/settings` | `ProjectSettingsPage` (General + Miembros) | Solo `OWNER` | T-40 |
| `/profile` | `ProfilePage` | Autenticado | T-42 |
| `/admin/users` | `AdminUsersPage` | Solo `ADMIN` | T-41 |
| `*` | `NotFoundPage` / `ForbiddenPage` | Público/autenticado | T-31 |

---

## 1. Base del proyecto e infraestructura

- [x] **T-01 · Proyecto backend Spring Boot (infraestructura)**
  - [x] Java 25 LTS y Spring Boot 4.2.1 como starter padre (`tareas-service/pom.xml`)
  - [x] Dependencias principales agregadas: WebMVC, Data JPA, Validation, Actuator, Spring Security, OAuth2 Resource Server, OAuth2 Authorization Server, springdoc-openapi, Flyway, SQLite JDBC y Hibernate Community Dialects
  - [x] Clase principal `TareasServiceApplication` ejecutable
  - [x] Maven Wrapper presente (`mvnw` / `mvnw.cmd` en `tareas-service/`)

- [ ] **T-02 · Estructura del repositorio (monorepo backend + frontend)**
  - [x] Backend creado en `tareas-service/`
  - [ ] Frontend creado en `tareas-web/` (Vite + React 19 + TypeScript + pnpm)
  - [ ] Estructura frontend por módulos: `src/modules/{auth,projects,epics,tasks,milestones,members,profile,admin}` y `src/shared/{api,components,guards,hooks,types}`
  - [ ] `README.md` raíz con requisitos (JDK 25, Maven, Node, pnpm), arranque backend (`./mvnw spring-boot:run`), arranque frontend (`pnpm dev`), variables de entorno (`AUTH_JWT_SECRET`, ruta SQLite, credenciales del admin inicial)
  - [x] Repositorio Git inicializado (rama `main`)
  - [ ] Flujo Git/GitHub en uso: ramas `dev` y `feature/*` según arquitectura

## 2. Persistencia y base de datos

- [x] **T-03 · SQLite embebido + JPA configurados**
  - [x] Datasource SQLite en archivo local (`jdbc:sqlite:./data/tareas.db`), sin servidor de BD externo
  - [x] Driver `org.sqlite.JDBC` y dialecto Hibernate Community para SQLite
  - [x] `ddl-auto: validate` (Flyway es la fuente de verdad del esquema, sin `ddl-auto=update`)
  - [x] `open-in-view: false` y puerto local 8080 (`application.yml`)

- [x] **T-04 · Esquema inicial de auth y usuarios con Flyway**
  - [x] Flyway habilitado con migraciones en `classpath:db/migration`
  - [x] `V1__create_auth_credentials.sql`: tabla `auth_credentials` con `password_hash` (sin contraseñas en texto plano)
  - [x] `V2__create_auth_sessions.sql`: legacy; la tabla `auth_sessions` se conserva por historial de Flyway pero ya no la usa la autenticación (reemplazada por las tablas de SAS)
  - [x] `V3__create_users.sql`: tabla `users` con `username` único y `status`
  - [x] `V4__create_oauth2_registered_client.sql`: clientes OAuth2 registrados (`oauth2_registered_client`) para SAS
  - [x] `V5__create_oauth2_authorization.sql`: autorizaciones, access/refresh tokens y metadatos (`oauth2_authorization`) para SAS
  - [x] `V6__create_oauth2_authorization_consent.sql`: consentimientos OAuth2 (`oauth2_authorization_consent`) para SAS
  - [x] `V7__add_user_profile_and_role.sql`: perfil y rol global en `users` (`role`, `display_name`, `email`, `created_at`, `deleted_at`)

- [x] **T-05 · Entidades y repositorios JPA de auth/usuarios**
  - [x] Entidad `StoredCredentials` (`user_id`, `password_hash`) y repositorio JPA
  - [x] Persistencia OAuth2 delegada en SAS: `JdbcRegisteredClientRepository`, `JdbcOAuth2AuthorizationService` y `JdbcOAuth2AuthorizationConsentService` (se eliminaron `AuthSession` e `IAuthSessionRepository`)
  - [x] Entidad `User` con `username` único, estado `ACTIVE` / `DISABLED`, rol global `GlobalRole` (`ADMIN` / `USER`) y perfil, y repositorio con búsqueda por username
  - [x] `IUserIdentityProvider` resuelve la identidad del usuario (id, username, estado, rol) para la emisión de tokens y validaciones

- [ ] **T-06 · Migraciones y entidades de los módulos de dominio**
  - [x] `V7__add_user_profile_and_role.sql`: agrega a `users` las columnas `role` (`ADMIN`/`USER`, NOT NULL DEFAULT `'USER'`), `display_name`, `email` (único, nullable), `created_at`, `deleted_at`; amplía entidad `User` y crea enum `GlobalRole`
  - [x] `V8__create_projects.sql`: tabla `projects` (`id`, `name`, `description`, `status`, `start_date`, `due_date`, `created_by`, `created_at`, `updated_at`, `deleted_at`) + entidad `Project` (relación JPA `@OneToMany` con `ProjectMember`, `Epic`, `Task` y `Milestone`; `created_by` como `UUID` de `User` sin asociación cruzada) y enum `ProjectStatus`
  - [x] `V9__create_project_members.sql`: tabla `project_members` (`id`, `project_id` FK, `user_id` FK, `role`, `joined_at`, `removed_at`, UNIQUE `(project_id, user_id)`) + entidad `ProjectMember` (relación JPA `@ManyToOne` con `Project`; `user_id` como `UUID` de `User`) y enum `ProjectRole`; las entidades viven en subpaquetes por agregado dentro de `projects/core/domain/models`
  - [x] `V10__create_epics.sql`: tabla `epics` (`id`, `project_id` FK, `name`, `description`, `created_at`, `updated_at`, `deleted_at`) + entidad `Epic` (relaciones JPA con `Project` y `Task`)
  - [x] `V11__create_tasks.sql`: tabla `tasks` (`id`, `project_id` FK, `epic_id` FK nullable, `parent_task_id` FK nullable autorreferencia, `title`, `description`, `status`, `priority`, `start_date`, `due_date`, `created_at`, `updated_at`, `deleted_at`) + tabla `task_assignees` (`task_id` FK, `user_id` FK, `assigned_at`, PK compuesta) + entidades `Task` (relaciones JPA con `Project`, `Epic`, tarea padre/subtareas y `TaskAssignee`) y `TaskAssignee` (relación JPA con `Task`; `user_id` como `UUID` de `User`) y enums `TaskStatus`/`TaskPriority` (subtareas = filas de `tasks` con `parent_task_id`, un solo nivel)
  - [x] `V12__create_milestones.sql`: tabla `milestones` (`id`, `project_id` FK, `name`, `description`, `due_date`, `created_at`, `updated_at`, `deleted_at`) + entidad `Milestone` (relación JPA con `Project`)
  - [ ] Repositorios JPA por agregado con consultas de registros activos (`deleted_at IS NULL`, `removed_at IS NULL`)
  - [x] Índices en `project_id` (epics, tasks, milestones), `parent_task_id`, `epic_id`, `task_assignees.user_id`, `projects.created_by` y `project_members`

- [ ] **T-07 · Eliminación lógica y definitiva (entidades de dominio)**
  - [ ] Columnas `deleted_at` en `projects`, `epics`, `tasks` y `milestones` (incluidas en T-06)
  - [ ] Todas las consultas de registros activos excluyen los eliminados lógicamente sin borrar filas (trazabilidad)
  - [ ] Eliminación lógica en cascada del proyecto: épicas, tareas/subtareas, hitos y miembros (`removed_at`) quedan ocultos y bloqueados (404)
  - [ ] Propiedad `app.retention.days` (por defecto 30) configurable por entorno y expuesta en `application.yml`
  - [ ] Endpoints manuales `DELETE .../permanent` (proyecto, épica, tarea, subtarea, hito): 204 solo si `now >= deleted_at + retención`; si no, 409
  - [ ] Job programado `PurgeDeletedRecordsJob` (`@Scheduled` diario) que borra definitivamente registros con `deleted_at` vencido y sus filas hijas
  - [ ] Tests de repositorio: registros eliminados lógicamente no aparecen en consultas activas y sí tras el purgado

## 3. Backend — plataforma compartida y seguridad

- [x] **T-08 · Spring Security stateless con Spring Authorization Server y Resource Server**
  - [x] Cadena SAS (`@Order(1)`) para los endpoints OAuth2 (`/oauth2/**`, `/.well-known/**`) con `OAuth2AuthorizationServerConfigurer` y CSRF deshabilitado solo en esos endpoints
  - [x] Cadena de API (`@Order(2)`) stateless con OAuth2 Resource Server JWT (`oauth2ResourceServer().jwt()`); form login, HTTP Basic y logout de sesión deshabilitados
  - [x] Por defecto todo requiere autenticación; solo se permiten sin token `POST /api/v1/auth/login`, `POST /api/v1/auth/register`, `POST /api/v1/auth/refresh` y Swagger/OpenAPI/Actuator health

- [x] **T-09 · Configuración JWT y SAS (issuer, secreto, TTLs)**
  - [x] `JwtEncoder`/`JwtDecoder` Nimbus con HS256 y secreto configurable por `AUTH_JWT_SECRET` (mínimo 32 bytes validado al arrancar)
  - [x] Issuer configurable por `AUTH_ISSUER` (por defecto `http://localhost:8080`), validado por `JwtDecoder` y usado por `AuthorizationServerSettings`
  - [x] Access token JWT de 15 min y refresh token opaco de 7 días configurados en `app.auth.token.*` y aplicados al cliente `tareas-web` (`reuseRefreshTokens=false`)
  - [x] `OAuth2TokenGenerator` de SAS (`JwtGenerator` + `OAuth2RefreshTokenGenerator`) con customizer que emite `sub = userId`, `username`, `role` y `authorities`
  - [x] Validación de revocación en cada petición: `OAuth2TokenValidator<Jwt>` consulta `OAuth2AuthorizationService.findByToken(token, ACCESS_TOKEN)` y rechaza tokens revocados/inexistentes

- [x] **T-10 · Hash de contraseñas con BCrypt**
  - [x] `BCryptPasswordEncoder` con costo 12 (`PasswordEncoderConfig`)
  - [x] `PasswordHasher.hash()` y `verify()` con `PasswordEncoder`, tolerantes a nulos/vacíos
  - [x] Nunca se guarda la contraseña en texto plano (solo `password_hash`)

- [x] **T-11 · CORS para el frontend**
  - [x] Orígenes, métodos y headers permitidos, headers expuestos y `allowCredentials`
  - [x] `maxAge` de 3600s y configuración aplicada a `/**` e integrada con Spring Security

- [ ] **T-12 · Actuator y OpenAPI/Swagger**
  - [x] Dependencia de Spring Boot Actuator agregada
  - [x] Dependencia de springdoc-openapi (UI WebMVC) agregada
  - [x] Rutas `/swagger-ui/**` y `/v3/api-docs/**` permitidas en `SecurityConfig`
  - [ ] `application.yml`: `management.endpoints.web.exposure.include: health,info` y `management.endpoint.health.show-details: never`
  - [ ] `GET /actuator/health` permitido sin token en `SecurityConfig` y verificado (`{"status":"UP"}`)
  - [ ] `OpenApiConfig` con metadatos de la API y esquema de seguridad `bearerAuth` (JWT) para probar endpoints protegidos desde Swagger UI
  - [ ] Anotaciones `@Tag`/`@Operation` en los controllers de todos los módulos

- [ ] **T-13 · Validación de entradas en endpoints**
  - [x] Dependencia Spring Validation agregada
  - [x] DTOs `record` con Jakarta Validation para auth: `LoginRequest`, `RegisterRequest` (username 3–50 `[a-zA-Z0-9._-]`, password 8–72, email válido), `RefreshTokenRequest`, `LogoutRequest`
  - [ ] DTOs `record` con Jakarta Validation en el resto de endpoints: perfil, proyectos, miembros, épicas, tareas, subtareas, hitos y admin
  - [x] Reglas concretas de auth: `username` 3–50 con `[a-zA-Z0-9._-]`, `password` 8–72, `@Size` máxima; falta fechas ISO-8601 y path UUID en módulos de dominio
  - [ ] Validaciones de dominio en capa de aplicación: `dueDate >= startDate`, épica del mismo proyecto, asignados miembros activos del proyecto, subtarea de un solo nivel
  - [x] Respuesta 400 con `errors: [{field, message}]` por campo inválido
  - [x] JSON malformado o tipo incorrecto → 400 con mensaje genérico, sin detalles técnicos (RNF-4.3)

- [ ] **T-14 · Manejo global de errores (backend)**
  - [x] Excepciones de dominio: `InvalidCredentialsException` (401), `InvalidTokenException` (401), `UsernameAlreadyExistsException` (409); faltan `ResourceNotFoundException` (404), `ForbiddenOperationException` (403) y `ConflictException` (409)
  - [x] `@RestControllerAdvice GlobalExceptionHandler` con `ProblemDetail` (RFC 7807), `errors[]` para validación y mapeo de excepciones de integridad/JSON malformado a 409/400
  - [ ] `AuthenticationEntryPoint` y `AccessDeniedHandler` propios que devuelven 401/403 en JSON con el mismo formato (token ausente/expirado/inválido/revocado y acceso denegado)
  - [ ] Respuestas sin stack traces, SQL ni nombres de tablas; log interno con traza y `traceId` incluido en la respuesta
  - [ ] Tests del handler global para 400, 401, 403, 404 y 409

## 4. Backend — autenticación, usuarios y administración (RF-1, RF-9)

- [x] **T-15 · Login de usuario (RF-1.1, RNF-1.1, RNF-1.2)**
  - [x] Endpoint `POST /api/v1/auth/login` que recibe `{username, password}` (`LoginRequest`)
  - [x] `AuthenticateHandler` autentica con `AuthenticationManager` (`DaoAuthenticationProvider` + `UserDetailsServiceImpl`): usuario existente/activo y contraseña contra hash BCrypt (usuario inactivo → 401)
  - [x] Emite tokens con `TokenIssuanceService` usando `OAuth2TokenGenerator` de SAS: access token JWT HS256 (`sub = userId`, `username`, `role`, `authorities`, issuer y TTL)
  - [x] Persiste la autorización OAuth2 (`oauth2_authorization`) con refresh token opaco de SAS y expiración según TTL
  - [x] Respuesta 200 con `{userId, accessToken, refreshToken, accessTokenExpiresAt}`; credenciales inválidas → 401 `ProblemDetail`
  - [x] Verificado manualmente por HTTP: login 200 con tokens, JWT con `sub = userId`, contraseña incorrecta 401

- [ ] **T-16 · Renovación del access token con refresh token (RF-1.4)**
  - [x] El refresh token se emite en el login y se persiste mediante `JdbcOAuth2AuthorizationService` en `oauth2_authorization`
  - [x] Endpoint `POST /api/v1/auth/refresh` (público) body `{refreshToken}` → 200 `{accessToken, refreshToken, accessTokenExpiresAt}`; rota el refresh token (`reuseRefreshTokens=false`)
  - [x] Handler `RefreshTokenHandler`: delega en `OAuth2RefreshTokenAuthenticationProvider` con cliente público `tareas-web`; valida refresh vigente y usuario `ACTIVE`; si no → 401
  - [x] Reutilización de un refresh token ya rotado o revocado → 401 en `/api/v1/auth/refresh`
  - [x] `SecurityConfig`: permitir sin token solo `/api/v1/auth/login`, `/api/v1/auth/register` y `/api/v1/auth/refresh`
  - [x] Endpoint estándar `POST /oauth2/token` con `grant_type=refresh_token`, `refresh_token` y `client_id=tareas-web` (sin secreto) soportado mediante converter/provider custom de cliente público; rotación verificada y reutilización → 400 `invalid_grant`
  - [ ] Tests unitarios: refresh vigente (rota), expirado (401), revocado (401), inexistente (401), usuario deshabilitado (401)

- [ ] **T-17 · Logout y revocación de tokens (RF-1.2)**
  - [x] `POST /api/v1/auth/logout` (autenticado con Bearer) body opcional `{refreshToken?, allSessions?}` → 204; elimina la autorización OAuth2 correspondiente (refresh y access token) si pertenece al usuario autenticado, o todas sus autorizaciones si `allSessions=true`
  - [x] Access token incluye `sub = userId`, `username`, `role`, `authorities`, `iss`, `exp`; la autorización SAS es la fuente de verdad de la sesión
  - [x] Validador custom `OAuth2TokenValidator<Jwt>` integrado en `JwtDecoder` verifica en cada petición autenticada que el access token exista y esté activo en `oauth2_authorization`; token revocado/expirado/inexistente → 401
  - [x] Logout invalida refresh y access token: peticiones posteriores con ese access token reciben 401 y el refresh devuelve 401 (propio) / 400 `invalid_grant` (estándar)
  - [x] Verificado manualmente por HTTP: logout 204, access token revocado 401, refresh posterior 401, logout sin token 401
  - [ ] Tests: logout 204, refresh posterior 401, petición con access token revocado 401, logout sin token 401

- [ ] **T-18 · Registro de nuevos usuarios (RF-1.3)**
  - [x] Tabla/entidad `users` con `username` único, estado de cuenta, rol global `USER` y perfil opcional
  - [x] `PasswordHasher.hash()` disponible para persistir la contraseña hasheada
  - [x] Endpoint `POST /api/v1/auth/register` (público) body `{username, password, displayName?, email?}` → 201 `{id, username, displayName, email, role:"USER", status:"ACTIVE"}`
  - [x] Handler `RegisterHandler` transaccional: valida formato (Jakarta Validation) y unicidad de username (409 si existe), hashea la contraseña y crea `users` + `auth_credentials` en una sola transacción con rol `USER` y estado `ACTIVE`
  - [x] No se permite autorregistro de `ADMIN` (el DTO no acepta el campo rol y el handler siempre crea `USER`)
  - [ ] Pantalla `/register` (`RegisterPage`) con React Hook Form: username, password, confirmación, displayName/email opcionales, enlace a `/login`
  - [ ] Manejo en UI de 400 (errores por campo) y 409 (username duplicado); tras éxito redirigir a `/login` con toast
  - [x] Se rechazan username duplicados y datos inválidos; el usuario recién registrado puede iniciar sesión (verificado por HTTP: 201, duplicado 409, validación 400, login posterior 200)
  - [ ] Tests: registro 201, duplicado 409, validación 400, login posterior 200

- [ ] **T-19 · Perfil del usuario autenticado (RF-1.5)**
  - [x] Base de identidad por username resuelta desde persistencia (`IUserIdentityProvider`)
  - [x] Endpoint `GET /api/v1/users/me` → 200 `{id, username, displayName, email, role, status, createdAt}`
  - [x] Endpoint `PATCH /api/v1/users/me` body `{displayName?, email?}` → 200 perfil actualizado (solo columnas propias; no permite cambiar username, rol ni estado)
  - [x] Endpoint `PUT /api/v1/users/me/password` body `{currentPassword, newPassword}` → 204; verifica contraseña actual (400/401 si no coincide) y revoca las demás sesiones del usuario
  - [ ] El id del usuario se toma siempre del JWT (`sub`); nunca de path/body
  - [ ] Un usuario solo puede consultar/actualizar su propio perfil (no existe endpoint para modificar otro perfil fuera de admin)
  - [ ] Tests: perfil 200, sin token 401, contraseña actual incorrecta 400, cambio de contraseña revoca otras sesiones

- [ ] **T-20 · Roles globales y administración de la plataforma (RF-9, RNF-1.3)**
  - [x] Estado de cuenta modelado (`ACTIVE` / `DISABLED`) en `User`/`UserStatus`
  - [x] Rol global `ADMIN` / `USER` incorporado a `users` (`V7__add_user_profile_and_role.sql`) y al JWT como claim `role` y `authorities: ["ROLE_<rol>"]`
  - [x] `AdminBootstrapRunner`: crea el primer usuario `ADMIN` al arrancar si no existe ninguno, leyendo `APP_ADMIN_USERNAME` y `APP_ADMIN_PASSWORD` del entorno (por defecto `admin` / `admin`)
  - [ ] `SecurityConfig`: `/api/v1/admin/**` → `hasRole('ADMIN')`; `/api/v1/projects/**` → `hasRole('USER')` (ADMIN recibe 403); resto autenticado
  - [ ] `GET /api/v1/admin/users?status=&q=&page=&size=` → página de usuarios `{content, totalElements, page, size}` sin `password_hash`
  - [ ] `GET /api/v1/admin/users/{userId}` → detalle de usuario
  - [ ] `PATCH /api/v1/admin/users/{userId}/status` body `{status: ACTIVE|DISABLED}` → 200; al deshabilitar revoca todas las sesiones del usuario
  - [ ] `PATCH /api/v1/admin/users/{userId}/role` body `{role: ADMIN|USER}` → 200; 409 si intenta degradar al último `ADMIN` activo o a sí mismo
  - [ ] `DELETE /api/v1/admin/users/{userId}` → 204 eliminación lógica (`deleted_at` + `DISABLED` + revocar sesiones); 409 si es último `ADMIN` o a sí mismo
  - [ ] Un `ADMIN` no puede crear proyectos, administrar proyectos ni ser agregado como miembro (403 en `/projects/**`; 409 al agregarlo como miembro)
  - [ ] Tests de autorización: `USER` en `/admin/**` → 403; `ADMIN` en `/projects/**` → 403; `ADMIN` como miembro → 409

## 5. Backend — proyectos, miembros y roles (RF-2, RF-3)

- [ ] **T-21 · Gestión de proyectos (RF-2.1–2.3)**
  - [ ] Módulo backend `projects`: `api/ProjectController`, `core/application/handlers/{CreateProjectHandler,ListProjectsHandler,GetProjectHandler,UpdateProjectHandler}`, `core/domain/models/Project`, repositorio JPA y mapper manual
  - [ ] Endpoint `POST /api/v1/projects` body `{name, description?, startDate?, dueDate?}` → 201 `{id, name, description, status:"PLANNED", startDate, dueDate, role:"OWNER", createdBy, createdAt}`; exclusivo `USER` (`ADMIN` 403); en la misma transacción crea el proyecto y la membresía `OWNER` del creador
  - [ ] Endpoint `GET /api/v1/projects?status=&page=&size=` → solo proyectos activos donde el usuario autenticado es miembro activo (`removed_at IS NULL`), incluyendo su rol de proyecto
  - [ ] Endpoint `GET /api/v1/projects/{projectId}` → detalle con estado, configuración y rol del solicitante; 403 si no es miembro; 404 si no existe o está eliminado
  - [ ] Endpoint `PATCH /api/v1/projects/{projectId}` body parcial `{name?, description?, status?, startDate?, dueDate?}` → 200; solo `OWNER` (403 resto)
  - [ ] Ciclo de vida con estados `PLANNED`, `IN_PROGRESS`, `PAUSED`, `COMPLETED`, `ARCHIVED` (cambio mediante PATCH del proyecto)
  - [ ] `ProjectAccessService`: resuelve membresía activa + rol del usuario en el proyecto y lanza 403/404; reutilizado por todos los módulos (épicas, tareas, hitos, miembros, progreso)
  - [ ] Tests: crear como USER deja OWNER; ADMIN 403; listar solo proyectos propios; no miembro 403; PATCH solo OWNER

- [ ] **T-22 · Eliminación de proyectos (RF-2.4)**
  - [ ] Endpoint `DELETE /api/v1/projects/{projectId}` → 204; solo `OWNER` (403 resto); eliminación lógica del proyecto, de épicas, tareas/subtareas e hitos en cascada lógica y `removed_at` de miembros
  - [ ] Endpoint `DELETE /api/v1/projects/{projectId}/permanent` → 204; solo `OWNER`; 409 si `now < deleted_at + app.retention.days`; borra definitivamente proyecto y filas hijas
  - [ ] Un proyecto con `deleted_at` devuelve 404 en listado/detalle y bloquea cualquier operación sobre sus subrecursos
  - [ ] `PurgeDeletedRecordsJob` (T-07) elimina definitivamente proyectos con retención vencida
  - [ ] Tests: eliminación lógica oculta el proyecto sin perder la fila, no `OWNER` 403, purga bloqueada antes de retención y permitida después

- [ ] **T-23 · Miembros y roles de proyecto (RF-3.1–3.4)**
  - [ ] Modelo `ProjectMember` con rol `OWNER`, `COORDINATOR`, `COLLABORATOR`, `VIEWER`, unicidad `(project_id, user_id)` y `removed_at`; repositorio con búsqueda de activos
  - [ ] Endpoint `GET /api/v1/projects/{projectId}/members` → lista de miembros activos `{userId, username, displayName, role, joinedAt}` (cualquier miembro del proyecto)
  - [ ] Endpoint `POST /api/v1/projects/{projectId}/members` body `{username, role}` → 201; solo `OWNER`; el usuario destino debe existir, estar `ACTIVE`, tener rol global `USER` (ADMIN → 409) y no ser ya miembro activo (409)
  - [ ] Endpoint `PATCH /api/v1/projects/{projectId}/members/{userId}` body `{role}` → 200; solo `OWNER`; 409 si degrada al último `OWNER` activo
  - [ ] Endpoint `DELETE /api/v1/projects/{projectId}/members/{userId}` → 204; solo `OWNER`; 409 si retira al último `OWNER` activo; retirada lógica (`removed_at`) y libera sus asignaciones en tareas activas
  - [ ] Regla "siempre al menos un `OWNER` activo por proyecto" verificada en cada mutación de miembros y de proyecto
  - [ ] Restricción de operaciones por rol según matriz §0.3 aplicada en backend (VIEWER escritura → 403) y separación estricta rol global vs rol de proyecto
  - [ ] Tests: agregar, cambiar rol y retirar miembro; último OWNER 409; VIEWER escritura 403; ADMIN como miembro 409

## 6. Backend — épicas, tareas, hitos y progreso (RF-4 a RF-8)

- [ ] **T-24 · Gestión de épicas (RF-4.1–4.4)**
  - [ ] Módulo backend `projects` (dominio épicas): `api/EpicController`, handlers de aplicación, entidad `Epic`, repositorio y mapper
  - [ ] Endpoint `GET /api/v1/projects/{projectId}/epics` → épicas activas del proyecto `{id, name, description, progress, taskCount}` (cualquier miembro, incluido `VIEWER`)
  - [ ] Endpoint `POST /api/v1/projects/{projectId}/epics` body `{name, description?}` → 201; `OWNER`/`COORDINATOR`/`COLLABORATOR` (`VIEWER` 403)
  - [ ] Endpoint `GET /api/v1/projects/{projectId}/epics/{epicId}` → detalle; 404 si no pertenece al proyecto o está eliminada
  - [ ] Endpoint `PATCH /api/v1/projects/{projectId}/epics/{epicId}` body `{name?, description?}` → 200; roles de escritura
  - [ ] Endpoint `DELETE /api/v1/projects/{projectId}/epics/{epicId}` → 204 lógica; 409 si tiene tareas activas asociadas; `DELETE .../permanent` tras retención
  - [ ] Tests: CRUD por rol (VIEWER 403), épica con tareas activas 409, épica de otro proyecto 404

- [ ] **T-25 · Gestión de tareas (RF-5.1–5.4)**
  - [ ] Módulo backend `projects` (dominio tareas): `api/TaskController`, handlers, entidad `Task`, repositorio con filtros y mapper
  - [ ] Endpoint `GET /api/v1/projects/{projectId}/tasks?status=&priority=&epicId=&assigneeId=&parent=false&q=&page=&size=` → lista paginada de tareas activas (por defecto excluye subtareas) con asignados; cualquier miembro
  - [ ] Endpoint `POST /api/v1/projects/{projectId}/tasks` body `{title, description?, epicId?, priority, startDate?, dueDate?}` → 201; `OWNER`/`COORDINATOR`/`COLLABORATOR`; estado inicial `PENDING`; valida épica del mismo proyecto y `dueDate >= startDate`
  - [ ] Endpoint `GET /api/v1/projects/{projectId}/tasks/{taskId}` → detalle con épica, asignados y subtareas; 404 si es de otro proyecto o está eliminada
  - [ ] Endpoint `PATCH /api/v1/projects/{projectId}/tasks/{taskId}` body `{title?, description?, priority?, startDate?, dueDate?, epicId?}` → 200; no modifica estado (va por endpoint de estado); roles de escritura de tareas
  - [ ] Endpoint `DELETE /api/v1/projects/{projectId}/tasks/{taskId}` → 204 eliminación lógica en cascada lógica a subtareas; `OWNER`/`COORDINATOR`; `DELETE .../permanent` tras retención
  - [ ] Fechas de inicio y vencimiento opcionales; `priority` ∈ `LOW`/`MEDIUM`/`HIGH`/`URGENT`; `status` ∈ §0.2
  - [ ] Tests: filtros combinados, fechas inválidas 400, épica ajena 400, VIEWER 403, COLLABORATOR no elimina 403

- [ ] **T-26 · Gestión de subtareas (RF-5.5–5.6)**
  - [ ] Subtarea = fila de `tasks` con `parent_task_id`; un solo nivel (subtarea de subtarea → 400); hereda proyecto y épica del padre
  - [ ] Endpoint `GET /api/v1/projects/{projectId}/tasks/{taskId}/subtasks` → subtareas activas de la tarea padre
  - [ ] Endpoint `POST /api/v1/projects/{projectId}/tasks/{taskId}/subtasks` body `{title, description?, priority, startDate?, dueDate?}` → 201; roles de escritura de tareas; padre debe existir y no ser subtarea
  - [ ] Endpoint `PATCH /api/v1/projects/{projectId}/tasks/{taskId}/subtasks/{subtaskId}` body `{title?, description?, priority?, startDate?, dueDate?}` → 200
  - [ ] Endpoint `DELETE /api/v1/projects/{projectId}/tasks/{taskId}/subtasks/{subtaskId}` → 204 lógica; `OWNER`/`COORDINATOR`; `DELETE .../permanent` tras retención
  - [ ] Tests: crear/consultar/modificar subtareas, nivel único 400, padre de otro proyecto 404, permisos por rol

- [ ] **T-27 · Asignación y seguimiento de tareas (RF-6.1–6.4)**
  - [ ] Tabla `task_assignees` y entidad `TaskAssignee`; solo miembros activos del proyecto pueden ser asignados (si no → 400/409)
  - [ ] Endpoint `PUT /api/v1/projects/{projectId}/tasks/{taskId}/assignees` body `{userIds:[uuid]}` → 200 con asignados resultantes (reemplaza el conjunto); `OWNER`/`COORDINATOR` (`COLLABORATOR`/`VIEWER` 403)
  - [ ] Endpoint `PATCH /api/v1/projects/{projectId}/tasks/{taskId}/status` body `{status}` → 200; valida transición según §0.4 (inválida → 409); `OWNER`/`COORDINATOR` cualquier tarea; `COLLABORATOR` solo tareas asignadas a él (403 en otro caso); `VIEWER` 403
  - [ ] Endpoint `GET /api/v1/projects/{projectId}/members/progress` → por miembro `{userId, username, role, assignedCount, completedCount, overdueCount, progressPercentage}` (RF-6.4); cualquier miembro
  - [ ] Al retirar un miembro (T-23) se eliminan sus filas de `task_assignees` en tareas activas
  - [ ] Tests: asignación múltiple, usuario no miembro 400/409, transición inválida 409, COLLABORATOR no asignado 403, resumen por miembro

- [ ] **T-28 · Gestión de hitos (RF-7.1–7.3)**
  - [ ] Módulo backend `projects` (dominio hitos): `api/MilestoneController`, handlers, entidad `Milestone`, repositorio y mapper
  - [ ] Endpoint `GET /api/v1/projects/{projectId}/milestones` → hitos activos del proyecto (cualquier miembro)
  - [ ] Endpoint `POST /api/v1/projects/{projectId}/milestones` body `{name, description?, dueDate?}` → 201; `OWNER`/`COORDINATOR` (`COLLABORATOR`/`VIEWER` 403)
  - [ ] Endpoint `PATCH /api/v1/projects/{projectId}/milestones/{milestoneId}` body `{name?, description?, dueDate?}` → 200; `OWNER`/`COORDINATOR`
  - [ ] Endpoint `DELETE /api/v1/projects/{projectId}/milestones/{milestoneId}` → 204 lógica; `DELETE .../permanent` tras retención
  - [ ] Hitos opcionales (un proyecto puede no tener ninguno) y siempre asociados directamente al proyecto
  - [ ] Tests: CRUD por rol, pertenencia al proyecto (404 si es de otro), hitos vacíos en dashboard

- [ ] **T-29 · Cálculo y resumen de progreso (RF-8.1–8.2)**
  - [ ] Servicio `ProgressCalculator` en módulo `projects`: porcentaje = tareas `COMPLETED` / tareas activas totales (excluye `CANCELLED`) × 100; ponderado por prioridad (`LOW=1`, `MEDIUM=2`, `HIGH=3`, `URGENT=4`)
  - [ ] Endpoint `GET /api/v1/projects/{projectId}/progress` → `{projectId, percentage, weightedPercentage, totalTasks, completedTasks, cancelledTasks, statusCounts, overdueTasks, dueCompliancePercentage, epics:[{epicId, name, percentage, weightedPercentage, totalTasks, completedTasks}], tasks:[{taskId, title, status, priority, dueDate, overdue, assignees}]}`; cualquier miembro
  - [ ] Indicador de plazos: tareas activas con `dueDate < hoy` y estado ≠ `COMPLETED` son vencidas; `dueCompliancePercentage` = completadas en plazo / completadas con fecha × 100
  - [ ] Cálculo sin N+1 (proyecciones/consultas agregadas) y coherente tras cada cambio de estado (RNF-2.1 ≤ 2 s)
  - [ ] Tests unitarios: sin tareas (0%), todas completadas (100%), canceladas excluidas, ponderación por prioridad, vencidas y cumplimiento de plazos

## 7. Frontend — base de la SPA (React + TypeScript)

- [ ] **T-30 · Scaffold del frontend con Vite**
  - [ ] Proyecto `tareas-web/` con Vite + React 19 + TypeScript y `pnpm-lock.yaml`; scripts `dev`, `build`, `preview`, `lint`, `test`
  - [ ] Dependencias instaladas: react-router, @tanstack/react-query, react-hook-form, axios, lucide-react, react-toastify, recharts, react-loading-skeleton, tailwindcss
  - [ ] Estructura por módulos: `src/modules/{auth,projects,epics,tasks,milestones,members,profile,admin}/{pages,components,hooks,services}` y `src/shared/{api,components,guards,hooks,types}`
  - [ ] `src/main.tsx` con `QueryClientProvider`, `BrowserRouter`, `ToastContainer` y estilos Tailwind
  - [ ] Proxy de Vite `/api` → `http://localhost:8080` en desarrollo (o variable `VITE_API_URL`)
  - [ ] Punto de entrada y estilos base funcionando (`pnpm dev` levanta la SPA)

- [ ] **T-31 · Enrutamiento y control de acceso en la UI**
  - [ ] React Router con rutas públicas `/login` y `/register`; si ya hay sesión redirige a `/`
  - [ ] Ruta raíz `/` redirige según rol global: `USER` → `/projects`, `ADMIN` → `/admin/users`
  - [ ] Guard `RequireAuth`: sin sesión → `/login` conservando `returnUrl`
  - [ ] Guard `RequireGlobalRole`: `/admin/**` solo `ADMIN`, `/projects/**` solo `USER`, `/profile` cualquier autenticado; página `ForbiddenPage` (403)
  - [ ] Rutas `USER`: `/projects`, `/projects/:projectId`, `/projects/:projectId/tasks`, `/projects/:projectId/tasks/:taskId`, `/projects/:projectId/epics`, `/projects/:projectId/milestones`, `/projects/:projectId/settings`
  - [ ] Ruta `ADMIN`: `/admin/users`; ruta `*` → `NotFoundPage`
  - [ ] Helper `can(rolProyecto, accion)` según matriz §0.3 para ocultar/deshabilitar acciones; si el backend responde 403 mostrar toast "Sin permisos" sin romper la vista
  - [ ] Tests de guardas: USER en `/admin/users` → 403; ADMIN en `/projects` → 403; sin sesión → `/login`

- [ ] **T-32 · Cliente HTTP, sesión y estado de servidor**
  - [ ] `shared/api/http.ts`: Axios con `baseURL: '/api/v1'` y timeout; interceptor request adjunta `Authorization: Bearer <accessToken>`
  - [ ] Estado de sesión (`AuthProvider`/store ligero): `accessToken`, `refreshToken`, `userId`; persistencia en `localStorage` y limpieza al hacer logout o ante 401 definitivo
  - [ ] Interceptor response: ante 401 ejecuta `POST /auth/refresh` una sola vez (cola para peticiones concurrentes), guarda tokens rotados y reintenta la petición original; si el refresh falla limpia sesión y redirige a `/login`
  - [ ] No intentar refresh en `/auth/login`, `/auth/register` ni `/auth/refresh`
  - [ ] Servicios con tipos TS por módulo: `authService`, `usersService`, `projectsService`, `membersService`, `epicsService`, `tasksService`, `milestonesService`, `adminService`
  - [ ] Hooks TanStack Query por recurso: `useProjects`, `useProject`, `useCreateProject`, `useUpdateProject`, `useDeleteProject`, `useMembers`, `useAddMember`, `useUpdateMemberRole`, `useRemoveMember`, `useEpics`, `useTasks`, `useTask`, `useMilestones`, `useProjectProgress`, `useCurrentUser`, `useAdminUsers` (con `queryKey` por módulo e invalidación cruzada con progreso)
  - [ ] `useLogout`: llama `POST /auth/logout`, ejecuta `queryClient.clear()` y redirige a `/login`
  - [ ] Manejo global de errores: toast con `detail` del ProblemDetail; 401 → "Sesión expirada"; 403 → "Sin permisos"; error de red → mensaje claro
  - [ ] Tests: interceptor adjunta token, flujo refresh+reintento, logout limpia sesión y caché

- [ ] **T-33 · Formularios y validación en cliente**
  - [ ] React Hook Form en `LoginPage`, `RegisterPage`, `ProjectForm`, `MemberForm`, `EpicForm`, `TaskForm`, `SubtaskForm`, `MilestoneForm`, `ProfileForm` y filtros de `AdminUsersPage`
  - [ ] Validaciones cliente: requeridos, longitudes, formato email, password + confirmación, `dueDate >= startDate`, prioridad/estado en catálogo
  - [ ] Mensajes de error por campo en español y botón deshabilitado durante `isSubmitting`
  - [ ] Tras mutación exitosa: `invalidateQueries` del recurso y de `progress`, toast de éxito y cierre de modal
  - [ ] Mapear `errors[]` del 400 del backend a errores de campo cuando aplique

- [ ] **T-34 · Librerías de UI y presentación**
  - [ ] Tailwind CSS v4 configurado (`@import "tailwindcss"`, fuente base 12px, tokens de color) y utilidades responsive
  - [ ] Iconos Lucide React en navegación, botones de acción y estados vacíos
  - [ ] `ToastContainer` global con react-toastify y helpers `notifySuccess`/`notifyError`
  - [ ] Skeletons con react-loading-skeleton en `ProjectsPage`, `ProjectDashboardPage`, `TasksPage`, `TaskDetailPage` y `AdminUsersPage`
  - [ ] Recharts en `ProjectDashboardPage`: progreso general (donut/barras), progreso por épica y distribución por estado de tareas
  - [ ] Componentes reutilizables en `shared/components`: `Button`, `Input`, `Select`, `Modal`, `ConfirmDialog`, `Badge`, `EmptyState`, `Pagination`, `Tabs`, `ErrorState`

- [ ] **T-35 · Usabilidad, accesibilidad y responsividad (RNF-3)**
  - [ ] Acciones visibles condicionadas por permisos (matriz §0.3); sin botones que terminen en 403 evitable
  - [ ] Fuente base 12px, contraste AA, foco visible y navegación completa por teclado en modales y formularios
  - [ ] Layout responsive: sidebar colapsable en móvil, tablas con scroll horizontal y tarjetas en tablet/móvil
  - [ ] Verificación en versiones actuales de Chrome, Edge y Firefox (RNF-6.1)
  - [ ] Mensajes claros de éxito, error y validación en todas las operaciones (RNF-3.2)

## 8. Frontend — páginas y funcionalidades (RF-1 a RF-9)

- [ ] **T-36 · Páginas de login y registro**
  - [ ] `LoginPage` (`/login`, `modules/auth/pages`): username + password, submit a `POST /auth/login`, error 401 "Usuario o contraseña incorrectos", enlace a `/register`
  - [ ] `RegisterPage` (`/register`): username, password, confirmación, displayName/email opcionales, submit a `POST /auth/register`, manejo de 409 username duplicado
  - [ ] Tras login exitoso guardar tokens + userId y redirigir según rol global (`USER` → `/projects`, `ADMIN` → `/admin/users`)
  - [ ] Tras registro exitoso redirigir a `/login` con toast de confirmación
  - [ ] Tests de componentes: validación, credenciales inválidas, registro correcto y duplicado

- [ ] **T-37 · Dashboard principal según rol**
  - [ ] `AppShell` (`shared/components`): header/sidebar con marca, usuario (username/displayName), enlace Perfil y botón Cerrar sesión
  - [ ] `USER`: `ProjectsPage` (`/projects`) lista proyectos del usuario (tarjetas con nombre, estado, rol de proyecto y progreso) con botón "Nuevo proyecto" y modal `ProjectForm`
  - [ ] `ADMIN`: `/admin/users` como página inicial; la navegación no muestra enlaces a proyectos/tareas
  - [ ] `NotFoundPage` (404) y `ForbiddenPage` (403) con enlace de vuelta al inicio del rol
  - [ ] Logout disponible y funcional en `AppShell` (llama a `useLogout`)

- [ ] **T-38 · Dashboard de proyecto**
  - [ ] `ProjectLayout` (`/projects/:projectId`): cabecera con nombre, estado y rol del usuario; tabs Resumen (`/`), Tareas, Épicas, Hitos y Configuración (solo `OWNER`)
  - [ ] `ProjectDashboardPage` (tab Resumen): muestra estado, configuración y `GET /projects/{id}/progress` con Recharts (progreso general, por épica y por estado), tareas vencidas y próximos hitos
  - [ ] `EpicsPage` (`/projects/:projectId/epics`): listado de épicas con progreso; crear/editar/eliminar con `EpicForm` según permisos; oculto para `VIEWER`
  - [ ] `MilestonesPage` (`/projects/:projectId/milestones`): listado de hitos; crear/editar/eliminar con `MilestoneForm` solo `OWNER`/`COORDINATOR`
  - [ ] Muestra miembros del proyecto con su rol y progreso por miembro (`GET /members`, `GET /members/progress`)
  - [ ] Skeletons, estados vacíos (sin tareas/épicas/hitos) y manejo de 403/404
  - [ ] Tests: render por rol de proyecto (`OWNER`, `COORDINATOR`, `COLLABORATOR`, `VIEWER`)

- [ ] **T-39 · Dashboard de tareas**
  - [ ] `TasksPage` (`/projects/:projectId/tasks`): listado/board con filtros por estado, prioridad, épica, asignado y búsqueda; enlace a `TaskDetailPage`
  - [ ] `TaskFormModal`: crear/editar título, descripción, épica opcional, prioridad y fechas opcionales; no edita estado; disponible para `OWNER`/`COORDINATOR`/`COLLABORATOR`
  - [ ] Selector de estado limitado a transiciones válidas (§0.4) que llama `PATCH .../status`; oculto para `VIEWER` y para `COLLABORATOR` no asignado
  - [ ] `AssigneePicker` (solo `OWNER`/`COORDINATOR`) con miembros activos del proyecto que llama `PUT .../assignees`
  - [ ] `TaskDetailPage` (`/projects/:projectId/tasks/:taskId`): datos, asignados, cambio de estado, botón eliminar (solo `OWNER`/`COORDINATOR`) y gestión de subtareas con `SubtaskList`/`SubtaskForm`
  - [ ] Vista "Mis tareas" en `TasksPage` (filtro `assigneeId` = usuario actual) para usuarios `USER`
  - [ ] Tests: cambio de estado, creación de subtarea, botones ocultos según rol

- [ ] **T-40 · Panel de administración de proyecto**
  - [ ] `ProjectSettingsPage` (`/projects/:projectId/settings`) accesible solo para `OWNER` (guard de UI + 403 del backend)
  - [ ] Tab General: `ProjectForm` para nombre, descripción, fechas y estado (`PATCH /projects/{id}`)
  - [ ] Zona peligrosa: eliminar proyecto con `ConfirmDialog` pidiendo el nombre → `DELETE /projects/{id}`; explicar retención y eliminación definitiva
  - [ ] Tab Miembros: tabla de miembros, formulario agregar por username + rol (`POST /members`), cambio de rol inline (`PATCH /members/{userId}`) y retirar miembro (`DELETE /members/{userId}`)
  - [ ] Manejo en UI de 409 al intentar retirar/degradar al último `OWNER`
  - [ ] Tests: guard `OWNER`, agregar/cambiar rol/retirar miembro, error último propietario

- [ ] **T-41 · Panel de administración del sistema**
  - [ ] `AdminUsersPage` (`/admin/users`) accesible solo para rol global `ADMIN`
  - [ ] Tabla paginada con búsqueda por username y filtro por estado/rol (`GET /admin/users`)
  - [ ] Acciones por usuario: ver detalle, activar/desactivar (`PATCH .../status`), cambiar rol (`PATCH .../role`) y eliminar lógicamente (`DELETE .../{userId}`) con confirmación
  - [ ] `AdminUserDetailDrawer`/modal con datos del usuario (sin credenciales ni hash)
  - [ ] Deshabilitar/eliminar el propio usuario o al último `ADMIN`: acción bloqueada en UI y error 409 del backend mostrado con toast
  - [ ] Tests: guard `ADMIN`, acciones y refresco de la lista tras cada mutación

- [ ] **T-42 · Vista de perfil de usuario**
  - [ ] `ProfilePage` (`/profile`): muestra username, displayName, email, rol global, estado y fecha de creación (`GET /users/me`)
  - [ ] `ProfileForm` para editar displayName/email (`PATCH /users/me`) con React Hook Form y toast de éxito
  - [ ] Formulario de cambio de contraseña (`PUT /users/me/password`) con currentPassword, newPassword y confirmación; al éxito informar que se cerraron las demás sesiones
  - [ ] Mensajes de error 400/401 claros por campo
  - [ ] Tests: carga de perfil, guardado y cambio de contraseña

## 9. Pruebas, calidad y requisitos no funcionales

- [ ] **T-43 · Pruebas automatizadas del backend (RNF-5.3)**
  - [x] Test de humo de arranque del contexto (`contextLoads`)
  - [ ] Tests unitarios `AuthenticateHandler`: credenciales válidas, inválidas y usuario inactivo
  - [ ] Tests unitarios de `RegisterHandler`, `RefreshTokenHandler` y `LogoutHandler`
  - [ ] Tests de emisión/validación JWT con SAS: claims `sub`/`iss`/`exp`/`username`/`role`/`authorities`, HS256, rotación de refresh y revocación contra `oauth2_authorization`
  - [ ] Tests de autorización con MockMvc (401/403): auth, perfil, admin, proyectos y roles de proyecto
  - [ ] Tests de validación (400) y del `GlobalExceptionHandler`
  - [ ] Tests de persistencia con `@DataJpaTest` + Flyway sobre SQLite en archivo temporal (`@TempDir`)
  - [ ] Tests de `ProgressCalculator`, `ProjectAccessService` y regla de último `OWNER`
  - [ ] Cobertura de las capas application/domain de los módulos principales (objetivo JaCoCo ≥ 70%)

- [ ] **T-44 · Pruebas automatizadas del frontend**
  - [ ] Vitest configurado en `tareas-web` con entorno jsdom y setup de Testing Library
  - [ ] Tests de `LoginPage` y `RegisterPage` (validación, éxito, error 401/409)
  - [ ] Tests de guardas de rutas y render por rol global (`ADMIN`/`USER`)
  - [ ] Tests de permisos en componentes (botones ocultos según rol de proyecto)
  - [ ] Tests del cliente Axios/interceptores (token, refresh, logout)
  - [ ] Scripts `pnpm test` y `pnpm test:coverage` funcionales

- [ ] **T-45 · Lint, formato y convenciones de código (RNF-5.2)**
  - [ ] ESLint 9 (flat config) + Prettier en `tareas-web` con plugins React/TypeScript; scripts `lint` y `format`
  - [ ] Reglas base: sin `any` implícito, hooks exhaustivos, imports ordenados
  - [ ] Backend: paquetes por módulo `feature.{api,core,infrastructure}`, DTOs `record` en `api/dto`, handlers en `core/application/handlers`, sin entidades JPA en controllers
  - [ ] `mvn test` y `pnpm lint && pnpm build` sin errores antes de cerrar cada tarea

- [ ] **T-46 · Rendimiento y concurrencia (RNF-2, RNF-4.1)**
  - [ ] Prueba con 20 usuarios y 100 tareas por proyecto: GET de listas y progreso responden en ≤ 2 s
  - [ ] POST/PATCH/DELETE responden en ≤ 3 s en condiciones normales
  - [ ] Consultas sin N+1 (fetch joins/proyecciones en repositorios de tareas, miembros y progreso)
  - [ ] Prueba de concurrencia: creación/edición simultánea de tareas y asignaciones sin corrupción (transacciones acotadas y restricciones UNIQUE)
  - [ ] Integridad verificada tras un CRUD combinado proyecto → épica → tarea → subtarea → asignación → eliminaciones

## 10. Despliegue local y operación

- [ ] **T-47 · Build de producción y Nginx**
  - [ ] `pnpm build` genera `tareas-web/dist`
  - [ ] `deploy/nginx.conf`: `root` apuntando a `dist`, `try_files $uri /index.html` y caché de assets estáticos
  - [ ] Proxy `/api/` → `http://127.0.0.1:8080` con headers `Host`, `X-Real-IP` y `X-Forwarded-*`
  - [ ] Nginx escucha en el puerto definido (p. ej. 80/8088) y SPA + API funcionan juntas en local
  - [ ] Scripts/instrucciones de build y despliegue documentados en README/runbook

- [ ] **T-48 · Servicio local en Windows 11**
  - [ ] Empaquetar `tareas-service` con `mvn package` (jar ejecutable) usando perfil `prod`
  - [ ] Configuración externa por entorno: `AUTH_JWT_SECRET` (≥ 32 bytes), `AUTH_ISSUER`, `AUTH_CLIENT_ID`, ruta del archivo SQLite (`APP_DB_PATH`/`spring.datasource.url`), `APP_RETENTION_DAYS`, `APP_ADMIN_USERNAME` y `APP_ADMIN_PASSWORD`
  - [ ] Registro como servicio local de Windows (NSSM o Programador de tareas al inicio) con reinicio automático ante fallo (RNF-6.2)
  - [ ] Logs a archivo con rotación (`logging.file.name`) para diagnóstico
  - [ ] Verificación: reiniciar el equipo → `GET /actuator/health` responde `UP` y la SPA carga

- [ ] **T-49 · Operación: respaldo, restauración y comunicaciones (RNF-1.4, RNF-4.2)**
  - [ ] Script `scripts/backup-db.ps1` que copia `data/tareas.db` con timestamp (o `sqlite3 .backup`) y retiene N copias
  - [ ] Tarea programada diaria de respaldo y prueba de restauración documentada
  - [ ] Comunicaciones protegidas con HTTPS en Nginx (certificado local) o documentación de protocolo seguro según entorno (RNF-1.4)
  - [ ] `docs/runbook.md`: requisitos, arranque backend/frontend, variables de entorno, puertos, logs, respaldo, restauración y diagnóstico de errores comunes (401/403/409, puerto ocupado, secreto JWT inválido)

## 11. Criterios de aceptación globales (ERS)

- [ ] **T-50 · Verificación de criterios de aceptación del ERS**
  - [ ] Un usuario `USER` puede registrarse (`POST /auth/register`), iniciar sesión (`POST /auth/login`), renovar su token (`POST /auth/refresh`), cerrar sesión (`POST /auth/logout`) y el access token revocado devuelve 401 en peticiones posteriores
  - [ ] Un usuario `ADMIN` accede al panel administrativo (`/admin/users`) y recibe 403 en `GET/POST /api/v1/projects` y subrecursos
  - [ ] Un `VIEWER` puede consultar proyecto, épicas, tareas e hitos (200), pero recibe 403 al intentar crear, modificar o eliminar en cualquiera de esos recursos
  - [ ] Al completar tareas en un proyecto, el porcentaje de `GET /projects/{projectId}/progress` refleja el cambio dentro de los tiempos de RNF-2.1 y RNF-2.2
  - [ ] La eliminación lógica oculta proyecto/épica/tarea/hito de los GET activos sin perder trazabilidad hasta su depuración/eliminación definitiva (job o `DELETE .../permanent`)
  - [ ] Suite completa backend (`mvn test`) y frontend (`pnpm test`) en verde

---

## Registro de avance

| Fecha | Tarea(s) | Cambio / nota |
| :--- | :--- | :--- |
| 2026-12-29 | — | Creación del documento. Premarcado inicial según evidencia de código: base Spring Boot/SQLite/Flyway, seguridad JWT/BCrypt/CORS y login backend (T-01, T-03–T-05, T-08–T-11, T-15). |
| 2026-12-31 | T-15 | Lista desglosada por módulo backend, endpoint y pantalla (secciones 0.1–0.6, migraciones V4–V9, catálogo de endpoints/pantallas, matriz de permisos y transiciones de estado). Se corrigió el import de `@RequestBody` en `AuthController`; T-15 queda pendiente solo de la prueba manual del login. |
| 2026-12-31 | T-04, T-05, T-06, T-08, T-09, T-13–T-18, T-20 | Migración de autenticación a Spring Authorization Server: dependencia `spring-boot-starter-oauth2-authorization-server`, cliente público `tareas-web` (`NONE`, grants `refresh_token` + `password`, `reuseRefreshTokens=false`), migraciones `V4`–`V6` de tablas SAS en SQLite, `V7` de perfil/rol, `TokenIssuanceService`, `JwtTokenCustomizer`, validador de revocación en `JwtDecoder`, converter/provider custom para `refresh_token` público en `/oauth2/token`, `RefreshTokenHandler`/`LogoutHandler` sobre SAS, `OAuth2AuthorizationDao` (JPA de solo lectura) para revocar todas las sesiones, `ICurrentUser`/`IHandler`, `AdminBootstrapRunner` (admin inicial `admin`/`admin` configurable por `APP_ADMIN_USERNAME`/`APP_ADMIN_PASSWORD`) y `GlobalExceptionHandler`. Eliminados `AuthSession`, `IAuthSessionRepository`, `ITokenProvider`, `IssuedTokens`, `JwtTokenProvider` y DTOs obsoletos. Migraciones de dominio de T-06 renumeradas a `V8`–`V12`. Flujos de auth verificados manualmente por HTTP; quedan pendientes tests automatizados. |
| 2027-01-01 | T-06 | Modelos de dominio de gestión en subpaquetes por agregado dentro de `projects/core/domain/models` (`project`, `member`, `epic`, `task`, `milestone`): `Project`, `ProjectMember`, `Epic`, `Task`, `TaskAssignee`, `Milestone`, `ProjectStatus`, `ProjectRole`, `TaskStatus`, `TaskPriority` y `TaskAssigneeId`. Relaciones JPA solo dentro del módulo `projects` (`Project`↔`ProjectMember`/`Epic`/`Task`/`Milestone`, `Task`↔`Epic`/tarea padre/subtareas/`TaskAssignee`); referencias a `User` como `UUID` (`created_by`, `user_id`) sin asociación cruzada. Migraciones `V8`–`V12` con claves foráneas e índices; `mvnw test` (contexto + `ddl-auto: validate`) en verde. Los módulos backend de épicas, tareas e hitos se documentan dentro de `projects`. |
| | | |
