
package com.matias.orderservice.health;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ProductServiceHealthIndicator implements HealthIndicator {

    private final RestClient restClient;
    private final long maxResponseTimeMs;

    public ProductServiceHealthIndicator(
            @Qualifier("productRestClient") RestClient restClient,
            @Value("${services.product-service.health.max-response-time-ms}")
            long maxResponseTimeMs) {

        this.restClient = restClient;
        this.maxResponseTimeMs = maxResponseTimeMs;
    }

    @Override
    public Health health() {

        long startTime = System.nanoTime();

        try {
            
            try {
                Thread.sleep(2000); // Retraso artificial de 2 segundos
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Se interrumpió la simulación de demora", ex);
            }

            restClient.get()
                    .uri("/actuator/health")
                    .retrieve()
                    .toBodilessEntity();

            long responseTime =
                    (System.nanoTime() - startTime) / 1_000_000;

            if (responseTime > maxResponseTimeMs) {
                return Health.status("DEGRADED")
                        .withDetail("service", "product-service")
                        .withDetail("responseTimeMs", responseTime)
                        .withDetail("maxResponseTimeMs", maxResponseTimeMs)
                        .withDetail("message", "El servicio responde lentamente")
                        .build();
            }

            return Health.up()
                    .withDetail("service", "product-service")
                    .withDetail("responseTimeMs", responseTime)
                    .withDetail("maxResponseTimeMs", maxResponseTimeMs)
                    .withDetail("message", "El servicio está disponible")
                    .build();

        } catch (RestClientException ex) {

            long responseTime =
                    (System.nanoTime() - startTime) / 1_000_000;

            return Health.down()
                    .withDetail("service", "product-service")
                    .withDetail("responseTimeMs", responseTime)
                    .withDetail("message", "El servicio no está disponible")
                    .build();
        }
    }
}
