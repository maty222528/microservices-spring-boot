package com.matias.orderservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class UserServiceClientConfig {

    @Bean
    public RestClient.Builder restClientBuilder() {

        return RestClient.builder();
    }
    
    @Bean
    public RestClient userServiceRestClient(
            RestClient.Builder builder,
            @Value("${user-service.base-url}") String baseUrl) {

        return builder
                .baseUrl(baseUrl)
                .build();
    }
}