# Database

This directory contains the SQL initialization script used by the PostgreSQL container in the Docker Compose environment.

## Database layout

The application uses one PostgreSQL server and a separate database for each microservice:

| Database | Owner/service | Docker connection database |
|---|---|---|
| `userdb` | User Service | `userdb` |
| `productdb` | Product Service | `productdb` |
| `orderdb` | Order Service | `orderdb` |

The separation keeps each service's persistence boundary independent. Each service connects to its own database using its configured database username and password. Services do not share JPA entities or repositories.

## Initialization script

The script is located at:

```text
database/init/01-create-databases.sql
```

Docker Compose mounts `database/init` into the PostgreSQL container's `/docker-entrypoint-initdb.d` directory. The official PostgreSQL image executes initialization scripts from this directory when it initializes a new, empty data directory.

The script creates the databases required by the microservices. It is an initial bootstrap script, not a database migration tool. It is not automatically re-applied to an already initialized persistent PostgreSQL volume.

## Configuration

The PostgreSQL container is configured in the root `docker-compose.yml` and uses the root `.env` values:

- `POSTGRES_USER`
- `POSTGRES_PASSWORD`

The individual services use their own connection credentials:

- User Service: `USER_DB_USER`, `USER_DB_PASSWORD`
- Product Service: `PRODUCT_DB_USER`, `PRODUCT_DB_PASSWORD`
- Order Service: `ORDER_DB_USER`, `ORDER_DB_PASSWORD`

The root `.env.example` contains placeholder values. Copy it to `.env` and set local values before starting the application. Never commit `.env` or real credentials.

Inside the Compose network, the database hostname is `postgres`. From a tool running on the host machine, connect through the published host port `5432` using `localhost`.

## Start and verify PostgreSQL

From the repository root:

```powershell
docker compose up -d postgres
docker compose ps postgres
docker compose logs postgres
```

The PostgreSQL service uses the named Docker volume `postgres_data`, so database data persists when containers are stopped or recreated.

## Initialization behavior and reset

Initialization scripts run only when PostgreSQL initializes an empty data directory. Editing `01-create-databases.sql` does not change databases already stored in the persistent volume.

To reset the local environment and re-run initialization:

```powershell
docker compose down -v
docker compose up -d postgres
```

**Warning:** `docker compose down -v` removes all named volumes declared by the Compose project, not only PostgreSQL. This includes database data and the Prometheus/Grafana persisted data. Use it only when you intentionally want a full local reset.

## Related documentation

- Root [`README.md`](../README.md): complete application startup and shutdown.
- [`user-service/README.md`](../user-service/README.md): User Service persistence configuration.
- [`product-service/README.md`](../product-service/README.md): Product Service persistence configuration.
- [`order-service/README.md`](../order-service/README.md): Order Service persistence configuration.
