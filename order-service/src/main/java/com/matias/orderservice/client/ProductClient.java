
package com.matias.orderservice.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import com.matias.orderservice.client.dto.ProductResponseDTO;
import com.matias.orderservice.client.dto.StockReservationRequestDTO;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;

@Component
public class ProductClient {

    private final RestClient restClient;

    @Value("${INTERNAL_SERVICE_TOKEN}")
    private String internalServiceToken;

    public ProductClient(
            @Qualifier("productRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @CircuitBreaker(
        name = "productService",
        fallbackMethod = "getProductByIdFallback"
    )
    @Retry(name = "productService")
    public ProductResponseDTO getProductById(Long productId) {
        try {
            return restClient.get()
                    .uri("/products/{id}", productId)
                    .header("Authorization", "Bearer " + getCurrentJwtToken())
                    .retrieve()
                    .body(ProductResponseDTO.class);
        } catch (RestClientResponseException ex) {
            throw translateException(ex);
        }
    }

    private ProductResponseDTO getProductByIdFallback(
            Long productId,
            Throwable exception) {

        throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "El servicio de productos no está disponible temporalmente",
                exception
        );
    }

    @CircuitBreaker(name = "productService")
    @Retry(name = "productService")
    public ProductResponseDTO reserveStock(
            Long productId,
            Integer quantity) {

        try {
            return restClient.post()
                .uri("/products/{id}/reserve", productId)
                .header("Authorization", "Bearer " + getCurrentJwtToken())
                .header("X-Internal-Service-Token", internalServiceToken)
                .body(new StockReservationRequestDTO(quantity))
                .retrieve()
                .body(ProductResponseDTO.class);

        } catch (RestClientResponseException ex) {
            throw translateException(ex);
        }
    }

    @CircuitBreaker(name = "productService")
    @Retry(name = "productService")
    public ProductResponseDTO releaseStock(
            Long productId,
            Integer quantity) {

        try {
            return restClient.post()
                .uri("/products/{id}/release", productId)
                .header("Authorization", "Bearer " + getCurrentJwtToken())
                .header("X-Internal-Service-Token", internalServiceToken)
                .body(new StockReservationRequestDTO(quantity))
                .retrieve()
                .body(ProductResponseDTO.class);

        } catch (RestClientResponseException ex) {
            throw translateException(ex);
        }
    }

    private ResponseStatusException translateException(
            RestClientResponseException ex) {

        return new ResponseStatusException(
                ex.getStatusCode(),
                "Error en product-service: " + ex.getStatusText(),
                ex);
    }


    private String getCurrentJwtToken() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof JwtAuthenticationToken jwtAuthentication) {
            return jwtAuthentication.getToken().getTokenValue();
        }

        throw new IllegalStateException(
                "No se encontró un JWT válido en el contexto de seguridad");
    }

}
