# Documento de especificación de requerimientos de software

## Introducción

### Propósito

Este documento describe las funcionalidades y características del sistema de gestión de proyectos y tareas, estableciendo sus requisitos funcionales, requisitos no funcionales, reglas de negocio y restricciones.

Está dirigido tanto al equipo de desarrollo responsable de su implementación como a los interesados en el producto, proporcionando una referencia común para comprender su alcance y comportamiento esperado.

### Alcance

El sistema consiste en una aplicación web destinada a la gestión de proyectos, tareas y actividades relacionadas con su planificación, organización y seguimiento.

Permitirá administrar usuarios, organizar proyectos mediante épicas y tareas, asignar responsables, establecer hitos y realizar seguimiento del progreso y cumplimiento de plazos.

La aplicación estará diseñada para ejecutarse en un entorno local, priorizando el rendimiento y el aprovechamiento de los recursos disponibles en una computadora personal. Se contempla su ejecución como un servicio que pueda iniciarse automáticamente junto con el sistema operativo.

La solución estará compuesta por un backend desarrollado en Java y un frontend desarrollado en TypeScript, manteniendo ambas partes desacopladas mediante una API RESTful.

La arquitectura deberá permitir una eventual expansión hacia una infraestructura distribuida o la integración con otros servicios, sin que esto implique que el despliegue inicial deba utilizar microservicios.

### Definiciones

| Concepto | Definición |
|---|---|
| ERS | Especificación de Requisitos de Software. Documento que describe las funcionalidades, restricciones, características y condiciones que debe cumplir un sistema. |
| Sistema | Aplicación de software destinada a gestionar proyectos, tareas y actividades relacionadas con su planificación y seguimiento. |
| Usuario | Persona que dispone de una cuenta para acceder e interactuar con las funcionalidades del sistema. |
| Cuenta | Conjunto de información y credenciales asociadas a un usuario que permiten su identificación y acceso al sistema. |
| Perfil | Información descriptiva asociada a una cuenta de usuario, susceptible de consulta y modificación. |
| Autenticación | Proceso mediante el cual el sistema verifica la identidad de un usuario. |
| Autorización | Proceso mediante el cual el sistema determina si un usuario tiene permisos suficientes para acceder a un recurso o ejecutar una operación. |
| Credenciales | Información utilizada para verificar la identidad de un usuario durante el proceso de autenticación. |
| JWT (JSON Web Token) | Formato de token utilizado para representar información de autenticación y autorización mediante una estructura firmada digitalmente. |
| Token de acceso | Credencial utilizada por un cliente para acceder a recursos protegidos de la API durante un período de validez determinado. |
| Token de renovación | Credencial utilizada para obtener nuevos tokens de acceso sin requerir que el usuario introduzca nuevamente sus credenciales, cuando el mecanismo esté implementado. |
| Rol global | Conjunto de responsabilidades y permisos aplicables a un usuario en el ámbito general del sistema, independientemente de los proyectos en los que participe. |
| Rol de proyecto | Conjunto de responsabilidades y permisos que un usuario posee dentro de un proyecto específico. |
| Permiso | Autorización específica para ejecutar una operación sobre un recurso del sistema. |
| Proyecto | Unidad de organización que agrupa tareas, épicas, hitos y miembros asociados a un objetivo común. |
| Estado del proyecto | Situación actual de un proyecto dentro de su ciclo de vida, determinada por los estados definidos por el sistema. |
| Tarea | Unidad de trabajo que representa una actividad concreta que debe realizarse dentro de un proyecto. |
| Subtarea | Unidad de trabajo dependiente de una tarea principal, utilizada para descomponer actividades complejas en actividades más pequeñas. |
| Responsable | Usuario asignado a una tarea para hacerse cargo de su ejecución o seguimiento. |
| Estado de la tarea | Situación actual de una tarea dentro de su ciclo de vida de ejecución. |
| Prioridad | Nivel de importancia asignado a una tarea para determinar su orden de atención o ejecución. |
| Fecha de inicio | Fecha a partir de la cual está previsto que comience una tarea. |
| Fecha de vencimiento | Fecha límite establecida para completar una tarea. |
| Progreso | Indicador porcentual que representa el grado de avance de un proyecto, épica o tarea, considerando la carga de trabajo y, cuando corresponda, el cumplimiento de los plazos establecidos. |
| Carga de trabajo | Cantidad de trabajo asociada a las tareas de un proyecto o épica, utilizada como referencia para calcular su progreso. |
| Épica | Contenedor lógico de tareas relacionadas que representan una funcionalidad, objetivo o conjunto significativo de trabajo dentro de un proyecto. |
| Hito | Evento o punto de control que representa un logro, acontecimiento o condición relevante dentro de un proyecto. |
| Colaboración | Capacidad de varios usuarios para participar conjuntamente en la gestión y ejecución de las actividades de un proyecto. |
| Miembro del proyecto | Usuario que ha sido incorporado a un proyecto y dispone de un rol y permisos dentro de este. |
| Eliminación lógica | Mecanismo mediante el cual un registro se marca como eliminado sin borrar inmediatamente su información de la base de datos. |
| Eliminación definitiva | Eliminación permanente de un registro y de su información asociada, una vez cumplidas las condiciones establecidas por el sistema. |
| API REST | Interfaz de comunicación que expone recursos y operaciones mediante HTTP siguiendo los principios arquitectónicos REST. |
| Backend | Componente del sistema encargado de implementar la lógica de negocio, procesar solicitudes y gestionar el acceso a los datos. |
| Frontend | Componente del sistema responsable de presentar la interfaz de usuario y permitir la interacción con las funcionalidades de la aplicación. |
| Aplicación multicapa | Aplicación cuya arquitectura organiza sus responsabilidades en capas independientes, como presentación, lógica de negocio y acceso a datos. |
| Servicio local | Aplicación o proceso ejecutado en el equipo del usuario y disponible para otros componentes mediante interfaces de comunicación locales. |
| Base de datos | Sistema destinado a almacenar, organizar y permitir la consulta y modificación persistente de la información del sistema. |
| SQLite | Motor de base de datos relacional embebido que almacena la información en archivos locales, sin requerir un servidor de base de datos independiente. |
| Java | Lenguaje de programación utilizado para desarrollar el backend del sistema. |
| TypeScript | Lenguaje de programación basado en JavaScript que incorpora un sistema de tipos estático. |
| React | Biblioteca de JavaScript utilizada para construir interfaces de usuario mediante componentes. |
| Spring Boot | Framework basado en Spring que facilita el desarrollo y despliegue de aplicaciones Java. |
| Nginx | Servidor web y proxy inverso que puede utilizarse para servir contenido estático y gestionar solicitudes HTTP. |
| Apache Tomcat | Contenedor de servlets y servidor de aplicaciones Java utilizado para ejecutar aplicaciones web basadas en tecnologías Java. |
| Runtime | Entorno de ejecución que proporciona los componentes necesarios para ejecutar una aplicación. |
| Microservicio | Componente de software independiente que implementa una capacidad funcional específica y se comunica con otros componentes mediante interfaces definidas. |

### Resumen

El documento continúa con la descripción general del producto, características de los usuarios, requisitos específicos, requisitos funcionales y no funcionales, restricciones, criterios de aceptación y una matriz de trazabilidad. Los detalles técnicos de implementación, versiones de librerías y flujo de despliegue se documentan en `ARQUITECTURA.md`.

## Descripción general

### Perspectiva del proyecto

El gestor de proyectos y tareas es una aplicación web multicapa compuesta por una interfaz de usuario desarrollada en TypeScript con la biblioteca React, que consume una API RESTful construida en Java mediante el framework Spring Boot.

El backend será responsable de implementar la lógica de negocio, gestionar la autenticación y autorización, procesar las operaciones sobre proyectos y tareas y administrar la persistencia de los datos mediante SQLite.

El frontend será responsable de proporcionar la interfaz de usuario y permitir la interacción con las funcionalidades expuestas por el backend.

El sistema estará diseñado para desplegarse localmente en una computadora personal. El backend se ejecutará como un servicio local, con su configuración y entorno de ejecución correspondientes. El frontend podrá servirse mediante un servidor web como Nginx o mediante otra infraestructura compatible.

La comunicación entre el frontend y el backend se realizará mediante HTTP a través de una API RESTful.

La autenticación se implementará con OAuth 2.0 mediante Spring Authorization Server embebido en el backend: emite access tokens JWT firmados con HS256 (de corta vigencia) y refresh tokens opacos con rotación, y expone tanto endpoints propios para la SPA (`/api/v1/auth/*`) como los endpoints estándar de OAuth 2.0/OIDC (`/oauth2/token`, metadata y JWKS). El mismo servicio actúa como Resource Server validando los JWT y su revocación en cada petición, lo que permite desacoplar la validación de identidad de la interfaz de usuario y facilita una eventual integración con otros servicios o componentes distribuidos.

Aunque el despliegue inicial será local y centralizado, la arquitectura deberá procurar una separación clara de responsabilidades para facilitar su evolución.

### Funcionalidades del producto

#### Gestión de usuarios

- Registro de nuevos usuarios.
- Consulta y actualización de información del perfil propio.
- Desactivación y eliminación de cuentas por parte de administración.

#### Autenticación

- Registro público de nuevos usuarios con rol global `USER`.
- Inicio de sesión y cierre de sesión.
- Validación de credenciales.
- Emisión, renovación con rotación y revocación de tokens OAuth 2.0 (access token JWT y refresh token opaco) mediante Spring Authorization Server, con endpoints propios de la SPA y endpoints estándar OAuth 2.0/OIDC.

#### Autorización

- Control de acceso a recursos protegidos.
- Gestión de roles y permisos globales (`ADMIN` y `USER`).
- Validación de permisos según el recurso, rol y operación solicitada.

#### Gestión de proyectos

- Creación, consulta y modificación de proyectos.
- Eliminación lógica inicial y eliminación definitiva tras período de retención.
- Cambio de estado del proyecto y seguimiento de su progreso general.

#### Gestión de tareas

- Creación, asignación, modificación y eliminación lógica/definitiva de tareas.
- Gestión de prioridad, fecha de inicio, fecha de vencimiento y ciclo de trabajo.
- Creación, consulta y modificación de subtareas vinculadas a una tarea principal.

#### Organización y planificación del trabajo

- Organización de tareas mediante épicas.
- Creación, consulta, modificación y eliminación de hitos asociados a proyectos.
- Cálculo del progreso porcentual de proyectos y épicas según carga de trabajo completada.

#### Colaboración y administración de proyectos

- Incorporación y retiro de miembros a un proyecto.
- Asignación y modificación de roles de proyecto (`Propietario`, `Coordinador`, `Colaborador`, `Observador`).
- Separación estricta entre roles globales y roles de proyecto.

### Reglas generales del dominio

- Cada proyecto podrá contener múltiples épicas, tareas e hitos.
- Una épica funcionará como contenedor de tareas relacionadas dentro de un proyecto.
- Las subtareas dependerán de una tarea principal y formarán parte de su estructura de trabajo.
- Los hitos estarán asociados directamente a proyectos y no son obligatorios.
- Las fechas de inicio y vencimiento son opcionales.
- Los roles globales iniciales serán `ADMIN` y `USER`, independientes de los roles de proyecto.
- **Exclusión de `ADMIN` en proyectos:** los usuarios con rol global `ADMIN` no pueden crear, administrar ni participar como miembros en proyectos; su ámbito se restringe a la administración de la plataforma.
- Estados de referencia del ciclo de vida: proyectos (`Planificado`, `En curso`, `Pausado`, `Completado`, `Archivado`) y tareas (`Pendiente`, `En progreso`, `En revisión`, `Completada`, `Cancelada`).
- La eliminación de proyectos, épicas, tareas e hitos se realiza primero mediante eliminación lógica; la eliminación definitiva ocurre de forma manual o automática tras el período de retención definido.
- El progreso porcentual se calcula a partir del estado y carga de trabajo de las tareas; el cumplimiento de plazos actúa como indicador complementario.

## Características de los usuarios

### Administrador del sistema

Usuario con privilegios administrativos a nivel global, responsable de la administración general del sistema.

- Gestionar cuentas, roles globales y acceso de usuarios.
- Consultar y desactivar/eliminar cuentas.
- **Restricción:** no puede usar la capa de gestión de proyectos.

### Usuario registrado

Usuario con cuenta activa y rol global `USER`.

- Consultar y actualizar su propio perfil.
- Crear y administrar proyectos según permisos y participar en proyectos a los que sea incorporado.

### Miembro de proyecto

Usuario `USER` incorporado a un proyecto con un rol específico (puede tener distintos roles en distintos proyectos).

### Roles de miembro del proyecto

- **Propietario:** administra configuración, miembros, roles, elementos y eliminación del proyecto. Debe existir al menos un propietario activo por proyecto.
- **Coordinador:** gestiona épicas, tareas, hitos, asignaciones y seguimiento de progreso.
- **Colaborador:** crea y modifica tareas/subtareas y actualiza estados según permisos.
- **Observador:** consulta de solo lectura sobre proyecto, épicas, tareas, hitos y progreso.

## Requisitos específicos

### Interfaces de usuario

- SPA en React, responsiva.
- Páginas principales: Registro/Login, Dashboard según rol, Dashboard de proyecto, Dashboard de tareas, Panel administración de proyecto, Panel de administración del sistema.
- Accesibilidad: fuente base 12px, contraste suficiente y navegación por teclado.

### Interfaz de servidor

- Endpoints RESTful JSON para auth, usuarios/perfil, proyectos, épicas, tareas/subtareas, hitos y administración del sistema.
- Endpoints propios de autenticación bajo `/api/v1/auth/*` (`login`, `register`, `refresh`, `logout`) y endpoints estándar de Spring Authorization Server (`/oauth2/token`, `/.well-known/oauth-authorization-server`, `/.well-known/openid-configuration`, `/oauth2/jwks`) con cliente público `tareas-web`.
- Access token JWT HS256 de corta vigencia y refresh token opaco con rotación (`reuseRefreshTokens=false`), revocación explícita en logout y validación de revocación contra las autorizaciones persistidas.
- Persistencia de clientes y autorizaciones OAuth 2.0 en SQLite mediante las tablas JDBC de Spring Authorization Server.
- Validación de entradas en todos los endpoints.

## Requisitos Funcionales

### RF-1. Gestión de usuarios y autenticación

| Número de requisito | Nombre de requisito | Prioridad del requisito |
| :--- | :--- | :--- |
| **RF-1.1** | El sistema debe permitir a un usuario autenticarse mediante nombre de usuario y contraseña. | Alta/Esencial |
| **RF-1.2** | El sistema debe permitir el cierre de sesión y la revocación de los tokens de autenticación (access y refresh), de modo que un token revocado sea rechazado en peticiones posteriores. | Alta/Esencial |
| **RF-1.3** | El sistema debe permitir registrar nuevos usuarios mediante un formulario de registro, asignando siempre el rol global `USER`. | Alta/Esencial |
| **RF-1.4** | El sistema debe permitir renovar el token de acceso mediante un token de renovación válido y revocable, rotando el refresh token en cada renovación y rechazando su reutilización. | Alta/Esencial |
| **RF-1.5** | El sistema debe permitir consultar y actualizar la información del perfil del usuario autenticado. | Media/Deseable |

### RF-2. Gestión de proyectos

| Número de requisito | Nombre de requisito | Prioridad del requisito |
| :--- | :--- | :--- |
| **RF-2.1** | El sistema debe permitir crear proyectos (exclusivo para usuarios con rol global `USER`). | Alta/Esencial |
| **RF-2.2** | El sistema debe permitir consultar los proyectos a los que pertenece un usuario. | Alta/Esencial |
| **RF-2.3** | El sistema debe permitir modificar la información, estado y configuración de un proyecto, según los permisos del usuario. | Alta/Esencial |
| **RF-2.4** | El sistema debe permitir la eliminación lógica y, tras el período de retención o autorización, la eliminación definitiva de proyectos a sus propietarios. | Media/Deseable |

### RF-3. Administración de miembros y roles

| Número de requisito | Nombre de requisito | Prioridad del requisito |
| :--- | :--- | :--- |
| **RF-3.1** | El sistema debe permitir al propietario incorporar miembros a un proyecto. | Alta/Esencial |
| **RF-3.2** | El sistema debe permitir al propietario retirar miembros de un proyecto. | Alta/Esencial |
| **RF-3.3** | El sistema debe permitir asignar y modificar los roles de los miembros de un proyecto. | Alta/Esencial |
| **RF-3.4** | El sistema debe restringir las operaciones disponibles según el rol asignado a cada miembro del proyecto. | Alta/Esencial |

### RF-4. Gestión de épicas

| Número de requisito | Nombre de requisito | Prioridad del requisito |
| :--- | :--- | :--- |
| **RF-4.1** | El sistema debe permitir crear épicas asociadas a un proyecto. | Alta/Esencial |
| **RF-4.2** | El sistema debe permitir consultar las épicas de un proyecto. | Alta/Esencial |
| **RF-4.3** | El sistema debe permitir modificar la información de una épica. | Media/Deseable |
| **RF-4.4** | El sistema debe permitir eliminar (lógica/definitiva) épicas de un proyecto, respetando las restricciones de sus elementos asociados. | Media/Deseable |

### RF-5. Gestión de tareas y subtareas

| Número de requisito | Nombre de requisito | Prioridad del requisito |
| :--- | :--- | :--- |
| **RF-5.1** | El sistema debe permitir crear tareas asociadas a un proyecto y, opcionalmente, a una épica. | Alta/Esencial |
| **RF-5.2** | El sistema debe permitir consultar las tareas de un proyecto. | Alta/Esencial |
| **RF-5.3** | El sistema debe permitir modificar la información de una tarea (incluyendo prioridad, fechas y estado). | Alta/Esencial |
| **RF-5.4** | El sistema debe permitir eliminar (lógica/definitiva) tareas de un proyecto. | Media/Deseable |
| **RF-5.5** | El sistema debe permitir crear subtareas asociadas a una tarea principal. | Media/Deseable |
| **RF-5.6** | El sistema debe permitir consultar y modificar las subtareas de una tarea principal. | Media/Deseable |

### RF-6. Asignación y seguimiento de tareas

| Número de requisito | Nombre de requisito | Prioridad del requisito |
| :--- | :--- | :--- |
| **RF-6.1** | El sistema debe permitir asignar tareas a uno o más miembros de un proyecto. | Alta/Esencial |
| **RF-6.2** | El sistema debe permitir modificar las asignaciones de una tarea. | Media/Deseable |
| **RF-6.3** | El sistema debe permitir actualizar el estado de una tarea de acuerdo con su ciclo de trabajo. | Alta/Esencial |
| **RF-6.4** | El sistema debe permitir consultar el estado y progreso de las tareas asignadas a los miembros de un proyecto. | Alta/Esencial |

### RF-7. Gestión de hitos

| Número de requisito | Nombre de requisito | Prioridad del requisito |
| :--- | :--- | :--- |
| **RF-7.1** | El sistema debe permitir crear hitos asociados a un proyecto. | Media/Deseable |
| **RF-7.2** | El sistema debe permitir consultar los hitos de un proyecto. | Media/Deseable |
| **RF-7.3** | El sistema debe permitir modificar y eliminar (lógica/definitiva) hitos de un proyecto. | Media/Deseable |

### RF-8. Seguimiento de proyectos

| Número de requisito | Nombre de requisito | Prioridad del requisito |
| :--- | :--- | :--- |
| **RF-8.1** | El sistema debe calcular el porcentaje de progreso de un proyecto a partir del estado de sus tareas. | Media/Deseable |
| **RF-8.2** | El sistema debe permitir visualizar un resumen del progreso de las épicas y tareas de un proyecto. | Media/Deseable |

### RF-9. Administración de la plataforma

| Número de requisito | Nombre de requisito | Prioridad del requisito |
| :--- | :--- | :--- |
| **RF-9.1** | El sistema debe permitir al administrador de la plataforma consultar y gestionar los usuarios registrados. | Media/Deseable |
| **RF-9.2** | El sistema debe permitir al administrador de la plataforma gestionar el acceso de los usuarios a la plataforma. | Media/Deseable |

## Requisitos No Funcionales

### RNF-1. Seguridad

| Número de requisito | Nombre de requisito | Prioridad del requisito |
| :--- | :--- | :--- |
| **RNF-1.1** | El sistema debe almacenar las contraseñas de los usuarios mediante algoritmos de hash seguros, evitando guardar contraseñas en texto plano. | Alta/Esencial |
| **RNF-1.2** | El sistema debe proteger las operaciones y recursos mediante mecanismos de autenticación y autorización. | Alta/Esencial |
| **RNF-1.3** | El sistema debe impedir que los usuarios accedan a proyectos y recursos para los cuales no posean los permisos correspondientes. | Alta/Esencial |
| **RNF-1.4** | El sistema debe proteger las comunicaciones mediante protocolos seguros de transferencia de información. | Alta/Esencial |

### RNF-2. Rendimiento

| Número de requisito | Nombre de requisito | Prioridad del requisito |
| :--- | :--- | :--- |
| **RNF-2.1** | El sistema debe responder a las operaciones de consulta habituales en un tiempo máximo de 2 segundos bajo condiciones normales de funcionamiento. | Alta/Esencial |
| **RNF-2.2** | El sistema debe responder a las operaciones de creación, modificación y eliminación en un tiempo máximo de 3 segundos bajo condiciones normales de funcionamiento. | Media/Deseable |
| **RNF-2.3** | El sistema debe permitir la interacción simultánea de múltiples usuarios sin comprometer la integridad de la información. | Alta/Esencial |

### RNF-3. Usabilidad y accesibilidad

| Número de requisito | Nombre de requisito | Prioridad del requisito |
| :--- | :--- | :--- |
| **RNF-3.1** | La interfaz del sistema debe ser intuitiva y permitir el acceso a las funcionalidades de acuerdo con los permisos de cada usuario. | Alta/Esencial |
| **RNF-3.2** | El sistema debe presentar mensajes claros para informar al usuario sobre operaciones exitosas, errores y validaciones. | Alta/Esencial |
| **RNF-3.3** | La interfaz debe adaptarse a diferentes resoluciones de pantalla, permitiendo su utilización desde computadores, tabletas y dispositivos móviles. | Media/Deseable |

### RNF-4. Disponibilidad y confiabilidad

| Número de requisito | Nombre de requisito | Prioridad del requisito |
| :--- | :--- | :--- |
| **RNF-4.1** | El sistema debe mantener la integridad y consistencia de la información durante las operaciones de creación, modificación y eliminación de datos. | Alta/Esencial |
| **RNF-4.2** | El sistema debe implementar mecanismos de respaldo que permitan recuperar la información ante fallos o pérdidas de datos. | Alta/Esencial |
| **RNF-4.3** | El sistema debe gestionar los errores de ejecución sin exponer información técnica sensible al usuario final. | Alta/Esencial |

### RNF-5. Mantenibilidad

| Número de requisito | Nombre de requisito | Prioridad del requisito |
| :--- | :--- | :--- |
| **RNF-5.1** | El sistema debe contar con una arquitectura modular que facilite el mantenimiento, modificación y ampliación de sus funcionalidades. | Alta/Esencial |
| **RNF-5.2** | El código fuente debe mantener convenciones de nomenclatura y organización que faciliten su comprensión y mantenimiento. | Media/Deseable |
| **RNF-5.3** | El sistema debe disponer de pruebas automatizadas que permitan verificar el correcto funcionamiento de sus componentes principales. | Alta/Esencial |

### RNF-6. Compatibilidad y portabilidad

| Número de requisito | Nombre de requisito | Prioridad del requisito |
| :--- | :--- | :--- |
| **RNF-6.1** | El sistema debe ser compatible con las versiones actuales de los principales navegadores web. | Alta/Esencial |
| **RNF-6.2** | El sistema debe permitir su despliegue en entornos de ejecución independientes del entorno de desarrollo. | Media/Deseable |

### RNF-7. Escalabilidad

| Número de requisito | Nombre de requisito | Prioridad del requisito |
| :--- | :--- | :--- |
| **RNF-7.1** | La arquitectura del sistema debe permitir incorporar nuevas funcionalidades sin requerir modificaciones significativas en los componentes existentes. | Media/Deseable |
| **RNF-7.2** | El sistema debe permitir incrementar la capacidad de procesamiento y almacenamiento de acuerdo con el crecimiento de usuarios y proyectos. | Media/Deseable |

## Restricciones

- Despliegue inicial local en equipo personal (Windows 11) con persistencia embebida en archivo local (SQLite), sin requerir servidor de base de datos externo.
- Separación estricta de dominio: un usuario `ADMIN` no accede a proyectos ni tareas.
- Al menos un `Propietario` activo por proyecto.

## Criterios de aceptación

- Un usuario `USER` puede registrarse, iniciar sesión, renovar su token con rotación del refresh token, cerrar sesión y revocar tokens invalidando accesos posteriores con el token revocado (tanto en los endpoints propios `/api/v1/auth/*` como en `POST /oauth2/token`).
- Un usuario `ADMIN` accede al panel administrativo y es rechazado (HTTP 403) en endpoints de proyectos/tareas.
- Un `Observador` puede consultar proyectos, épicas, tareas e hitos, pero recibe rechazo (HTTP 403) al intentar crear, modificar o eliminar.
- Al completar tareas en un proyecto, el porcentaje de progreso calculado refleja el cambio dentro de los tiempos definidos en `RNF-2.1` y `RNF-2.2`.
- La eliminación lógica oculta el registro de las consultas activas sin perder trazabilidad hasta su depuración/eliminación definitiva.

## Matriz de trazabilidad

| Grupo de requisitos | Actores | Roles afectados | RNF asociados |
| :--- | :--- | :--- | :--- |
| RF-1 | `Usuario registrado`, `Administrador del sistema` | `USER`, `ADMIN` | RNF-1.1, RNF-1.2, RNF-1.4, RNF-4.3 |
| RF-2 | `Usuario registrado`, `Miembro de proyecto` | `USER` (excluye `ADMIN`); `Propietario`, `Coordinador`, `Colaborador`, `Observador` | RNF-1.3, RNF-2.1, RNF-2.2, RNF-4.1 |
| RF-3 | `Usuario registrado`, `Miembro de proyecto` | `USER` (excluye `ADMIN`); `Propietario` (administración), `Coordinador`/`Colaborador`/`Observador` (restricción) | RNF-1.2, RNF-1.3, RNF-3.1 |
| RF-4 | `Miembro de proyecto` | `USER` (excluye `ADMIN`); `Propietario`, `Coordinador`, `Colaborador` (escritura), `Observador` (lectura) | RNF-2.1, RNF-4.1 |
| RF-5, RF-6 | `Miembro de proyecto` | `USER` (excluye `ADMIN`); `Propietario`, `Coordinador`, `Colaborador` (gestión/asignación/estado), `Observador` (lectura) | RNF-2.1, RNF-2.2, RNF-2.3, RNF-4.1 |
| RF-7 | `Miembro de proyecto` | `USER` (excluye `ADMIN`); `Propietario`, `Coordinador` (gestión), `Colaborador`/`Observador` (consulta según regla) | RNF-2.1, RNF-4.1 |
| RF-8 | `Miembro de proyecto` | `USER` (excluye `ADMIN`); `Propietario`, `Coordinador`, `Colaborador`, `Observador` (lectura de métricas) | RNF-2.1, RNF-3.3, RNF-5.1 |
| RF-9 | `Administrador del sistema` | `ADMIN` (excluye `USER` y capa de proyectos) | RNF-1.2, RNF-1.3, RNF-3.1 |