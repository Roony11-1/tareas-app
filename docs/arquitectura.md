# Arquitectura y Stack Tecnológico

## Resumen arquitectónico

Aplicación web multicapa desacoplada mediante API RESTful JSON:

- **Cliente SPA:** React + TypeScript, servida como estáticos con Nginx en producción/local.
- **Servidor de aplicación:** Java + Spring Boot (servicio local en Windows 11).
- **Persistencia:** SQLite embebido con migraciones controladas por Flyway.
- **Evolución futura:** modularidad preparada para extraer validación JWT/OAuth2 o migrar componentes sin romper el despliegue inicial local.

## Diseño de componentes y comunicación

### Diseño del front-end

- **Estructura por capas / módulos:** organización orientada a funcionalidades (auth, proyectos, tareas, administración) separando vistas/páginas, hooks de servidor, servicios HTTP y componentes UI reutilizables.
- **Estado y datos:** `TanStack Query` para caché, revalidación y sincronización de consultas/mutaciones; `React Hook Form` para formularios y validaciones en cliente; estado de sesión/auth acotado a tokens y contexto de usuario.
- **Enrutamiento y control de acceso en UI:** `React Router` con guardas por rol global (`ADMIN` vs `USER`) y ocultamiento/bloqueo de acciones según rol de proyecto (`Propietario`, `Coordinador`, `Colaborador`, `Observador`), sin sustituir la validación del back-end.
- **Presentación y UX:** `Tailwind CSS`, `Lucide React`, `Recharts`, `react-toastify` y `react-loading-skeleton`, con accesibilidad base (fuente 12px, contraste y navegación por teclado).

### Diseño del back-end

- **Arquitectura en capas / dominio:** separación clara entre capa web (controladores REST, DTOs en `record`, manejo global de errores), capa de aplicación/dominio (casos de uso, reglas de negocio, validación de permisos por proyecto y exclusión de `ADMIN` en proyectos) y capa de persistencia (repositorios JPA, entidades, mappers manuales DTO ↔ entidad).
- **Seguridad:** `Spring Security` con filtros JWT de corta vigencia, rotación/renovación mediante refresh token y revocación explícita; `Spring Validation` en todos los endpoints.
- **Observabilidad y contratos:** `Spring Boot Actuator` para salud/diagnóstico del servicio local y `springdoc-openapi` para especificación OpenAPI 3 / Swagger UI.
- **Evolución futura:** interfaz de validación de tokens desacoplada para migrar hacia `Spring OAuth2 Resource Server` externo sin reescribir reglas de dominio.

### Diseño de base de datos y persistencia

- **Motor embebido:** `SQLite` en archivo local gestionado por `SQLite JDBC`, evitando un servidor de BD independiente en Windows 11.
- **ORM y mapeo:** `Hibernate ORM` + `Hibernate Community Dialects` sobre `Spring Data JPA`, con mapeo explícito a DTOs (sin librerías automáticas).
- **Migraciones y ciclo de vida:** `Flyway` como fuente única de verdad para el esquema (evitando `ddl-auto=update` en SQLite); soporte para eliminación lógica inicial y depuración/eliminación definitiva tras retención.
- **Concurrencia y respaldos:** transacciones acotadas, control de integridad referencial y copias periódicas del archivo SQLite para recuperación ante fallos.

### Comunicación entre componentes

- **Front-end ↔ Nginx:** en despliegue local/producción, `Nginx` sirve los artefactos estáticos de `Vite` y actúa como proxy inverso para el tráfico de la aplicación.
- **Nginx ↔ Back-end:** reenvío de rutas API (`/api/**`, etc.) hacia el servicio local `Spring Boot` (contenedor embebido Tomcat) vía HTTP local.
- **Back-end ↔ SQLite:** conexión JDBC local síncrona dentro del proceso del servicio, con manejo centralizado de errores para no exponer detalles técnicos al cliente.
- **Flujo de autenticación:** login con credenciales → emisión de access token (corta vigencia) + refresh token → envío de `Authorization: Bearer <jwt>` en peticiones → renovación o revocación en logout.

## Stack tecnológico

### Front-end

Dependencias utilizadas en el lado del cliente (principales).

| Componente | Versión | Descripción |
| :--- | :--- | :--- |
| React (`react`) | v19.3.1 | Biblioteca de JavaScript utilizada junto con TypeScript para construir interfaces de usuario mediante componentes reutilizables e interactivos. |
| TypeScript (`typescript`) | v5.9.3 | Superset de JavaScript que incorpora tipado estático para mejorar la detección de errores y facilitar el mantenimiento del código. |
| Tailwind CSS (`tailwindcss`) | v4.3.5 | Framework CSS basado en clases utilitarias que permite construir interfaces y definir estilos de manera rápida y consistente. |
| React Router (`react-router`) | v8.5.5 | Biblioteca de enrutamiento para la SPA encargada de gestionar vistas públicas, dashboards por rol, proyectos, tareas y paneles de administración. |
| TanStack Query (`@tanstack/react-query`) | v5.109.0 | Biblioteca para gestión de estado servidor, caché, revalidación y sincronización de consultas y mutaciones contra la API REST. |
| React Hook Form (`react-hook-form`) | v7.94.0 | Biblioteca para gestión de formularios y validaciones en cliente (sin esquemas Zod; validación nativa y reglas propias). |
| Axios (`axios`) | v1.23.0 | Cliente HTTP utilizado para realizar solicitudes al servidor, consumir APIs REST y gestionar respuestas y errores. |
| Lucide React (`lucide-react`) | v1.96.0 | Biblioteca de iconos SVG ligeros y consistentes integrada con la interfaz y Tailwind CSS. |
| React Toastify (`react-toastify`) | v11.2.0 | Biblioteca para notificaciones (toasts) de éxito, error y validación en la SPA. |
| Recharts (`recharts`) | v3.11.3 | Biblioteca de gráficos componibles para React utilizada en resúmenes de progreso de épicas, tareas y proyectos. |
| React Loading Skeleton (`react-loading-skeleton`) | v3.5.0 | Biblioteca para mostrar marcadores de carga (skeletons) animados durante las transiciones de datos en vistas, listas y paneles. |

### Herramientas de compilación y servidor web

Herramientas utilizadas para el empaquetado del cliente, el servicio de archivos estáticos y el enrutamiento local.

| Componente | Versión | Descripción |
| :--- | :--- | :--- |
| Vite (`vite`) | v8.4.6 | Herramienta de desarrollo y construcción que proporciona un servidor local y optimiza los recursos del cliente para producción. |
| Nginx (`nginx`) | Por definir en despliegue | Servidor web y proxy inverso utilizado para servir los archivos estáticos generados por Vite y enrutar peticiones HTTP hacia el backend. |
| pnpm (`pnpm`) | 11.13 (local) | Gestor de paquetes del front-end para instalación reproducible y scripts de compilación. |

### Back-end

Dependencias utilizadas en el lado del servidor (principales).

| Componente | Versión | Descripción |
| :--- | :--- | :--- |
| Java (JDK) | v25 LTS | Lenguaje de programación orientado a objetos utilizado para implementar la lógica de negocio y los servicios del servidor. |
| Apache Maven | 3.10.3 (local: 3.10) | Herramienta de compilación, gestión de dependencias y empaquetado del backend Java. |
| Spring Boot (`org.springframework.boot:spring-boot-starter-parent`) | v4.2.1 | Framework que facilita la configuración y desarrollo de aplicaciones Java, proporcionando infraestructura para construir aplicaciones independientes y APIs REST. |
| Spring Web MVC (`org.springframework.boot:spring-boot-starter-webmvc`) | Gestionada por Spring Boot 4.2.1 | Módulo utilizado para desarrollar servicios HTTP y APIs REST mediante controladores, rutas y endpoints. |
| Spring Data JPA (`org.springframework.boot:spring-boot-starter-data-jpa`) | Gestionada por Spring Boot 4.2.1 | Módulo que simplifica el acceso y persistencia de datos mediante repositorios y la especificación Jakarta Persistence. |
| Spring Security (`org.springframework.boot:spring-boot-starter-security`) | Gestionada por Spring Boot 4.2.1 | Framework encargado de implementar mecanismos de autenticación, autorización y protección de los recursos de la aplicación. |
| Spring Validation (`org.springframework.boot:spring-boot-starter-validation`) | Gestionada por Spring Boot 4.2.1 | Módulo que permite validar los datos recibidos por la aplicación mediante restricciones y anotaciones de validación. |
| Spring Boot Actuator (`org.springframework.boot:spring-boot-starter-actuator`) | Gestionada por Spring Boot 4.2.1 | Endpoints de salud, métricas y diagnóstico operativo para supervisión del servicio local. |
| Spring OAuth2 Resource Server (`org.springframework.boot:spring-boot-starter-oauth2-resource-server`) | Gestionada por Spring Boot 4.2.1 | Módulo para validación de tokens JWT/OAuth 2.0 (a futuro; la primera implementación vive en el mismo servicio). |
| springdoc-openapi (`org.springdoc:springdoc-openapi-starter-webmvc-ui`) | 3.x (ref. 3.3) | Generación automática de especificación OpenAPI 3 y Swagger UI para documentar y probar la API REST. |
| Mapeo DTO ↔ Entidad | Manual (Java records / mappers) | Conversión explícita sin librerías de mapeo automático para mantener control sobre validaciones y contratos. |

### Base de datos y persistencia

Tecnologías y dependencias utilizadas para el almacenamiento y persistencia de la información.

| Componente | Versión | Descripción |
| :--- | :--- | :--- |
| SQLite | v3.55.0 | Sistema de gestión de bases de datos relacional, ligero y embebido, que permite almacenar información en archivos locales sin requerir un servidor independiente. |
| SQLite JDBC (`org.xerial:sqlite-jdbc`) | v3.55.0.0 | Controlador JDBC que permite a las aplicaciones Java establecer conexiones y ejecutar operaciones sobre bases de datos SQLite. |
| Flyway (`org.flywaydb:flyway-core`) | 13.14.0 (motor) | Control de versiones y migraciones de esquema SQL para evitar cambios destructivos o inconsistentes en SQLite. |
| Hibernate ORM (`org.hibernate.orm:hibernate-core`) | v7.4.18.Final (gestionada por Spring Boot) | Implementación de Jakarta Persistence utilizada como proveedor ORM para mapear entidades Java a tablas. |
| Hibernate Community Dialects (`org.hibernate.orm:hibernate-community-dialects`) | v7.4.18.Final (gestionada por Spring Boot) | Extensión con dialectos mantenidos por la comunidad, incluyendo soporte para SQLite. |

### Pruebas y calidad

Dependencias y herramientas utilizadas para pruebas unitarias, de integración, API y automatización.

| Componente | Versión | Descripción |
| :--- | :--- | :--- |
| JUnit Jupiter (`org.junit.jupiter:junit-jupiter`) | Gestionada por Spring Boot 4.2.1 | Framework principal para pruebas unitarias y de integración en el back-end Java. |
| Mockito (`mockito-core`) | Gestionada por Spring Boot 4.2.1 | Biblioteca para mocks, stubs y verificación de interacciones en servicios y controladores. |
| Spring Boot Test (`org.springframework.boot:spring-boot-starter-test`) | Gestionada por Spring Boot 4.2.1 | Utilidades de prueba para contextos Spring, clientes de prueba y aserciones. |
| Vitest (`vitest`) | v4.x | Runner de pruebas unitarias y de componentes rápido, integrado con Vite para el front-end. |
| React Testing Library (`@testing-library/react`) | v16.x | Utilidades para probar componentes React centradas en comportamiento y accesibilidad. |
| ESLint + Prettier | Configurado en repo | Análisis estático y formateo consistente de código TypeScript/React. |

### Entorno local, despliegue y control de versiones

Herramientas operativas para ejecución como servicio en Windows 11 y gestión de código.

| Componente | Versión | Descripción |
| :--- | :--- | :--- |
| Windows 11 (Programador de tareas / servicios locales) | — | Arranque automático y gestión del servicio local en el equipo sin depender de contenedores en el despliegue inicial. |
| Git & GitHub | — | Control de versiones con flujo simplificado (`main`, `dev` y ramas `feature/*`). |