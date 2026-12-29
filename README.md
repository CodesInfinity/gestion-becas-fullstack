# Gestión de Becas Fullstack

Aplicación fullstack para la gestión y tramitación de solicitudes de becas en centros educativos, organizada como monorepo (`becas-api/` + `becas-web/`).

## Stack tecnológico

### Backend (`becas-api/`)
- **Java 21** y **Spring Boot 4.2.1**
- **Spring Data JPA** / **Hibernate 7.4.18.Final**
- **H2 Database** en memoria (`becasdb`) con consola web habilitada en `/h2-console`
- **Jakarta Validation** (`@Valid`)
- **Maven Wrapper** (`./mvnw`)

### Frontend (`becas-web/`)
- **React** + **TypeScript**
- **Vite** (con proxy de desarrollo `/api` → `http://localhost:8080`)
- `fetch` nativo tipado con manejo de errores estructurados (`ApiRequestError`)

## Estructura del proyecto

```text
gestion-becas-fullstack/
├── becas-api/                  # API REST (Spring Boot)
│   └── src/main/java/es/educacion/becasapi/
│       ├── config/             # Carga inicial de datos (DataInitializer)
│       ├── controller/         # Endpoints REST delgados
│       ├── dto/                # Records de entrada y salida + validaciones
│       ├── exception/          # Excepciones de dominio y GlobalExceptionHandler
│       ├── model/              # Entidades JPA y enum EstadoBeca
│       ├── repository/         # Consultas Spring Data JPA (Pageable + JOIN FETCH)
│       └── service/            # Lógica de negocio y reglas de transición
└── becas-web/                  # Interfaz web (React + TypeScript)
    └── src/
        ├── components/         # Formulario de alta y tabla paginada
        ├── services/           # Cliente HTTP tipado
        └── types/              # Contratos TypeScript espejo de los DTOs
```

## Decisiones técnicas destacadas

- **Inyección por constructor** en servicios, controladores y configuración.
- **DTOs inmutables con `record`** para desacoplar las entidades JPA de la API REST.
- **`BigDecimal`** (`precision = 10, scale = 2`) para importes monetarios y **`EnumType.STRING`** para `EstadoBeca`.
- **Prevención del problema N+1**: `spring.jpa.open-in-view=false`, relaciones `LAZY` y consultas paginadas con `JOIN FETCH` en el lado `@ManyToOne` (`SolicitudBecaRepository`).
- **Máquina de estados en el dominio**: validada en `SolicitudBecaService` dentro de transacciones (`@Transactional`). `CONCEDIDA` y `DENEGADA` son estados finales.
- **Manejo global de errores** con `@RestControllerAdvice` devolviendo un contrato uniforme (`ApiError`) con `fieldErrors` para fallos de validación (`400`), `404` para recursos inexistentes y `409` para transiciones inválidas o conflictos de integridad.
- **Proxy en Vite** para evitar configuración de CORS en desarrollo y replicar el enrutamiento tras un reverse proxy en producción.

## Flujo de estados

| Estado actual | Transiciones permitidas |
|---|---|
| `PENDIENTE` | `SUBSANACION`, `CONCEDIDA`, `DENEGADA` |
| `SUBSANACION` | `CONCEDIDA`, `DENEGADA` |
| `CONCEDIDA` | *(estado final)* |
| `DENEGADA` | *(estado final)* |

## Endpoints de la API

Base path: `/api/v1`

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/centros` | Lista todos los centros educativos |
| `GET` | `/solicitudes` | Listado paginado (`page`, `size`, `estado` opcional) |
| `GET` | `/solicitudes/{id}` | Obtiene el detalle de una solicitud |
| `POST` | `/solicitudes` | Registra una nueva solicitud (`201 Created` + cabecera `Location`) |
| `PATCH` | `/solicitudes/{id}/estado` | Cambia el estado validando las reglas de transición |

Al arrancar, `DataInitializer` precarga **3 centros educativos** y **7 solicitudes** repartidas entre los cuatro estados.

## Ejecución en local

### Requisitos
- Java 21
- Node.js y npm

### 1. Arrancar el backend
```bash
cd becas-api
./mvnw spring-boot:run
```
La API queda disponible en `http://localhost:8080`.

- Consola H2: `http://localhost:8080/h2-console`
  - **JDBC URL:** `jdbc:h2:mem:becasdb`
  - **User Name:** `sa`
  - **Password:** *(vacío)*

### 2. Arrancar el frontend
En otra terminal:
```bash
cd becas-web
npm install
npm run dev
```
Abre la URL que muestre Vite (normalmente `http://localhost:5173`).

### 3. Tests y build
```bash
# Backend
cd becas-api && ./mvnw test

# Frontend
cd becas-web && npm run build
```

## Posibles mejoras futuras
- Validación de letra de control (módulo 23) para DNI/NIE en el backend.
- Generación de `codigoExpediente` mediante secuencia en base de datos para entornos concurrentes.
- Migración de H2 a PostgreSQL con Flyway o Liquibase.
- Tests unitarios y de integración (JUnit + Mockito en `SolicitudBecaService` y `MockMvc` en controladores).
- Autenticación y autorización con Spring Security / JWT.