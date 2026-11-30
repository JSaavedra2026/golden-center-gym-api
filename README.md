# Golden Center Gym API

API REST desarrollada con **Spring Boot** y **MySQL** para el sistema de gestión del gimnasio **Golden Center Gym**. Esta versión implementa los módulos de **Clientes** y **Membresías**.

Proyecto formativo del programa Tecnología en Análisis y Desarrollo de Software (SENA).
Evidencia: GA7-220501096-AA3-EV01. Codificación de módulos del software.

## Objetivo

Centralizar el registro de clientes y la administración de sus membresías, con validación automática de la vigencia, siguiendo los requerimientos funcionales RF-01 y RF-02 del proyecto.

## Tecnologías

- Java 21
- Spring Boot 4.2.0 (Spring Web MVC, Spring Data JPA, Validation)
- Maven
- MySQL 8
- Git y GitHub

## Estructura del proyecto

```
src/main/java/com/goldencenter/goldencentergymapi
├── controller   Endpoints REST (ClienteController, MembresiaController)
├── service      Lógica de negocio (ClienteService, MembresiaService)
├── repository   Acceso a datos (ClienteRepository, MembresiaRepository)
├── model        Entidades JPA (Cliente, Membresia)
└── exception    Manejo de errores (GlobalExceptionHandler)
```

## Requisitos previos

- JDK 21
- Maven
- MySQL Server en ejecución (puerto 3306)

## Configuración

1. Crear la base de datos en MySQL:

```sql
CREATE DATABASE IF NOT EXISTS golden_center_gym
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

Las tablas las crea Hibernate al iniciar la aplicación.

2. Definir la contraseña de MySQL como variable de entorno (no se guarda en el código):

```
setx DB_PASSWORD "tu_contraseña"
```

Después de ejecutarlo, cerrar y volver a abrir la terminal.

3. Si el usuario de MySQL no es `root`, ajustar `spring.datasource.username` en `src/main/resources/application.properties`.

## Ejecución

```
mvn spring-boot:run
```

La aplicación queda disponible en `http://localhost:8080`.

## Endpoints

### Clientes (`/clientes`)

| Método | URL | Descripción |
|---|---|---|
| GET | `/clientes` | Listar clientes |
| GET | `/clientes/{id}` | Consultar por id |
| GET | `/clientes/documento/{documento}` | Consultar por documento |
| GET | `/clientes/buscar?nombre=...` | Buscar por nombre |
| POST | `/clientes` | Registrar cliente |
| PUT | `/clientes/{id}` | Actualizar cliente |
| DELETE | `/clientes/{id}` | Desactivar cliente (no borra el historial) |

### Membresías (`/membresias`)

| Método | URL | Descripción |
|---|---|---|
| GET | `/membresias` | Listar membresías |
| GET | `/membresias/{id}` | Consultar por id |
| GET | `/membresias/cliente/{idCliente}` | Membresías de un cliente |
| POST | `/membresias` | Asignar membresía a un cliente |
| PUT | `/membresias/{id}` | Actualizar membresía |
| DELETE | `/membresias/{id}` | Desactivar membresía |

## Reglas del sistema

- Un cliente no puede registrarse con un documento o correo duplicado.
- La fecha de vencimiento de la membresía se calcula automáticamente (fecha de inicio + duración en días).
- El estado de la membresía se valida con la fecha actual.
- No se puede asignar una membresía a un cliente inactivo.

## Estados

| Módulo | Estados |
|---|---|
| Clientes | Activo, Inactivo |
| Membresías | Activa, Vencida, Inactiva |

## Validaciones

Campos obligatorios, longitud de los datos, formato del correo, caracteres permitidos en el nombre, documento y teléfono numéricos, y costo y duración mayores a cero. Los errores se devuelven en JSON con un mensaje claro.

## Autora

Johana Jazmín Saavedra Tafur
Tecnología en Análisis y Desarrollo de Software, SENA
Instructora: Yenis Zuñiga Escobar