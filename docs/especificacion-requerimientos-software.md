
# Documento de especificación de requerimientos de software

## Introducción

### Propósito

Este documento describe las funcionalidades y características del sistema de gestión de proyectos y tareas, estableciendo sus requisitos funcionales, requisitos no funcionales y reglas de negocio.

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

El documento continúa con una descripción general del producto, una especificación de los requisitos funcionales y no funcionales, las reglas de negocio, las interfaces externas, las restricciones, los criterios de aceptación y una matriz de trazabilidad relacionada con el modelo de datos.

## Descripción general

### Perspectiva del proyecto

El gestor de proyectos y tareas es una aplicación web multicapa compuesta por una interfaz de usuario desarrollada en TypeScript con la biblioteca React, que consume una API RESTful construida en Java mediante el framework Spring Boot.

El backend será responsable de implementar la lógica de negocio, gestionar la autenticación y autorización, procesar las operaciones sobre proyectos y tareas y administrar la persistencia de los datos mediante SQLite.

El frontend será responsable de proporcionar la interfaz de usuario y permitir la interacción con las funcionalidades expuestas por el backend.

El sistema estará diseñado para desplegarse localmente en una computadora personal. El backend se ejecutará como un servicio local, con su configuración y entorno de ejecución correspondientes. El frontend podrá servirse mediante un servidor web como Nginx o mediante otra infraestructura compatible.

La comunicación entre el frontend y el backend se realizará mediante HTTP a través de una API RESTful.

La autenticación utilizará tokens JWT, permitiendo desacoplar la validación de identidad de la interfaz de usuario y facilitando una eventual integración con otros servicios o componentes distribuidos.

Aunque el despliegue inicial será local y centralizado, la arquitectura deberá procurar una separación clara de responsabilidades para facilitar su evolución.

### Funcionalidades del producto

#### Gestión de usuarios

- Registro de nuevos usuarios.
- Consulta de información de la cuenta.
- Actualización de información del perfil.
- Desactivación de cuentas.
- Eliminación de cuentas.

#### Autenticación

- Inicio de sesión.
- Cierre de sesión.
- Validación de credenciales.
- Emisión y validación de tokens JWT.
- Gestión de la vigencia de los tokens de autenticación.
- Renovación de tokens de acceso, cuando corresponda.

#### Autorización

- Control de acceso a recursos protegidos.
- Gestión de roles y permisos globales.
- Administración de roles globales de usuario.
- Validación de permisos según el recurso y la operación solicitada.
- Aplicación de restricciones de acceso según el contexto del usuario.

#### Gestión de proyectos

- Creación de nuevos proyectos.
- Consulta de información de proyectos.
- Modificación de información asociada al proyecto.
- Eliminación lógica de proyectos.
- Eliminación definitiva de proyectos.
- Cambio de estado de los proyectos.
- Seguimiento del progreso general de los proyectos.

#### Gestión de tareas

- Creación de tareas asociadas a proyectos.
- Asignación de responsables.
- Modificación y eliminación de tareas.
- Cambio de estado de las tareas.
- Definición de fechas de inicio y vencimiento.
- Gestión de prioridades.
- Seguimiento del progreso individual.
- Creación y administración de subtareas.
- Descomposición de tareas en unidades de trabajo más pequeñas.
- Seguimiento del progreso de las subtareas y su relación con la tarea principal.

#### Organización y planificación del trabajo

- Organización de tareas mediante épicas.
- Creación y administración de épicas dentro de proyectos.
- Asociación de tareas a épicas.
- Creación y administración de hitos asociados a proyectos.
- Definición de condiciones de cumplimiento para los hitos.
- Seguimiento del progreso de las épicas.
- Seguimiento del cumplimiento de hitos.
- Visualización de la estructura de trabajo del proyecto.
- Cálculo del progreso porcentual de proyectos y épicas según la carga de trabajo completada.
- Seguimiento del cumplimiento de plazos cuando existan fechas establecidas.

#### Colaboración y administración de proyectos

- Incorporación de usuarios a proyectos.
- Trabajo colaborativo entre los miembros de un proyecto.
- Asignación de roles a los miembros del proyecto.
- Gestión de permisos según el rol asignado dentro del proyecto.
- Administración de la jerarquía de roles del proyecto.
- Separación entre los roles globales del sistema y los roles específicos de cada proyecto.

### Reglas generales del dominio

- Cada proyecto podrá contener múltiples épicas, tareas e hitos.
- Una épica funcionará como contenedor de tareas relacionadas dentro de un proyecto.
- Las tareas podrán descomponerse en subtareas para facilitar su ejecución y seguimiento.
- Las subtareas dependerán de una tarea principal y formarán parte de su estructura de trabajo.
- Los hitos estarán asociados directamente a proyectos y representarán acontecimientos o condiciones relevantes para su seguimiento.
- Los hitos no serán elementos obligatorios para todos los proyectos.
- Las fechas de inicio y vencimiento serán opcionales cuando las características del trabajo no requieran planificación temporal.
- Los usuarios podrán participar en múltiples proyectos.
- La pertenencia a un proyecto permitirá asignar roles y permisos específicos dentro de dicho proyecto.
- Los roles globales serán independientes de los roles asignados dentro de cada proyecto.
- Los roles globales iniciales serán ADMIN y USER.
- La eliminación de proyectos, tareas y otros registros administrados por el sistema se realizará inicialmente mediante eliminación lógica.
- La eliminación definitiva podrá ejecutarse manualmente o mediante un proceso automático después de un período de retención establecido.
- El progreso de proyectos y épicas se expresará mediante un indicador porcentual basado en la carga de trabajo completada.
- El cumplimiento de plazos se considerará un indicador complementario cuando existan fechas de planificación definidas.

# Características de los usuarios

El sistema contempla distintos perfiles de usuario según sus responsabilidades y el nivel de acceso que poseen. Se distinguen los roles globales del sistema y los roles específicos asignados dentro de cada proyecto.

## Administrador del sistema

Usuario con privilegios administrativos a nivel global, responsable de la administración general del sistema.

Sus capacidades incluyen:

- Gestionar las cuentas de usuario.
- Consultar y administrar los usuarios registrados.
- Desactivar y eliminar cuentas.
- Gestionar los roles y permisos globales.
- Acceder a las funcionalidades administrativas del sistema.

Este usuario no puede usar la capa de gestión de proyectos, solo es un administrador del sistema

## Usuario registrado

Usuario que dispone de una cuenta activa y puede utilizar las funcionalidades generales del sistema.

Sus capacidades incluyen:

- Gestionar su propia información de perfil.
- Crear y administrar proyectos según sus permisos.
- Participar en proyectos a los que haya sido incorporado.
- Crear, modificar y administrar tareas según sus permisos.
- Colaborar con otros miembros de un proyecto.

## Miembro de proyecto

Usuario registrado que forma parte de un proyecto y posee un rol específico dentro de este.

Sus capacidades dependerán de los permisos asociados al rol asignado en el proyecto. Podrán contemplarse distintos niveles de participación, como administración, edición o consulta.

Un mismo usuario podrá desempeñar diferentes roles en distintos proyectos, sin que estos modifiquen sus roles globales dentro del sistema.


### Roles de miembro del proyecto

Los proyectos dispondrán de un sistema de roles que permitirá controlar las capacidades y los permisos de los usuarios que participan en ellos.

Se contemplan inicialmente los siguientes roles:

- **Propietario:** responsable principal del proyecto. Dispone de permisos para administrar su configuración, gestionar miembros y roles, controlar sus elementos y realizar operaciones administrativas sobre el proyecto.

- **Coordinador:** responsable de coordinar y organizar el trabajo del proyecto. Puede gestionar épicas, tareas, hitos, asignaciones y realizar seguimiento de su progreso.

- **Colaborador:** participa en las actividades del proyecto. Puede crear y modificar tareas, actualizar estados y colaborar en la ejecución del trabajo, según los permisos establecidos.

- **Observador:** dispone de acceso de consulta a la información del proyecto, incluyendo sus épicas, tareas, hitos y progreso, sin capacidad para modificar sus elementos.

Los roles de proyecto serán independientes de los roles globales del sistema. Un usuario podrá tener diferentes roles en distintos proyectos.

El propietario del proyecto será asignado automáticamente durante su creación y deberá existir al menos un propietario activo por proyecto.