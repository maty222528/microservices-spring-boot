
package com.matias.orderservice.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import io.micrometer.core.instrument.Timer;

@Component
public class OrderMetrics {

    private final Counter ordersCreatedCounter;
    private final Counter ordersCancelledCounter;
    private final Timer orderCreationTimer;
    private final Counter orderCreationErrorsCounter;

    public OrderMetrics(MeterRegistry meterRegistry) {

        this.ordersCreatedCounter = Counter.builder("orders.created")
                .description("Cantidad de ordenes creadas")
                .register(meterRegistry);

        this.ordersCancelledCounter = Counter.builder("orders.cancelled")
                .description("Cantidad de ordenes canceladas")
                .register(meterRegistry);

        this.orderCreationTimer = Timer.builder("orders.creation.time")
            .description("Tiempo empleado en crear una orden")
            .register(meterRegistry);

        this.orderCreationErrorsCounter = Counter.builder("orders.creation.errors")
            .description("Cantidad de errores al crear ordenes")
            .register(meterRegistry);
    }

    public void incrementOrdersCreated() {
        ordersCreatedCounter.increment();
    }

    public void incrementOrdersCancelled() {
        ordersCancelledCounter.increment();
    }

    public <T> T recordOrderCreationTime(
            java.util.function.Supplier<T> operation) {

        return orderCreationTimer.record(operation);
    }

    public void incrementOrderCreationErrors() {
        orderCreationErrorsCounter.increment();
    }
}
