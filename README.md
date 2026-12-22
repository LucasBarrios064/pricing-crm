# Pricing CRM

Sistema de cotizaciones con un **motor de reglas de precio**. Calcula cuánto se le cobra a cada cliente según descuentos por volumen, por tipo de cliente y promociones, y envía a aprobación las cotizaciones con descuentos altos.

Proyecto full stack: API REST con **Java 21 y Spring Boot**, base de datos **MySQL** y frontend en **React**.

## Capturas

![Cotizador con el precio calculado en vivo](docs/screenshots/cotizador.png)

![Listado de cotizaciones con aprobación](docs/screenshots/cotizaciones.png)

![Administración de reglas de precio](docs/screenshots/reglas.png)

## Qué hace

- **Cotizador en vivo:** al elegir cliente y productos, el precio con descuentos aparece al instante, junto con el estado que tendría la cotización al guardarla. Calcular no guarda nada.
- **Motor de reglas:** descuentos por volumen, por tipo de cliente y promociones con fechas. Cada regla tiene prioridad y puede ser acumulable o no.
- **Aprobación:** si el descuento total supera el 15%, la cotización queda pendiente hasta que alguien la apruebe o la rechace.
- **Historial inmutable:** cada cotización guarda el precio, el descuento y las reglas que usó, aunque después cambien los precios o se edite una regla.
- **Administración:** alta, edición y baja de productos, clientes y reglas.

### Ejemplo

Un cliente mayorista pide 50 teclados de $100. Con los datos de ejemplo se aplican tres reglas:

| Regla | Descuento |
|---|---|
| Volumen 50 o más unidades | 10% |
| Cliente mayorista | 5% |
| Promo de fin de año | 12% |

Suman 27%: subtotal $5.000, descuento $1.350, total $3.650. Como supera el 15%, queda **pendiente de aprobación**.

> La promo de fin de año de los datos de ejemplo dura 30 días desde el primer arranque de la aplicación. Pasado ese plazo, deja de aplicarse.

## Cómo decide el motor

1. Descarta las reglas que no aplican: inactivas, de otro producto, fuera de fecha o cuya condición no se cumple (cantidad mínima, tipo de cliente).
2. Entre las reglas **no acumulables** gana una sola: la de mayor prioridad (si empatan, la de mayor porcentaje).
3. Las reglas **acumulables** se suman todas.
4. El total no puede superar el **30%**.

La lógica está en `MotorReglas`, que no depende de la base de datos y se prueba con tests unitarios.

## Arquitectura

```mermaid
flowchart TD
    A[Frontend: React + Vite] -->|HTTP + JSON| B[Controllers]
    B -->|DTOs| C[Services]
    C --> D[MotorReglas]
    C --> E[Repositories: Spring Data JPA]
    E --> F[(MySQL)]
```

Estados de una cotización:

```mermaid
stateDiagram-v2
    state "Pendiente de aprobación" as Pendiente
    [*] --> Aprobada: descuento hasta 15%
    [*] --> Pendiente: descuento mayor al 15%
    Pendiente --> Aprobada: aprobar
    Pendiente --> Rechazada: rechazar
    Aprobada --> [*]
    Rechazada --> [*]
```

## Tecnologías

| Parte | Tecnologías |
|---|---|
| Backend | Java 21, Spring Boot, Spring Data JPA, Hibernate, Bean Validation |
| Base de datos | MySQL |
| Frontend | React, Vite, React Router, Bootstrap |
| Tests | JUnit 5, AssertJ y Mockito (backend); Vitest y Testing Library (frontend) |

## Estructura del repositorio

```
pricingcrm/    Backend (Spring Boot)
  src/main/java/com/portfolio/pricingcrm/
    model/        Entidades y enums
    repository/   Acceso a datos
    service/      Lógica de negocio y motor de reglas
    dto/          Objetos de entrada y salida de la API
    controller/   Endpoints REST
    exception/    Manejo de errores
    config/       CORS y datos de ejemplo
frontend/      Frontend (React)
  src/
    pages/        Una página por pantalla
    components/   Componentes compartidos
    hooks/        useCarga
    api.js        Llamadas al backend
```

## Cómo ejecutarlo

### Requisitos

- Java 21
- MySQL 8
- Node.js 20 o superior

### 1. Base de datos

```sql
CREATE DATABASE pricing_crm CHARACTER SET utf8mb4;
```

### 2. Backend

Dentro de la carpeta `pricingcrm`, copia `.env.example` como `.env` y completa tu contraseña de MySQL:

```
DB_HOST=localhost
DB_PORT=3306
DB_NAME=pricing_crm
DB_USER=root
DB_PASSWORD=tu_contraseña
```

Después, ejecuta:

```bash
./mvnw spring-boot:run
```

En Windows: `mvnw.cmd spring-boot:run`.

La API queda en `http://localhost:8080`. Las tablas se crean solas y, si la base está vacía, se cargan productos, clientes y reglas de ejemplo.

### 3. Frontend

En otra terminal, dentro de la carpeta `frontend`:

```bash
npm install
npm run dev
```

Abre `http://localhost:5173`. Si el backend está en otra dirección, define `VITE_API_URL` (hay un ejemplo en `frontend/.env.example`).

## API

| Recurso | Endpoints |
|---|---|
| Cotizaciones | `POST /api/cotizaciones`, `POST /api/cotizaciones/simular`, `GET /api/cotizaciones?estado=`, `GET /api/cotizaciones/{id}`, `POST /api/cotizaciones/{id}/aprobar`, `POST /api/cotizaciones/{id}/rechazar` |
| Productos | `GET /api/productos?soloActivos=`, `GET`, `POST`, `PUT` y `DELETE /api/productos/{id}` (DELETE lo desactiva) |
| Clientes | `GET /api/clientes`, `GET`, `POST`, `PUT` y `DELETE /api/clientes/{id}` |
| Reglas | `GET /api/reglas?soloActivas=`, `GET`, `POST`, `PUT` y `DELETE /api/reglas/{id}` (DELETE la desactiva) |

El archivo `pricingcrm/requests.http` tiene ejemplos listos para probar cada endpoint.

Los errores usan códigos HTTP claros: 404 si no existe el recurso, 400 para datos inválidos (con el detalle de cada campo) y 409 para duplicados o acciones que el estado no permite.

## Tests

```bash
# Backend
cd pricingcrm
./mvnw test

# Frontend
cd frontend
npm test
```

- **Backend:** tests unitarios del motor de reglas (límites de cantidad, prioridades, empates, fechas, acumulables y tope) y del cálculo de precios (totales y redondeo).
- **Frontend:** el cotizador completo, la aprobación de cotizaciones, el filtro, y el manejo de errores de la API.

## Decisiones de diseño

- **Motor de reglas separado de la base de datos**, para probarlo con tests unitarios.
- **El backend es la única fuente de verdad de los precios.** El frontend no calcula nada.
- **Dinero con `BigDecimal`**, nunca `double`.
- **Historial inmutable:** se guardan los precios y las reglas usadas, no solo referencias.
- **Bajas lógicas** en productos y reglas, porque pueden figurar en cotizaciones ya hechas.
- **DTOs en la API** en lugar de exponer las entidades.

## Posibles mejoras

- Autenticación y roles (hoy cualquiera puede aprobar).
- Migraciones con Flyway en lugar de `ddl-auto=update`.
- Límite de aprobación y tope de descuento configurables.
- Paginación en los listados.
- Tests de integración de controllers y repositorios.
- Despliegue: frontend en Vercel o Netlify y backend con una base MySQL en la nube.

## Autor

**Lucas Barrios**: Técnico Superior en Desarrollo de Software

[GitHub](https://github.com/LucasBarrios064) · [LinkedIn](https://www.linkedin.com/in/lucas-barrios-bbab13240/) · [Portfolio](https://portfolio-lucas-barrios.vercel.app) · lucasbarrios081@gmail.com
