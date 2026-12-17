package com.matias.orderservice.security;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import com.matias.orderservice.mapper.OrderMapper;

@Configuration
public class JwtConfig {

    
    @Bean
    public JwtDecoder jwtDecoder(
            @Value("${jwt.secret}") String secret) {

        byte[] keyBytes = Decoders.BASE64.decode(secret);

        SecretKey signingKey = Keys.hmacShaKeyFor(keyBytes);

        return NimbusJwtDecoder
                .withSecretKey(signingKey)
                .build();
    }

    @Bean
        public OrderMapper orderMapper() {
            return org.mapstruct.factory.Mappers.getMapper(OrderMapper.class);
        }
}