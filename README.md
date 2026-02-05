Ventanas de Despacho (Backend + UI)

Implementación de un sistema de ventanas de despacho con cobertura geográfica y reservas con control de capacidad.
Incluye una UI simple (HTML/JS) para consumir la API.

Requisitos

Java 17

Maven 3.9+ (IntelliJ trae Maven embebido, también funciona con Maven instalado)

(Opcional) Navegador para usar la UI y la consola H2

Cómo ejecutar
Opción A: desde terminal (recomendado)

En la raíz del proyecto:

mvn clean spring-boot:run

La aplicación quedará disponible en:

UI: http://localhost:8080/

API base: http://localhost:8080/

Consola H2: http://localhost:8080/h2-console

Opción B: desde IntelliJ

Abrir el proyecto (Maven).

Ejecutar la clase WalmartApplication.

Verificar en consola: Tomcat started on port 8080.

Base de datos (H2 embebida)

Se usa H2 en memoria para que el evaluador pueda ejecutar el proyecto sin instalar MySQL/PostgreSQL ni configurar credenciales.

JDBC URL: jdbc:h2:mem:walmartdb

User: sa

Password: (vacío)

Por qué no se usa MySQL

Para una prueba técnica es importante que el proyecto se pueda ejecutar “clonando y corriendo”, sin pasos adicionales de instalación, creación de usuario, schema, puertos, etc.
H2 permite validar el modelo, las migraciones y la lógica de concurrencia con el menor setup posible.

Migraciones (Flyway)

El esquema se crea mediante Flyway al iniciar la aplicación:

src/main/resources/db/migration/

Para ver qué migraciones se aplicaron:

Tabla: flyway_schema_history

UI (Frontend)

El frontend es estático y se sirve desde Spring Boot:

src/main/resources/static/

Abrir:

http://localhost:8080/

Flujo:

Cambiar dirección (ingresar código postal + dirección).

Seleccionar fecha.

Seleccionar horario.

Reservar.

Endpoints principales
Disponibilidad

Fechas disponibles por código postal
GET /availability/dates?postalCode=10000

Ventanas disponibles por fecha + código postal
GET /availability/windows?postalCode=10000&date=2026-02-04

Reservas

Crear reserva
POST /reservations
Content-Type: application/json

{
"windowId": "ID_DE_VENTANA",
"postalCode": 10000,
"addressLine": "Av. Siempre Viva 123"
}

Respuestas esperadas:

201 Created: reserva creada

409 Conflict: WINDOW_SOLD_OUT o ZONE_SOLD_OUT

404 Not Found: WINDOW_NOT_FOUND

400 Bad Request: datos inválidos / sin cobertura

Concurrencia / No sobre-reserva

El descuento de cupo se realiza dentro de una transacción y con bloqueo pesimista sobre la ventana:

findByIdForUpdate(...) usa PESSIMISTIC_WRITE

reserveOneForZone(zoneId) descuenta:

capacity_total

capacidad por zoneId

Esto asegura que dos reservas concurrentes no puedan exceder la capacidad disponible.

Ver tablas y datos (H2 Console)

Ir a: http://localhost:8080/h2-console

JDBC URL: jdbc:h2:mem:walmartdb

User: sa

Password: (vacío)

Connect

Tablas relevantes:

ZONES

COVERAGE_RULES

DELIVERY_WINDOWS

DELIVERY_WINDOW_CAPACITY_BY_ZONE

RESERVATIONS

Ejemplos SQL:
SELECT * FROM zones;
SELECT * FROM coverage_rules;
SELECT * FROM delivery_windows;
SELECT * FROM delivery_window_capacity_by_zone;
SELECT * FROM reservations;

Estructura del proyecto

cl.sebastian.walmart.domain.*: entidades y lógica de dominio

cl.sebastian.walmart.api: controllers REST y manejo de errores

resources/db/migration: migraciones Flyway

resources/static: UI (HTML/JS/CSS)

Notas

La base H2 se reinicia al reiniciar la aplicación (por ser en memoria).

Si se requiere persistencia, se puede cambiar a H2 en archivo o a un motor externo sin modificar la API.
