# Proyecto Base Implementando Clean Architecture

## Antes de Iniciar

Empezaremos por explicar los diferentes componentes del proyectos y partiremos de los componentes externos, continuando con los componentes core de negocio (dominio) y por último el inicio y configuración de la aplicación.

Lee el artículo [Clean Architecture — Aislando los detalles](https://medium.com/bancolombia-tech/clean-architecture-aislando-los-detalles-4f9530f35d7a)

# Arquitectura

![Clean Architecture](https://miro.medium.com/max/1400/1*ZdlHz8B0-qu9Y-QO3AXR_w.png)

## Domain

Es el módulo más interno de la arquitectura, pertenece a la capa del dominio y encapsula la lógica y reglas del negocio mediante modelos y entidades del dominio.

## Usecases

Este módulo gradle perteneciente a la capa del dominio, implementa los casos de uso del sistema, define lógica de aplicación y reacciona a las invocaciones desde el módulo de entry points, orquestando los flujos hacia el módulo de entities.

## Infrastructure

### Helpers

En el apartado de helpers tendremos utilidades generales para los Driven Adapters y Entry Points.

Estas utilidades no están arraigadas a objetos concretos, se realiza el uso de generics para modelar comportamientos
genéricos de los diferentes objetos de persistencia que puedan existir, este tipo de implementaciones se realizan
basadas en el patrón de diseño [Unit of Work y Repository](https://medium.com/@krzychukosobudzki/repository-design-pattern-bc490b256006)

Estas clases no puede existir solas y debe heredarse su compartimiento en los **Driven Adapters**

### Driven Adapters

Los driven adapter representan implementaciones externas a nuestro sistema, como lo son conexiones a servicios rest,
soap, bases de datos, lectura de archivos planos, y en concreto cualquier origen y fuente de datos con la que debamos
interactuar.

### Entry Points

Los entry points representan los puntos de entrada de la aplicación o el inicio de los flujos de negocio.

## Application

Este módulo es el más externo de la arquitectura, es el encargado de ensamblar los distintos módulos, resolver las dependencias y crear los beans de los casos de use (UseCases) de forma automática, inyectando en éstos instancias concretas de las dependencias declaradas. Además inicia la aplicación (es el único módulo del proyecto donde encontraremos la función “public static void main(String[] args)”.

**Los beans de los casos de uso se disponibilizan automaticamente gracias a un '@ComponentScan' ubicado en esta capa.**

## Registrar usuarios

El servicio registra solicitantes mediante `POST /api/v1/usuarios`. Los campos `nombres`, `apellidos`, `correo_electronico` y `salario_base` son obligatorios; el correo debe tener formato válido y el salario debe estar entre 0 y 15.000.000. El correo no puede estar previamente registrado.

```json
{
  "nombres": "Ana María",
  "apellidos": "Pérez López",
  "fecha_nacimiento": "1990-05-20",
  "direccion": "Calle 1",
  "telefono": "3001234567",
  "correo_electronico": "ana@example.com",
  "salario_base": 2500000
}
```

La respuesta exitosa tiene estado `201 Created`; una solicitud inválida retorna `400 Bad Request` y un correo duplicado `409 Conflict`.

### Esquema PostgreSQL requerido

La tabla `usuario` debe tener las columnas `id_usuario`, `nombres`, `apellidos`, `fecha_nacimiento`, `direccion`, `telefono`, `correo_electronico`, `id_rol` y `salario_base`. Para adaptar la tabla `usuario` del esquema anterior mostrado en DBeaver, respalda la base y ejecuta:

```sql
ALTER TABLE usuario ALTER COLUMN id_usuario TYPE BIGINT;
ALTER TABLE usuario RENAME COLUMN nombre TO nombres;
ALTER TABLE usuario RENAME COLUMN apellido TO apellidos;
ALTER TABLE usuario RENAME COLUMN email TO correo_electronico;
ALTER TABLE usuario ADD COLUMN fecha_nacimiento DATE;
ALTER TABLE usuario ADD COLUMN direccion VARCHAR(255);
ALTER TABLE usuario ALTER COLUMN id_rol DROP NOT NULL;
ALTER TABLE usuario ALTER COLUMN documento_identidad DROP NOT NULL;
```

La FK de `id_rol` a `rol` puede permanecer: el endpoint de esta historia no recibe ni asigna un rol, por lo que `id_rol` queda temporalmente nulo. La restricción única del correo debe mantenerse para evitar duplicados incluso ante solicitudes concurrentes. No es necesario borrar la tabla antigua `usuarios` para que este endpoint use `usuario`.
