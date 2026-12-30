# Gestión del proyecto — Tareas App

Documento de gestión y seguimiento del avance. Cada tarea es clickeable y tiene sus propios criterios de aceptación, también clickeables.

- **Fuentes:** [Especificación de requerimientos de software](especificacion-requerimientos-software.md) · [Arquitectura y stack tecnológico](arquitectura.md)
- **Cómo usar:** marcar `- [x]` en la tarea y en cada criterio al cumplirlo. La tarea padre solo se marca completa cuando **todos** sus criterios están en `- [x]`.
- **Premarcado inicial (29-12-2026):** se premarcó `[x]` solo lo verificable en el código existente en el repo (backend `tareas-service`, módulos de auth/usuarios). Es evidencia de código, no de ejecución: no se corrió la aplicación ni existen tests del login todavía. Si algo no funciona al probarlo, basta con desmarcarlo.

---

## 1. Base del proyecto e infraestructura

- [x] **T-01 · Proyecto backend Spring Boot (infraestructura)**
  - [x] Java 25 LTS y Spring Boot 4.2.1 como starter padre (`tareas-service/pom.xml`)
  - [x] Dependencias principales agregadas: WebMVC, Data JPA, Validation, Actuator, OAuth2 Resource Server, springdoc-openapi, Flyway, SQLite JDBC y Hibernate Community Dialects
  - [x] Clase principal `TareasServiceApplication` ejecutable
  - [x] Maven Wrapper presente (`mvnw` / `mvnw.cmd` en `tareas-service/`)

- [ ] **T-02 · Estructura del repositorio (monorepo backend + frontend)**
  - [x] Backend creado en `tareas-service/`
  - [ ] Frontend creado en carpeta propia de la SPA (React + TypeScript + Vite, ej. `tareas-web/`)
  - [ ] `README.md` raíz con instrucciones de instalación y ejecución local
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
  - [x] `V2__create_auth_sessions.sql`: tabla `auth_sessions` con `refresh_token_hash` único, `expires_at`, `revoked_at` e índice por usuario
  - [x] `V3__create_users.sql`: tabla `users` con `username` único y `status`

- [x] **T-05 · Entidades y repositorios JPA de auth/usuarios**
  - [x] Entidad `StoredCredentials` (`user_id`, `password_hash`) y repositorio JPA
  - [x] Entidad `AuthSession` (hash de refresh token, creación, expiración, revocación) y repositorio JPA
  - [x] Entidad `User` con `username` único y estado `ACTIVE` / `DISABLED`, y repositorio con búsqueda por username
  - [x] `JpaUserIdentityProvider` resuelve la identidad del usuario por username para el login

- [ ] **T-06 · Migraciones y entidades de los módulos de dominio**
  - [ ] Migración y entidades de proyectos y de miembros con rol de proyecto (RF-2, RF-3)
  - [ ] Migración y entidades de épicas asociadas a proyecto (RF-4)
  - [ ] Migración y entidades de tareas, subtareas y asignaciones (RF-5, RF-6)
  - [ ] Migración y entidades de hitos asociados a proyecto (RF-7)

- [ ] **T-07 · Eliminación lógica y definitiva (entidades de dominio)**
  - [ ] Mecanismo de eliminación lógica para proyectos, épicas, tareas e hitos
  - [ ] Las consultas de registros activos excluyen los eliminados lógicamente, sin perder trazabilidad
  - [ ] Eliminación definitiva manual o automática tras el período de retención definido (RF-2.4, RF-4.4, RF-5.4, RF-7.3)

## 3. Backend — plataforma compartida y seguridad

- [x] **T-08 · Spring Security stateless con validación JWT**
  - [x] Sesión stateless; CSRF, form login y HTTP Basic deshabilitados (`SecurityConfig`)
  - [x] OAuth2 Resource Server con JWT (`oauth2ResourceServer().jwt()`)
  - [x] Por defecto todo requiere autenticación; solo se permiten sin token login (`/api/v1/auth/**`) y Swagger/OpenAPI

- [x] **T-09 · Configuración JWT (issuer, secreto, TTLs)**
  - [x] `JwtEncoder`/`JwtDecoder` Nimbus con HS256 y secreto configurable por `AUTH_JWT_SECRET`
  - [x] Validación de secreto mínimo de 32 bytes al arrancar
  - [x] Issuer `tareas-service`, access token TTL 15 min y refresh token TTL 7 días (`application.yml`)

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
  - [ ] Endpoints de Actuator configurados/expuestos según necesidad (salud/diagnóstico del servicio local)

- [ ] **T-13 · Validación de entradas en endpoints**
  - [x] Dependencia Spring Validation agregada
  - [x] DTO del login con `@NotBlank` y `@Valid` en el controller (`LoginRequest`)
  - [ ] Validación equivalente en el resto de endpoints (registro, proyectos, tareas, etc.)
  - [ ] Errores de validación devueltos como 400 claros, sin exponer información técnica sensible (RNF-4.3)

- [ ] **T-14 · Manejo global de errores (backend)**
  - [x] Excepción `InvalidCredentialsException` definida y lanzada ante credenciales inválidas o usuario inactivo
  - [ ] Handler global de errores con formato de respuesta consistente para toda la API
  - [ ] Errores sin stack traces ni detalles internos de BD/infraestructura hacia el cliente

## 4. Backend — autenticación, usuarios y administración (RF-1, RF-9)

- [x] **T-15 · Login de usuario (RF-1.1, RNF-1.1, RNF-1.2)**
  - [x] Endpoint `POST /api/v1/auth/login` que recibe username y contraseña
  - [x] Verifica que el usuario exista y esté activo; en caso contrario rechaza la autenticación
  - [x] Verifica la contraseña contra el hash BCrypt almacenado
  - [x] Emite access token JWT (HS256, issuer, subject = userId, expiración según TTL)
  - [x] Genera refresh token aleatorio seguro, guarda su hash SHA-256 y crea la `AuthSession` con expiración
  - [x] Respuesta con `userId`, access token, refresh token y expiración del access token

- [ ] **T-16 · Renovación del access token con refresh token (RF-1.4)**
  - [x] El refresh token se emite en el login y se almacena hasheado, con expiración, en `auth_sessions`
  - [ ] Endpoint de renovación que recibe un refresh token válido
  - [ ] Valida el hash contra `auth_sessions`: vigente, no expirado y no revocado
  - [ ] Emite un nuevo access token (y rota el refresh si corresponde, según arquitectura)
  - [ ] Refresh token expirado, revocado o inexistente es rechazado

- [ ] **T-17 · Logout y revocación de tokens (RF-1.2)**
  - [x] El esquema de sesiones contempla revocación (`revoked_at`) y expiración
  - [ ] Endpoint de logout para usuario autenticado
  - [ ] Al cerrar sesión, la sesión queda marcada como revocada
  - [ ] Un refresh token revocado no puede renovarse después
  - [ ] Un token revocado invalida los accesos posteriores realizados con él

- [ ] **T-18 · Registro de nuevos usuarios (RF-1.3)**
  - [x] Tabla/entidad `users` con `username` único y estado de cuenta
  - [x] `PasswordHasher.hash()` disponible para persistir la contraseña hasheada
  - [ ] Endpoint backend de registro con validación de entradas
  - [ ] Formulario de registro en el frontend
  - [ ] Se rechazan username duplicados y datos inválidos
  - [ ] El usuario recién registrado puede iniciar sesión

- [ ] **T-19 · Perfil del usuario autenticado (RF-1.5)**
  - [x] Base de identidad por username resuelta desde persistencia (`JpaUserIdentityProvider`)
  - [ ] Endpoints para consultar el perfil del usuario autenticado
  - [ ] Endpoints para actualizar la información del perfil propio
  - [ ] Un usuario solo puede consultar/actualizar su propio perfil

- [ ] **T-20 · Roles globales y administración de la plataforma (RF-9, RNF-1.3)**
  - [x] Estado de cuenta modelado (`ACTIVE` / `DISABLED`) en `User`/`UserStatus`
  - [ ] Rol global `ADMIN` / `USER` incorporado al modelo de usuario
  - [ ] Un `ADMIN` no puede crear, administrar ni participar en proyectos (403 en endpoints de proyectos/tareas)
  - [ ] El administrador puede consultar y gestionar los usuarios registrados (RF-9.1)
  - [ ] El administrador puede gestionar el acceso de usuarios: activar/desactivar/eliminar cuentas (RF-9.2)

## 5. Backend — proyectos, miembros y roles (RF-2, RF-3)

- [ ] **T-21 · Gestión de proyectos (RF-2.1–2.3)**
  - [ ] Crear proyectos, exclusivo para usuarios con rol global `USER` (`ADMIN` recibe 403)
  - [ ] El creador queda como miembro Propietario del proyecto
  - [ ] Consultar solo los proyectos a los que pertenece el usuario (detalle y listado)
  - [ ] Modificar información, estado y configuración según permisos del rol de proyecto
  - [ ] Ciclo de vida con estados: Planificado, En curso, Pausado, Completado, Archivado
  - [ ] Un usuario sin permisos es rechazado al acceder a recursos del proyecto (RNF-1.3)

- [ ] **T-22 · Eliminación de proyectos (RF-2.4)**
  - [ ] Solo el Propietario puede eliminar el proyecto
  - [ ] La eliminación lógica oculta el proyecto de las consultas activas
  - [ ] La eliminación definitiva ocurre tras el período de retención o con autorización

- [ ] **T-23 · Miembros y roles de proyecto (RF-3.1–3.4)**
  - [ ] Modelo de miembro con rol de proyecto: Propietario, Coordinador, Colaborador, Observador
  - [ ] El Propietario puede incorporar miembros a un proyecto
  - [ ] El Propietario puede retirar miembros de un proyecto
  - [ ] Se pueden asignar y modificar los roles de los miembros
  - [ ] Siempre existe al menos un Propietario activo por proyecto
  - [ ] Las operaciones disponibles se restringen según el rol (ej. Observador solo lectura, 403 al escribir)
  - [ ] Separación estricta entre rol global y rol de proyecto (`ADMIN` no es miembro de proyectos)

## 6. Backend — épicas, tareas, hitos y progreso (RF-4 a RF-8)

- [ ] **T-24 · Gestión de épicas (RF-4.1–4.4)**
  - [ ] Crear épicas asociadas a un proyecto, según permisos de escritura del rol
  - [ ] Consultar las épicas de un proyecto (incluido rol Observador)
  - [ ] Modificar la información de una épica
  - [ ] Eliminar épicas (lógica/definitiva) respetando las restricciones de sus elementos asociados

- [ ] **T-25 · Gestión de tareas (RF-5.1–5.4)**
  - [ ] Crear tareas asociadas a un proyecto y, opcionalmente, a una épica
  - [ ] Consultar las tareas de un proyecto según permisos
  - [ ] Modificar información de la tarea: prioridad, fecha de inicio, fecha de vencimiento y estado
  - [ ] Fechas de inicio y vencimiento opcionales
  - [ ] Eliminar tareas (lógica/definitiva) según permisos

- [ ] **T-26 · Gestión de subtareas (RF-5.5–5.6)**
  - [ ] Crear subtareas asociadas a una tarea principal del mismo proyecto
  - [ ] Consultar las subtareas de una tarea principal
  - [ ] Modificar las subtareas de una tarea principal

- [ ] **T-27 · Asignación y seguimiento de tareas (RF-6.1–6.4)**
  - [ ] Asignar una tarea a uno o más miembros del proyecto
  - [ ] Modificar las asignaciones de una tarea
  - [ ] Solo miembros del proyecto pueden ser asignados
  - [ ] Actualizar el estado según el ciclo: Pendiente, En progreso, En revisión, Completada, Cancelada
  - [ ] Consultar el estado y el progreso de las tareas asignadas a los miembros

- [ ] **T-28 · Gestión de hitos (RF-7.1–7.3)**
  - [ ] Crear hitos asociados directamente a un proyecto (no obligatorios)
  - [ ] Consultar los hitos de un proyecto
  - [ ] Modificar hitos según permisos del rol de proyecto
  - [ ] Eliminar hitos (lógica/definitiva) según permisos

- [ ] **T-29 · Cálculo y resumen de progreso (RF-8.1–8.2)**
  - [ ] Calcular el porcentaje de progreso del proyecto a partir del estado de sus tareas
  - [ ] Calcular el progreso considerando la carga de trabajo completada
  - [ ] Exponer/visualizar el resumen de progreso de las épicas del proyecto
  - [ ] Exponer/visualizar el resumen de progreso de las tareas del proyecto
  - [ ] El cumplimiento de plazos (vencimientos) se refleja como indicador complementario

## 7. Frontend — base de la SPA (React + TypeScript)

- [ ] **T-30 · Scaffold del frontend con Vite**
  - [ ] Proyecto Vite + React 19 + TypeScript creado, con scripts de desarrollo/build vía pnpm
  - [ ] Estructura por capas/módulos orientada a funcionalidades: vistas, hooks de servidor, servicios HTTP y componentes UI reutilizables
  - [ ] Punto de entrada de la SPA y estilos base funcionando

- [ ] **T-31 · Enrutamiento y control de acceso en la UI**
  - [ ] React Router con rutas públicas: login y registro
  - [ ] Rutas protegidas según rol global (`ADMIN` vs `USER`)
  - [ ] Ocultamiento/bloqueo de acciones según rol de proyecto, sin sustituir la validación del backend (manejo de 403 del servidor)

- [ ] **T-32 · Cliente HTTP, sesión y estado de servidor**
  - [ ] Cliente Axios hacia la API REST (`/api/v1/...`) con manejo de errores de red/servidor
  - [ ] Interceptor que adjunta `Authorization: Bearer <jwt>` en cada petición protegida
  - [ ] Renovación con refresh token ante expiración/401 y reintento de la petición
  - [ ] Logout que limpia tokens y contexto de sesión
  - [ ] TanStack Query para caché, revalidación y sincronización de consultas y mutaciones
  - [ ] Estado de sesión/auth acotado a tokens y contexto de usuario

- [ ] **T-33 · Formularios y validación en cliente**
  - [ ] React Hook Form en los formularios principales (login, registro, proyecto, tarea, etc.)
  - [ ] Validaciones en cliente con mensajes claros de error y validación
  - [ ] Refresco/invalidación de datos tras mutaciones exitosas

- [ ] **T-34 · Librerías de UI y presentación**
  - [ ] Tailwind CSS aplicado de forma consistente en la SPA
  - [ ] Iconos Lucide React en acciones y navegación
  - [ ] Notificaciones toast (éxito, error y validación) con react-toastify
  - [ ] Skeletons de carga en transiciones de datos (listas, dashboards, paneles)
  - [ ] Gráficos de progreso de proyectos/épicas/tareas con Recharts

- [ ] **T-35 · Usabilidad, accesibilidad y responsividad (RNF-3)**
  - [ ] Interfaz intuitiva, con acceso a funcionalidades según los permisos de cada usuario
  - [ ] Fuente base 12px, contraste suficiente y navegación por teclado
  - [ ] Diseño responsivo para computadores, tabletas y dispositivos móviles
  - [ ] Compatible con las versiones actuales de los principales navegadores (RNF-6.1)

## 8. Frontend — páginas y funcionalidades (RF-1 a RF-9)

- [ ] **T-36 · Páginas de login y registro**
  - [ ] Formulario de login funcional contra el backend, con errores claros (credenciales inválidas)
  - [ ] Formulario de registro funcional contra el backend
  - [ ] Redirección posterior al login según el rol global del usuario

- [ ] **T-37 · Dashboard principal según rol**
  - [ ] Usuario `USER`: acceso a sus proyectos y a su perfil
  - [ ] Usuario `ADMIN`: acceso al panel de administración del sistema, sin acceso a la capa de proyectos
  - [ ] Cierre de sesión disponible en la interfaz

- [ ] **T-38 · Dashboard de proyecto**
  - [ ] Muestra el detalle del proyecto: estado, configuración y progreso general
  - [ ] Lista/gestiona épicas, tareas e hitos del proyecto según permisos del rol
  - [ ] Muestra a los miembros con sus roles de proyecto

- [ ] **T-39 · Dashboard de tareas**
  - [ ] Lista de tareas del proyecto y, si aplica, tareas asignadas al usuario
  - [ ] Cambio de estado, prioridad, fechas y asignación desde la interfaz, según permisos
  - [ ] Gestión de subtareas vinculadas a una tarea principal

- [ ] **T-40 · Panel de administración de proyecto**
  - [ ] Acceso solo para roles con permiso de administración (Propietario)
  - [ ] Incorporar y retirar miembros, y asignar/modificar sus roles
  - [ ] Modificar la configuración del proyecto y gestionar su eliminación según permisos

- [ ] **T-41 · Panel de administración del sistema**
  - [ ] Acceso solo para rol global `ADMIN`
  - [ ] Consulta y gestión de usuarios registrados
  - [ ] Gestión del acceso de usuarios a la plataforma (activar/desactivar/eliminar)

- [ ] **T-42 · Vista de perfil de usuario**
  - [ ] Consulta del perfil propio del usuario autenticado
  - [ ] Actualización del perfil propio desde la interfaz
  - [ ] Mensajes claros ante errores y validaciones

## 9. Pruebas, calidad y requisitos no funcionales

- [ ] **T-43 · Pruebas automatizadas del backend (RNF-5.3)**
  - [x] Test de humo de arranque del contexto (`contextLoads`)
  - [ ] Tests unitarios del handler de login: credenciales válidas, inválidas e usuario inactivo
  - [ ] Tests de emisión/validación de tokens JWT y de autenticación/autorización (401/403)
  - [ ] Tests de persistencia y migraciones Flyway sobre SQLite

- [ ] **T-44 · Pruebas automatizadas del frontend**
  - [ ] Vitest configurado e integrado con Vite
  - [ ] Tests de componentes con React Testing Library (formularios, guardas, vistas por rol)

- [ ] **T-45 · Lint, formato y convenciones de código (RNF-5.2)**
  - [ ] ESLint + Prettier configurados en el frontend
  - [ ] Convenciones de nomenclatura y organización consistentes en backend y frontend

- [ ] **T-46 · Rendimiento y concurrencia (RNF-2, RNF-4.1)**
  - [ ] Consultas habituales responden en máximo 2 segundos en condiciones normales
  - [ ] Operaciones de creación/modificación/eliminación responden en máximo 3 segundos
  - [ ] Múltiples usuarios simultáneos sin comprometer la integridad de la información
  - [ ] Integridad y consistencia de los datos durante operaciones CRUD

## 10. Despliegue local y operación

- [ ] **T-47 · Build de producción y Nginx**
  - [ ] Build de producción del frontend con Vite
  - [ ] Nginx sirve los estáticos de la SPA y resuelve las rutas de React Router (fallback)
  - [ ] Nginx actúa como proxy inverso reenviando `/api/**` al backend Spring Boot (Tomcat embebido)

- [ ] **T-48 · Servicio local en Windows 11**
  - [ ] El backend puede iniciarse como servicio local, independiente del entorno de desarrollo (RNF-6.2)
  - [ ] Arranque automático junto al sistema operativo y supervisión/reinicio básico
  - [ ] Configuración por entorno: secreto JWT y ruta del archivo SQLite fuera del código
  - [ ] Verificación del arranque y del funcionamiento tras reiniciar el equipo/servicio

- [ ] **T-49 · Operación: respaldo, restauración y comunicaciones (RNF-1.4, RNF-4.2)**
  - [ ] Copias periódicas del archivo SQLite con restauración probada ante fallos
  - [ ] Comunicaciones protegidas con protocolos seguros según el entorno de despliegue
  - [ ] Runbook mínimo en el repo: cómo ejecutar, respaldar, restaurar y diagnosticar (puertos, logs)

## 11. Criterios de aceptación globales (ERS)

- [ ] **T-50 · Verificación de criterios de aceptación del ERS**
  - [ ] Un usuario `USER` puede registrarse, iniciar sesión, renovar su token, cerrar sesión y revocar tokens invalidando accesos posteriores con el token revocado
  - [ ] Un usuario `ADMIN` accede al panel administrativo y es rechazado (HTTP 403) en endpoints de proyectos/tareas
  - [ ] Un `Observador` puede consultar proyectos, épicas, tareas e hitos, pero recibe rechazo (HTTP 403) al intentar crear, modificar o eliminar
  - [ ] Al completar tareas en un proyecto, el porcentaje de progreso calculado refleja el cambio dentro de los tiempos de RNF-2.1 y RNF-2.2
  - [ ] La eliminación lógica oculta el registro de las consultas activas sin perder trazabilidad hasta su depuración/eliminación definitiva

---

## Registro de avance

| Fecha | Tarea(s) | Cambio / nota |
| :--- | :--- | :--- |
| 2026-12-29 | — | Creación del documento. Premarcado inicial según evidencia de código: base Spring Boot/SQLite/Flyway, seguridad JWT/BCrypt/CORS y login backend (T-01, T-03–T-05, T-08–T-11, T-15). |
| | | |
