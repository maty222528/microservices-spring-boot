# Order Service

The **Order Service** manages the order lifecycle. It creates and retrieves orders, applies ownership and role rules, and coordinates product stock operations with Product Service. It communicates with downstream services over HTTP using Spring `RestClient`.

## Overview

| Property | Value |
|---|---|
| Port | `8081` |
| Local base URL | `http://localhost:8081` |
| Docker Compose hostname | `order-service` |
| Database in Docker | PostgreSQL `orderdb` |
| Main responsibility | Order creation, retrieval and status transitions |

## Responsibilities and capabilities

- Create an order for the authenticated user.
- Retrieve orders, including paginated listing and user-specific queries.
- Enforce order ownership for user-level operations.
- Allow administrative operations according to configured role rules.
- Reserve product stock during order creation.
- Release reserved stock when an order is cancelled.
- Confirm, ship and deliver orders through status-transition endpoints.
- Communicate with User Service and Product Service through HTTP clients.
- Apply Resilience4j Retry and Circuit Breaker policies to Product Service communication.
- Expose health and Prometheus metrics through Spring Boot Actuator.

## Technology

- Java 21 and Spring Boot
- Spring Web / REST
- Spring Security OAuth2 Resource Server and JWT
- Spring Data JPA and Hibernate
- PostgreSQL
- Spring `RestClient`
- Resilience4j Circuit Breaker and Retry
- MapStruct and DTOs
- Spring Boot Actuator
- Maven

Check `pom.xml` and the active profile for exact dependency versions.

## Architecture and package responsibilities

```text
HTTP request
    |
    v
OrderController
    |
    v
OrderService
    |                         |
    v                         +----> UserServiceClient
OrderRepository               |
    |                         +----> ProductClient
    v                                  |
orderdb (PostgreSQL)                   v
                               Product Service
```

| Package | Responsibility |
|---|---|
| `controller` | Order REST endpoints |
| `service` | Order lifecycle, business rules and ownership checks |
| `repository` | Order persistence and queries |
| `entity` | Order entity and status model |
| `dto` | Order request/response and error contracts |
| `mapper` | Mapping between entities and DTOs |
| `client` | HTTP clients and downstream DTOs for User/Product services |
| `config` | RestClient configuration and related application setup |
| `security` | JWT resource-server and HTTP security configuration |
| `exception` | Business exceptions and global API error handling |
| `health` | Downstream Product Service health indicator |
| `metrics` | Order-related application metrics |

## API reference

All paths are relative to `http://localhost:8081`.

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/orders` | Create an order for the authenticated user |
| `GET` | `/orders` | List orders (paginated) |
| `GET` | `/orders/{id}` | Retrieve an order by ID |
| `GET` | `/orders/user/{userId}` | Retrieve orders for a user |
| `PATCH` | `/orders/{id}/cancel` | Cancel an order and release stock |
| `PATCH` | `/orders/{id}/confirm` | Confirm an order |
| `PATCH` | `/orders/{id}/ship` | Mark an order as shipped |
| `PATCH` | `/orders/{id}/deliver` | Mark an order as delivered |

Protected endpoints require:

```http
Authorization: Bearer <JWT>
```

### Identity and ownership

The authenticated user's `userId` claim is used when creating an order; the client does not choose the owner by supplying an arbitrary user identifier. When users retrieve or cancel orders, the service checks ownership. An administrator can perform the cross-user operations allowed by the security/business rules.

### Pagination

`GET /orders` is paginated. Its defaults are:

- `page=0`
- `size=10`
- sorted by `createdAt` descending

The endpoint accepts pagination parameters supported by the controller. Check `OrderController` for the exact parameter names and any additional sort options.

## Communication with other services

### User Service

The service has a `UserServiceClient` configured through `USER_SERVICE_BASE_URL`. It is used for user-related lookups/integration as implemented by the client.

### Product Service

The service uses `ProductClient` and `SERVICES_PRODUCT_SERVICE_URL` to communicate with Product Service.

In Docker Compose, the internal URLs are:

```text
USER_SERVICE_BASE_URL=http://user-service:8080
SERVICES_PRODUCT_SERVICE_URL=http://product-service:8082
```

Do not replace these with `localhost` inside containers: each container resolves the other service by its Compose service name.

### Stock reservation and release

- Order creation calls Product Service to reserve the requested quantity.
- Order cancellation calls Product Service to release the reserved quantity.
- The internal service token is sent in `X-Internal-Service-Token` for these protected stock operations.
- The caller's JWT is propagated where required by the downstream request.

The internal token is configured with `INTERNAL_SERVICE_TOKEN`. Keep its real value in the root `.env` file and never publish it.

## Resilience

Product Service communication is configured with Resilience4j policies:

- **Retry:** retries eligible failed downstream calls according to the configured policy.
- **Circuit Breaker:** prevents repeated calls to a failing downstream service while the circuit is open.

The exact thresholds, wait durations and retry counts are configuration-dependent; consult the service properties rather than assuming fixed values.

## Configuration and profiles

The service supports `dev` and `docker` Spring profiles. The Docker profile connects to PostgreSQL `orderdb`. Compose supplies:

- Database URL, username and password.
- JWT configuration.
- `USER_SERVICE_BASE_URL`.
- `SERVICES_PRODUCT_SERVICE_URL`.
- `INTERNAL_SERVICE_TOKEN`.

The root `.env.example` documents the required environment variables. Create `.env` in the repository root before starting Docker Compose.

## Run locally

For the full environment, including PostgreSQL and downstream services, follow the root [`README.md`](../README.md).

From this directory, with the database and downstream services reachable and the required environment configuration available:

```powershell
.\mvnw.cmd spring-boot:run
```

Build the service:

```powershell
.\mvnw.cmd clean package
```

Build its Docker image from the repository root:

```powershell
docker build -t order-service:1.0 .\order-service
```

## Health and metrics

- Health: `GET http://localhost:8081/actuator/health`
- Prometheus metrics: `GET http://localhost:8081/actuator/prometheus`

The service includes a Product Service health indicator. See [`monitoring/README.md`](../monitoring/README.md) for the shared monitoring setup.

## Tests and validation

The current automated test suite in this service is not as extensive as the User Service suite. The service has been built and validated through manual integration scenarios, including creating an order, reserving stock, cancelling the order and confirming that stock is released.

Do not infer comprehensive automated test coverage from a successful Maven build or healthy container status.

## Related components

- [`user-service`](../user-service/README.md) issues the JWT used by clients and supplies user identity.
- [`product-service`](../product-service/README.md) provides product data and stock reservation/release operations.
- The root [`README.md`](../README.md) documents the complete architecture and startup workflow.
