# User Service

The **User Service** manages user accounts and authentication for the microservices application. It exposes a REST API, authenticates credentials, and issues signed JWT access tokens consumed by clients and the other microservices.

## Overview

| Property | Value |
|---|---|
| Port | `8080` |
| Local base URL | `http://localhost:8080` |
| Docker Compose hostname | `user-service` |
| Database in Docker | PostgreSQL `userdb` |
| Main responsibility | User management, login and role-based access |

## Responsibilities and capabilities

- Authenticate users with email and password.
- Generate a signed JWT after successful authentication.
- Create, list, retrieve, update and delete user records.
- Expose an administrator dashboard endpoint.
- Validate incoming DTOs and return structured API error responses.
- Expose health and Prometheus metrics through Spring Boot Actuator.

## Technology

- Java 21 and Spring Boot
- Spring Web and REST controllers
- Spring Security and JWT (JJWT)
- Spring Data JPA and Hibernate
- PostgreSQL in Docker; H2 for the local development profile where configured
- Jakarta Bean Validation
- BCrypt password hashing
- Maven
- MapStruct / DTO mapping
- Spring Boot Actuator

Check `pom.xml` and the profile-specific properties for the exact dependency versions and active configuration.

## Architecture and package responsibilities

The service follows a layered architecture. HTTP controllers handle transport concerns, the service layer contains business logic, repositories abstract persistence, and DTOs define the API contract.

```text
HTTP request
    |
    v
Controller
    |
    v
Service  <----> Mapper <----> DTOs
    |
    v
Repository
    |
    v
Spring Data JPA / Hibernate
    |
    v
Database (H2 in dev / PostgreSQL in Docker)
```

| Package | Responsibility |
|---|---|
| `controller` | REST endpoints and HTTP request/response handling |
| `service` | User-related business logic |
| `repository` | Database access through Spring Data JPA |
| `entity` | Persisted domain entities |
| `dto` | Request and response models exposed by the API |
| `mapper` | Conversion between DTOs and entities |
| `security` | Authentication, JWT handling, user details and authorization |
| `exception` | Business exceptions and centralized error handling |
| `config` | Application configuration and development data initialization |

DTOs prevent the persistence entity from becoming the public API contract and allow the service to control which fields are accepted or returned.

## Authentication and authorization

### Login flow

1. The client sends an email and password to `POST /auth/login`.
2. The controller delegates credential verification to Spring Security's authentication manager.
3. The configured authentication provider loads the user and verifies the password hash.
4. After successful authentication, the JWT service creates a signed access token.
5. The response returns the token and its type (`Bearer`).

The token includes the user's identifier in the `userId` claim and role information. Downstream services use these claims to identify the caller and apply authorization rules.

### Security characteristics

- Passwords are hashed with `BCryptPasswordEncoder`; plaintext passwords should never be stored.
- The API uses stateless authentication for bearer-token requests.
- Protected requests send `Authorization: Bearer <JWT>`.
- Roles include `USER` and `ADMIN`.
- The access-token expiration is controlled by the JWT configuration. The development configuration used during the project set it to 30 minutes; check the active properties before relying on that value.

### Endpoint access

The implemented security configuration permits the login route, requires authentication for protected user operations, and restricts administrative operations such as `DELETE /users/**` and `/admin/**` to `ADMIN`. The effective rules are defined in `SecurityConfig`.

## API reference

All paths are relative to `http://localhost:8080`.

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/auth/login` | Public | Authenticate and obtain a JWT |
| `GET` | `/users` | Authenticated | List users |
| `GET` | `/users/{id}` | Authenticated | Retrieve a user by ID |
| `POST` | `/users` | Authenticated according to current security rules | Create a user |
| `PUT` | `/users/{id}` | Authenticated | Update a user |
| `DELETE` | `/users/{id}` | `ADMIN` | Delete a user |
| `GET` | `/admin/dashboard` | `ADMIN` | Administrative authorization test endpoint |

### Login request

```http
POST /auth/login
Content-Type: application/json
```

```json
{
  "email": "user@example.com",
  "password": "<password>"
}
```

A successful response contains an access token and the token type:

```json
{
  "token": "<JWT>",
  "type": "Bearer"
}
```

Use the actual DTO definitions (`LoginRequestDTO` and `AuthResponseDTO`) as the source of truth if the response contract changes.

### Calling a protected endpoint

```http
GET /users
Authorization: Bearer <JWT>
```

### Relevant HTTP responses

| Status | Meaning |
|---|---|
| `200 OK` | Request completed successfully |
| `201 Created` | User created |
| `204 No Content` | User deleted |
| `400 Bad Request` | Invalid request or validation failure |
| `401 Unauthorized` | Missing/invalid/expired token or invalid credentials |
| `403 Forbidden` | Authenticated caller lacks the required role |
| `404 Not Found` | Requested user does not exist |

The application centralizes business/API error handling and returns structured JSON error responses. Security errors use a consistent error response containing request context.

## Validation and exception handling

Request DTOs use Jakarta Bean Validation annotations such as `@NotBlank`, `@Email` and `@Size`, triggered by `@Valid` in controller methods. Business errors such as a missing user are represented by application exceptions. A global `@ControllerAdvice` translates exceptions into appropriate HTTP responses.

## Configuration and profiles

The service uses Spring profiles to separate local development from container execution:

- `dev`: local development configuration; H2 is used where configured.
- `docker`: connects to PostgreSQL database `userdb` over the Docker Compose network.

The root `.env.example` lists the environment variables used by the complete application. Create `.env` in the repository root before starting Docker Compose. Do not commit `.env`, real passwords or JWT secrets.

The Docker database connection is configured by the Compose environment, including the service-specific database username and password. The host `postgres` is the Compose service name; `localhost` is not used for container-to-container database connections.

## Run locally

For the complete application, including PostgreSQL, Product Service, Order Service and monitoring, follow the root [`README.md`](../README.md).

To run this service directly in the development profile, make sure its required local configuration is available, then execute from this directory:

```powershell
.\mvnw.cmd spring-boot:run
```

Build and run verification/tests:

```powershell
.\mvnw.cmd clean verify
```

The local profile's database and JWT settings are defined in `src/main/resources/application-dev.properties` and `application.properties`. Inspect the active profile before starting the service.

## Automated tests

The automated test suite is under `src/test`. It covers the service layer and key controllers, including authentication and administrative functionality. Run:

```powershell
.\mvnw.cmd clean verify
```

## Health and metrics

- Health: `GET http://localhost:8080/actuator/health`
- Prometheus metrics: `GET http://localhost:8080/actuator/prometheus`

Prometheus scrapes this service as part of the shared monitoring setup. See [`monitoring/README.md`](../monitoring/README.md).

## Related components

- [`order-service`](../order-service/README.md) uses the authenticated user's identity when creating and managing orders.
- [`product-service`](../product-service/README.md) and Order Service validate JWTs issued by this service.
- The root [`README.md`](../README.md) explains the complete architecture and how to start the application.
