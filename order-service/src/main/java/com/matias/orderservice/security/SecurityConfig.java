
package com.matias.orderservice.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            CustomAuthenticationEntryPoint authenticationEntryPoint,
            CustomAccessDeniedHandler accessDeniedHandler,
            JwtAuthenticationConverter jwtAuthenticationConverter)
            throws Exception {

        http
            .csrf(AbstractHttpConfigurer::disable)

            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
            )

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(authenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler)
            )

            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                        "/actuator/health",
                        "/actuator/health/**",
                        "/actuator/prometheus",
                        "/actuator/prometheus/**",
                        "/error"
                    ).permitAll()
                .requestMatchers("/h2-console/**").permitAll()

                // Consultar todas las órdenes: solamente ADMIN
                .requestMatchers(HttpMethod.GET, "/orders")
                    .hasRole("ADMIN")

                // Consultar órdenes de un usuario: autenticado.
                // La propiedad se verificará en OrderService.
                .requestMatchers(HttpMethod.GET, "/orders/user/**")
                    .authenticated()

                // Consultar una orden: autenticado.
                // La propiedad se verificará en OrderService.
                .requestMatchers(HttpMethod.GET, "/orders/*")
                    .authenticated()

                // Crear orden
                .requestMatchers(HttpMethod.POST, "/orders")
                    .authenticated()

                // Cancelar orden: autenticado.
                // La propiedad se verificará en OrderService.
                .requestMatchers(HttpMethod.PATCH, "/orders/*/cancel")
                    .authenticated()

                // Confirmar, enviar y entregar: ADMIN
                .requestMatchers(HttpMethod.PATCH,
                    "/orders/*/confirm",
                    "/orders/*/ship",
                    "/orders/*/deliver")
                    .hasRole("ADMIN")

                .anyRequest().authenticated()
            )

            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .jwtAuthenticationConverter(jwtAuthenticationConverter)
                )
            );

        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        var authoritiesConverter =
                new org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("roles");
        authoritiesConverter.setAuthorityPrefix("");

        var authenticationConverter =
                new JwtAuthenticationConverter();

        authenticationConverter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return authenticationConverter;
    }
}
