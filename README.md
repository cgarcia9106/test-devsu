# Banking Microservices

Prueba Técnica — Arquitectura de Microservicios con Spring Boot 3 + PostgreSQL + Docker.

## Stack

| Tool | Version |
|---|---|
| Java | 17 |
| Spring Boot | 3.4.3 |
| Gradle | 8.x |
| PostgreSQL | 15 |
| Liquibase | included in Boot |
| Docker Compose | v3.9 |

## Microservices

| Service | Port | Database | Responsibilities |
|---|---|---|---|
| `ms-clientes` | 8080 | db_clientes | CRUD Persona / Cliente |
| `ms-cuentas` | 8081 | db_cuentas | CRU Cuenta / Movimiento + Reports |

## Running with Docker

```bash


# Build & start all containers
docker compose up --build

# Stop
docker compose down

# Stop and remove volumes (clean slate)
docker compose down -v
```

Liquibase runs automatically on startup and applies all migrations + seed data.

## Running locally (without Docker)

### Prerequisites
- Java 17+
- PostgreSQL 15 running locally
- Create databases: `db_clientes` (port 5432) and `db_cuentas` (port 5433)

```bash
# ms-clientes
cd ms-clientes
./gradlew bootRun

# ms-cuentas (separate terminal)
cd ms-cuentas
./gradlew bootRun
```

## API Endpoints

### ms-clientes — :8080

| Method | Endpoint | Description |
|---|---|---|
| GET | /clientes | List all clients |
| GET | /clientes/{id} | Get client by ID |
| POST | /clientes | Create client |
| PUT | /clientes/{id} | Full update |
| PATCH | /clientes/{id} | Partial update |
| DELETE | /clientes/{id} | Delete client |

### ms-cuentas — :8081

| Method | Endpoint | Description |
|---|---|---|
| GET | /cuentas | List all accounts |
| GET | /cuentas/{id} | Get account by ID |
| POST | /cuentas | Create account |
| PUT | /cuentas/{id} | Full update |
| PATCH | /cuentas/{id} | Partial update |
| GET | /movimientos | List movements |
| GET | /movimientos/{id} | Get movement by ID |
| POST | /movimientos | Register movement |
| PUT | /movimientos/{id} | Full update |
| PATCH | /movimientos/{id} | Partial update |
| GET | /reportes | Account statement report |

### Report endpoint

```
GET /reportes?fechaInicio=2022-01-01&fechaFin=2022-12-31&cliente=1
```

Returns account statement JSON for a client within a date range.

## Running Tests

```bash
# Unit & integration tests
cd ms-clientes && ./gradlew test
cd ms-cuentas  && ./gradlew test
```

# test-devsu
