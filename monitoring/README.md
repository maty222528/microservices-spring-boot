# Monitoring

This directory contains the Prometheus scrape configuration for the three Spring Boot microservices. Grafana provides the interface for exploring metrics, dashboards and alerts.

## Components

| Component | Purpose | Local URL |
|---|---|---|
| Prometheus | Scrapes and stores application metrics | `http://localhost:9090` |
| Grafana | Metrics visualization, dashboards and alerting | `http://localhost:3000` |

Both components are started by the root `docker-compose.yml`.

## Prometheus configuration

The scrape configuration is stored in [`prometheus.yml`](prometheus.yml).

The configuration uses:

- Scrape interval: `15s`
- Evaluation interval: `15s`
- Metrics path: `/actuator/prometheus`

Configured targets:

| Job | Target |
|---|---|
| `user-service` | `user-service:8080` |
| `product-service` | `product-service:8082` |
| `order-service` | `order-service:8081` |

The target hostnames are Docker Compose service names. They are resolved inside the Compose network and are not intended to be used as browser hostnames.

## How metrics flow

1. Each Spring Boot service exposes metrics through Spring Boot Actuator at `/actuator/prometheus`.
2. Prometheus periodically scrapes each target using the Compose network.
3. Prometheus stores the collected time series in its named Docker volume.
4. Grafana queries Prometheus as a data source to display dashboards and evaluate configured alerts.

## Start and verify

From the repository root:

```powershell
docker compose up -d
docker compose ps
```

Open Prometheus at `http://localhost:9090`, then select **Status → Targets**. The three service targets should become healthy once their services are ready.

Open Grafana at `http://localhost:3000`. The administrator username and password are configured through `GRAFANA_USER` and `GRAFANA_PASSWORD` in the root `.env` file.

## Service endpoints

The metrics endpoints are also exposed on the host ports:

- User Service: `http://localhost:8080/actuator/prometheus`
- Order Service: `http://localhost:8081/actuator/prometheus`
- Product Service: `http://localhost:8082/actuator/prometheus`

Health endpoints:

- `http://localhost:8080/actuator/health`
- `http://localhost:8081/actuator/health`
- `http://localhost:8082/actuator/health`

## Data persistence

Prometheus data is stored in the `prometheus_data` Docker volume. Grafana data is stored in `grafana_data`. Both named volumes are declared in the root Compose file.

Stop containers without deleting the data:

```powershell
docker compose down
```

A full volume reset:

```powershell
docker compose down -v
```

**Warning:** `down -v` deletes the persisted monitoring data as well as PostgreSQL data and other Compose-managed named volumes.

## Troubleshooting

### A Prometheus target is down

1. Check container status with `docker compose ps`.
2. Check the affected service logs, for example `docker compose logs --tail 200 user-service`.
3. Verify that the service health endpoint responds.
4. Verify that `/actuator/prometheus` is enabled and reachable.
5. Reopen Prometheus **Status → Targets** and inspect the reported scrape error.

### Grafana is unavailable

Check that the container is running and inspect its logs:

```powershell
docker compose logs --tail 200 grafana
```

Verify the configured `GRAFANA_USER` and `GRAFANA_PASSWORD` values in `.env`.

## Related documentation

See the root [`README.md`](../README.md) for the full startup sequence and service documentation.
