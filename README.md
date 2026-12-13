# AirBnb Application — Full Stack (Angular + Spring Boot + PostgreSQL + Docker)

Aplicación web full-stack para búsqueda de alojamientos, gestión de hoteles e inventario, reservas con bloqueo transaccional, precios dinámicos, pagos y reportes administrativos.

---

## Arquitectura del proyecto

* **Frontend (`frontend/`)**: Angular 19 (Standalone Components, Signals, HTTP Interceptor JWT, diseño responsivo móvil/escritorio) servido con **Nginx** como proxy reverso hacia `/api/v1`.
* **Backend (`src/`)**: Spring Boot 3.4.1 (Java 21), Spring Security + JWT (`jjwt`), Spring Data JPA, Bean Validation, `@Scheduled` para precios dinámicos y expiración de reservas, y OpenAPI/Swagger.
* **Base de datos**: PostgreSQL 16 (esquema `airbnb` inicializado automáticamente en Docker).

---

## Credenciales de prueba (precargadas)

Al iniciar el backend por primera vez, [`DataInitializer.java`](src/main/java/com/horacio/projects/airBnbApp/config/DataInitializer.java) crea automáticamente dos usuarios demo y 3 hoteles activos con habitaciones e inventario de 1 año en **Cancun**, **CDMX** y **Guadalajara**:

| Rol | Correo | Contraseña | Capacidades |
| --- | --- | --- | --- |
| **Anfitrión (`HOTEL_MANAGER`, `GUEST`)** | `host@airbnb.com` | `Password123!` | Administrar hoteles, habitaciones, inventario, ver reportes de ingresos y también reservar. |
| **Viajero (`GUEST`)** | `guest@airbnb.com` | `Password123!` | Buscar hoteles, iniciar reservas, agregar huéspedes, pagar, cancelar y convertirse en host. |

> En la pantalla de **Iniciar sesión** (`/login`) hay botones de **1 clic** para autocompletar e iniciar sesión con cualquiera de estas dos cuentas.

---

## Cómo ejecutar con Docker (Recomendado)

1. (Opcional) Copia `.env.example` a `.env` si deseas personalizar puertos o credenciales.
2. Construye y levanta todo el stack (PostgreSQL + Backend + Frontend):

```bash
docker compose up --build -d
```

3. Abre la aplicación en tu navegador:

* **Frontend Angular**: `http://localhost`
* **Swagger UI (API Docs)**: `http://localhost/api/v1/swagger-ui.html` (o `http://localhost:8080/api/v1/swagger-ui.html`)
* **Healthcheck Backend**: `http://localhost:8080/api/v1/actuator/health`

Para detener los servicios:

```bash
docker compose down
```

---

## Desarrollo local (sin Docker para frontend/backend)

### Backend
Requiere PostgreSQL corriendo en `localhost:5432` con la base `airBnb` y el esquema `airbnb`:

```bash
mvn spring-boot:run
```

Pruebas automatizadas (usan H2 en memoria, no requieren PostgreSQL):

```bash
mvn test
```

### Frontend Angular
```bash
cd frontend
npm install
npm start -- --proxy-config proxy.conf.json
```
Disponible en `http://localhost:4200`.

---

## Funcionalidades principales

1. **Explorar y buscar alojamientos (`/`, `/hotels/:id`)**:
   * Búsqueda por ciudad, rango de fechas y número de habitaciones.
   * Cálculo de tarifa promedio y detalle completo del hotel con amenidades y tipos de habitación.
2. **Flujo de reserva y pago (`/checkout/:id`, `/my-bookings`)**:
   * Reserva atómica con bloqueo pesimista (`PESSIMISTIC_WRITE`) para evitar *overbooking*.
   * Registro de huéspedes, confirmación de pago con número de transacción (`TXN-...`), historial y cancelación con liberación automática de inventario.
3. **Panel de Anfitrión (`/host`)**:
   * Conversión de cuenta `GUEST` a `HOTEL_MANAGER` (`POST /api/v1/users/become-host`).
   * Creación, activación (inicializa 366 días de inventario), eliminación de hoteles, alta de habitaciones y consulta de reportes de ingresos.
