package com.matias.orderservice.client;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.matias.orderservice.client.dto.UserResponseDTO;
import com.matias.orderservice.exception.UserServiceException;

@Component
public class UserServiceClient {

    private final RestClient restClient;

    public UserServiceClient(RestClient userServiceRestClient) {
        this.restClient = userServiceRestClient;
    }

    public UserResponseDTO getUserById(
        Long userId,
        String authorizationHeader) {

        try {
            return restClient
                    .get()
                    .uri("/users/{id}", userId)
                    .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                    .retrieve()
                    .body(UserResponseDTO.class);

        } catch (RestClientResponseException ex) {

            throw new UserServiceException(
                    "Error del user-service: HTTP " + ex.getStatusCode().value(),
                    ex.getStatusCode()
            );

        } catch (ResourceAccessException ex) {

            throw new UserServiceException(
                    "No se pudo establecer conexión con user-service",
                    HttpStatus.SERVICE_UNAVAILABLE
            );
        }
    }
}