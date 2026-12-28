# Documento de especificación de requerimientos de software

## Introducción

### Propósito

Este documento describe las funcionalidades del sistema para gestionar proyectos y tareas. Desglozando en **Requisitos funcionales**, **Requisitos No funcionales** y **Reglas de negocio** estando dirigido hacia el equipo desarrollador y a los interesados del proyecto.

### Alcance

Esta aplicación permitira ingresar proyectos junto a las tareas asociadas para visualizar el estado actual del conjunto, dando una interfaz comoda e intuitiva para la gestión de estos mismos, la aplicación debe buscar el mayor rendimiento en un entorno local, pensado para manejar como servicio al iniciar una computadora personal, se espera tener un backend desarrollado en **Java** y un frontend con **TypeScript**.

### Definiciones

| Concepto | Definición |
|--------------|--------------|
| Celda 1      | Celda 2      |

### Resumen

El documento continúa con una descripción general del producto, lista de requerimientos funcionales y no funcionales, interfaces externas, restricciones, criterios de aceptación y una matriz de trazabilidad con el esquema de BD.

## Descripcion general

### Perspectiva del proyecto

El gestor de tareas es una aplicación web multicapa, con una interfaz de usuario desarrollada en **Typescript** con la libreria **React**, que consume un **API RESTful** construida en **Java** con el framework **Springboot** conectado a una base de datos **SQLite**, el sistema esta pensado para ser desplegado localmente, con el api desplegada en el sistema, con la configuración asociada y el runtime instalado, y el frontend siendo servido desde el servidor de **tomcat** o un **nginx**.

### Funcionalidades del producto