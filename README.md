# Java Spring Boot Microservices Demo

A containerized backend application built with **Java 21 and Spring Boot**, organized as three independent REST microservices: User, Product, and Order. The project demonstrates service boundaries, JWT-based authentication, synchronous service-to-service communication, independent persistence, resilience, container orchestration, and application monitoring.

> This is a learning and portfolio project. The instructions below describe the local development environment, not a production deployment.

## Contents

- [Architecture](#architecture)
- [Services](#services)
- [Technology stack](#technology-stack)
- [Main workflows](#main-workflows)
- [Security model](#security-model)
- [Repository structure](#repository-structure)
- [Prerequisites](#prerequisites)
- [Configuration](#configuration)
- [Build and start the complete application](#build-and-start-the-complete-application)
- [Verify that the application is running](#verify-that-the-application-is-running)
- [End-to-end example](#end-to-end-example)
- [Tests](#tests)
- [Monitoring](#monitoring)
- [Stop or reset the environment](#stop-or-reset-the-environment)
- [Troubleshooting](#troubleshooting)
- [Component documentation](#component-documentation)

## Architecture

The application is composed of three independently deployable Spring Boot services. Each service owns its domain logic and database. Services communicate through HTTP/REST; they do not share JPA entities or repositories.

```text
                    Client (Postman / curl)
                              |
              +---------------+---------------+
              |               |               |
              v               v               v
       User Service     Product Service    Order Service
        :8080               :8082              :8081
       Auth + Users      Catalogue + Stock   Order lifecycle
              |               |               |
              v               v               v
            userdb          productdb         orderdb
              \               |               /
               +--------- PostgreSQL --------+
                         :5432

       Prometheus :9090  <--- /actuator/prometheus
              |
              v
        Grafana :3000
```

### Service responsibilities

| Service | Port | Responsibility | Database |
|---|---:|---|---|
| `user-service` | `8080` | User management, login, JWT issuance, roles | `userdb` |
| `order-service` | `8081` | Order creation, queries, status changes, stock workflow coordination | `orderdb` |
| `product-service` | `8082` | Product catalogue, availability and stock operations | `productdb` |

A single PostgreSQL container hosts three separate databases. This is a local infrastructure convenience; logical ownership remains with each microservice.

## Services

### User Service

Responsible for user accounts and authentication. It authenticates credentials, issues signed JWT access tokens and exposes user-management endpoints.

- Base URL: `http://localhost:8080`
- Main endpoints: `/auth/login`, `/users`, `/admin/dashboard`
- JWT includes the authenticated user's identifier (`userId`) and roles.
- Detailed documentation: [`user-service/README.md`](user-service/README.md)

### Product Service

Responsible for the product catalogue and inventory. It supports product search and administration, activation/deactivation, and stock reservation/release operations used by Order Service.

- Base URL: `http://localhost:8082`
- Main endpoint group: `/products`
- Detailed documentation: [`product-service/README.md`](product-service/README.md)

### Order Service

Responsible for the order lifecycle. It creates orders for the authenticated user, retrieves orders, enforces ownership rules and coordinates stock changes with Product Service.

- Base URL: `http://localhost:8081`
- Main endpoint group: `/orders`
- Detailed documentation: [`order-service/README.md`](order-service/README.md)

## Technology stack

- **Language/runtime:** Java 21
- **Framework:** Spring Boot
- **Web/API:** Spring Web, REST, JSON
- **Security:** Spring Security, JWT, OAuth2 Resource Server support
- **Persistence:** Spring Data JPA, Hibernate, PostgreSQL; H2 for local development where configured
- **Inter-service HTTP:** Spring `RestClient`
- **Resilience:** Resilience4j Circuit Breaker and Retry
- **Mapping:** MapStruct
- **Build:** Maven and Maven Wrapper
- **Containers:** Docker and Docker Compose
- **Monitoring:** Spring Boot Actuator, Prometheus and Grafana
- **Testing:** JUnit 5, Mockito and Spring Boot Test (automated tests are currently concentrated in User Service)

## Main workflows

### Authentication

1. A client sends credentials to `POST http://localhost:8080/auth/login`.
2. User Service authenticates the user and returns a signed JWT.
3. The client sends the token in the `Authorization: Bearer <JWT>` header when calling protected endpoints.
4. Product Service and Order Service validate the token using the shared JWT configuration.

### Create an order and reserve stock

1. The client calls `POST /orders` on Order Service with a product identifier and quantity.
2. Order Service obtains the authenticated user's ID from the JWT `userId` claim.
3. Order Service calls Product Service to reserve the requested quantity.
4. Product Service validates availability and updates stock.
5. Order Service persists the order in its own database and returns the created order.

### Cancel an order and release stock

1. The client calls `PATCH /orders/{id}/cancel`.
2. Order Service checks the order and the caller's permissions.
3. Order Service asks Product Service to release the reserved quantity.
4. The order is updated to its cancelled state.

These are synchronous HTTP interactions. The services retain separate persistence and communicate through their APIs.

## Security model

- User Service authenticates email/password credentials and issues signed JWT access tokens.
- Passwords are stored using BCrypt hashing.
- JWTs carry the `userId` and role information used by downstream services.
- Endpoints require authentication according to each service's Spring Security configuration; administrative operations are role-restricted.
- Product stock reservation/release operations additionally require the internal service token (`X-Internal-Service-Token`) used by Order Service. This token is supplied through environment configuration and must not be exposed to public clients.
- Secrets and local credentials belong in `.env`, which must not be committed. `.env.example` contains placeholders only.

See the individual service READMEs for endpoint-level details.

## Repository structure

```text
.
├── user-service/
│   ├── src/
│   ├── Dockerfile
│   └── README.md
├── product-service/
│   ├── src/
│   ├── Dockerfile
│   └── README.md
├── order-service/
│   ├── src/
│   ├── Dockerfile
│   └── README.md
├── database/
│   ├── init/
│   │   └── 01-create-databases.sql
│   └── README.md
├── monitoring/
│   ├── prometheus.yml
│   └── README.md
├── .env.example
├── docker-compose.yml
└── README.md
```

## Prerequisites

Install and make available in your terminal:

- Docker Desktop with Docker Compose.
- Java 21 (needed to build the services with Maven outside Docker).
- Git, if cloning the repository.

Docker Desktop must be running before executing Compose commands.

## Configuration

1. From the repository root, create a local environment file:

   ```powershell
   Copy-Item .env.example .env
   ```

2. Open `.env` and replace every placeholder value with local development values. In particular, configure database passwords, `JWT_SECRET`, `INTERNAL_SERVICE_TOKEN`, and Grafana credentials.
3. Use sufficiently long random values for secrets. Do not use the example placeholders as actual secrets.
4. Do not commit `.env`; the repository `.gitignore` is expected to exclude it.

The Compose file reads its variables from `.env`. The required variable names are documented in `.env.example`.

## Build and start the complete application

Run these commands from the repository root (`microservices-demo`).

### 1. Build the three service images

```powershell
docker build -t user-service:1.0 .\user-service
docker build -t product-service:1.0 .\product-service
docker build -t order-service:1.0 .\order-service
```

The Compose configuration references these image tags. Rebuild an image after changing the corresponding service's source code.

### 2. Validate the Compose configuration

```powershell
docker compose config --quiet
```

If the command reports missing variables, check that `.env` exists and that all required variables have values.

### 3. Start the stack

```powershell
docker compose up -d
```

### 4. Inspect container status and logs

```powershell
docker compose ps
docker compose logs -f
```

To follow one service:

```powershell
docker compose logs -f user-service
docker compose logs -f product-service
docker compose logs -f order-service
```

Wait until PostgreSQL and the application services report healthy/ready status before testing the APIs. Compose health checks are configured for the database and application services.

## Verify that the application is running

| Component | URL |
|---|---|
| User Service health | `http://localhost:8080/actuator/health` |
| Order Service health | `http://localhost:8081/actuator/health` |
| Product Service health | `http://localhost:8082/actuator/health` |
| Prometheus | `http://localhost:9090` |
| Grafana | `http://localhost:3000` |

Grafana credentials are the values configured through `GRAFANA_USER` and `GRAFANA_PASSWORD` in `.env`.

## End-to-end example

The following is the intended manual workflow; exact DTO fields are documented in each service's source code and README.

1. Authenticate with `POST http://localhost:8080/auth/login`.
2. Copy the returned JWT.
3. Call Product Service to list products: `GET http://localhost:8082/products`.
4. Create an order with `POST http://localhost:8081/orders`, including the JWT and the required order request body.
5. Retrieve the order with `GET http://localhost:8081/orders/{id}`.
6. Cancel it with `PATCH http://localhost:8081/orders/{id}/cancel`.
7. Verify that the order is cancelled and that the product stock has been released.

For protected endpoints, send:

```http
Authorization: Bearer <JWT>
Content-Type: application/json
```

## Tests

User Service contains the main automated test suite, covering its service layer and key controllers (including authentication and administrative functionality). Run it from the repository root:

```powershell
.\user-service\mvnw.cmd -f .\user-service\pom.xml clean verify
```

The Order Service and Product Service have been validated through successful builds and manual integration/end-to-end scenarios. Their current automated test coverage is not equivalent to User Service; do not interpret a successful Docker startup as a full automated test suite.

To build an individual service:

```powershell
.\user-service\mvnw.cmd -f .\user-service\pom.xml clean package
.\product-service\mvnw.cmd -f .\product-service\pom.xml clean package
.\order-service\mvnw.cmd -f .\order-service\pom.xml clean package
```

## Monitoring

Prometheus scrapes all three services every 15 seconds through `/actuator/prometheus`. Grafana is used to inspect metrics and dashboards and configure alerts.

- Prometheus: `http://localhost:9090`
- Grafana: `http://localhost:3000`

See [`monitoring/README.md`](monitoring/README.md) for targets, data persistence and verification.

## Stop or reset the environment

Stop containers but retain named volumes:

```powershell
docker compose down
```

Start again:

```powershell
docker compose up -d
```

**Destructive reset:** the following command removes the Compose containers and named volumes, including PostgreSQL data and Prometheus/Grafana persisted data:

```powershell
docker compose down -v
```

Use `down -v` only when you intentionally want to delete the local persisted data. PostgreSQL initialization scripts run when the data directory is first initialized; changing the SQL init script does not automatically recreate databases in an existing volume.

## Troubleshooting

### A service image is missing or outdated

Rebuild the changed service image with its `docker build` command, then recreate the container:

```powershell
docker compose up -d --force-recreate user-service
```

Replace `user-service` with the affected service name.

### A container is unhealthy

Inspect its logs and health state:

```powershell
docker compose ps
docker compose logs --tail 200 user-service
```

Check that PostgreSQL is healthy, `.env` values are consistent, and the service can connect to its database.

### Database initialization changes do not appear

The PostgreSQL init scripts are executed only when the database volume is initialized for the first time. A full reset requires `docker compose down -v`, which deletes all named Compose data volumes.

### Prometheus target is down

Check that the relevant service is healthy and that its `/actuator/prometheus` endpoint responds on the host port. Then inspect Prometheus **Status → Targets**.

## Component documentation

- [`user-service/README.md`](user-service/README.md) — user management, layered architecture, JWT, API and tests.
- [`order-service/README.md`](order-service/README.md) — order lifecycle, ownership, downstream clients and resilience.
- [`product-service/README.md`](product-service/README.md) — catalogue, inventory and internal stock operations.
- [`database/README.md`](database/README.md) — PostgreSQL databases and initialization.
- [`monitoring/README.md`](monitoring/README.md) — Prometheus scraping and Grafana.
