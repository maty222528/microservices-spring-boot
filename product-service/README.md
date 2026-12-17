# Product Service

The **Product Service** manages the product catalogue and inventory. It exposes REST endpoints for product queries and administration, and provides stock reservation/release operations coordinated by Order Service.

## Overview

| Property | Value |
|---|---|
| Port | `8082` |
| Local base URL | `http://localhost:8082` |
| Docker Compose hostname | `product-service` |
| Database in Docker | PostgreSQL `productdb` |
| Main responsibility | Product catalogue and stock management |

## Responsibilities and capabilities

- Create, list, retrieve, search, update and delete products.
- List active products.
- Activate and deactivate products.
- Reserve stock when an order is created.
- Release previously reserved stock when an order is cancelled.
- Expose health and Prometheus metrics through Spring Boot Actuator.

## Technology

- Java 21 and Spring Boot
- Spring Web / REST
- Spring Security OAuth2 Resource Server and JWT
- Spring Data JPA and Hibernate
- PostgreSQL
- DTOs and MapStruct
- Spring Boot Actuator
- Maven

See `pom.xml` and the active Spring profile for exact versions and configuration.

## Architecture

The service separates HTTP handling, business operations and persistence:

```text
HTTP request
    |
    v
ProductController
    |
    v
ProductService
    |
    +---- ProductMapper <----> Product DTOs
    |
    v
ProductRepository
    |
    v
Spring Data JPA / Hibernate
    |
    v
productdb (PostgreSQL in Docker)
```

| Package | Responsibility |
|---|---|
| `controller` | Product REST endpoints |
| `service` | Product and inventory business logic |
| `repository` | Product persistence and stock update queries |
| `entity` | Product persistence model |
| `dto` | Product and stock request/response contracts |
| `mapper` | DTO/entity mapping |
| `config` | JWT, Spring Security and internal service-token filter |
| `exception` | API error representation and centralized exception handling |

## API reference

All paths are relative to `http://localhost:8082`.

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/products` | List products |
| `GET` | `/products/active` | List active products |
| `GET` | `/products/{id}` | Retrieve a product |
| `GET` | `/products/search?name={name}` | Search products by name |
| `POST` | `/products` | Create a product |
| `PUT` | `/products/{id}` | Update a product |
| `PATCH` | `/products/{id}/deactivate` | Deactivate a product |
| `PATCH` | `/products/{id}/activate` | Activate a product |
| `DELETE` | `/products/{id}` | Delete a product |
| `POST` | `/products/{id}/reserve` | Reserve stock for an order |
| `POST` | `/products/{id}/release` | Release previously reserved stock |

### Authentication and authorization

Requests use a JWT bearer token where required by the service's security configuration:

```http
Authorization: Bearer <JWT>
```

Product catalogue administration (create, update, activate/deactivate and delete) is restricted to the `ADMIN` role. Product queries require authentication according to the current security configuration.

### Stock operations

The reserve and release endpoints are backend-to-backend operations. Their requests are made by Order Service and require the internal service token in addition to the request authentication:

```http
X-Internal-Service-Token: <INTERNAL_SERVICE_TOKEN>
```

Do not expose this token to browser/mobile clients or commit its value. It is configured through the root `.env` file and injected into the services by Docker Compose.

The request DTOs (`StockReservationRequestDTO` and `StockReleaseRequestDTO`) define the exact JSON body for these operations.

## Stock workflow

### Reservation

1. A client submits an order to Order Service.
2. Order Service calls Product Service's reserve endpoint.
3. Product Service checks the product and available quantity.
4. The stock update is applied only when the requested quantity can be reserved.
5. Order Service continues the order workflow based on the downstream result.

### Release

1. A client cancels an order through Order Service.
2. Order Service calls Product Service's release endpoint.
3. Product Service restores the previously reserved quantity.
4. Order Service completes the cancellation.

The stock operations are coordinated over HTTP; the services keep their own persistence. They do not share a database transaction.

## Configuration and profiles

The service supports:

- `dev`: local development configuration.
- `docker`: PostgreSQL connection to `productdb` through the Compose network.

Docker Compose supplies the database credentials, JWT configuration and `INTERNAL_SERVICE_TOKEN` through environment variables. The root `.env.example` documents the variable names. Copy it to `.env` and set local values before starting the complete application.

For container-to-container calls, Order Service uses the Compose hostname `product-service` and port `8082`, not `localhost`.

## Run locally

For the complete setup, follow the root [`README.md`](../README.md).

From this directory, with the required database and environment configuration available:

```powershell
.\mvnw.cmd spring-boot:run
```

Build the service:

```powershell
.\mvnw.cmd clean package
```

The Docker image used by the Compose stack is `product-service:1.0`. From the repository root, build it with:

```powershell
docker build -t product-service:1.0 .\product-service
```

## Health and metrics

- Health: `GET http://localhost:8082/actuator/health`
- Prometheus metrics: `GET http://localhost:8082/actuator/prometheus`

Prometheus scrapes this endpoint as part of the shared monitoring environment. See [`monitoring/README.md`](../monitoring/README.md).

## Related components

- [`order-service`](../order-service/README.md) calls this service to retrieve product information and reserve/release stock.
- [`user-service`](../user-service/README.md) issues the JWT used by clients and validated by this service.
- The root [`README.md`](../README.md) documents the complete Docker Compose workflow.
