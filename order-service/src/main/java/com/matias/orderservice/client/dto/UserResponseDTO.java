package com.matias.orderservice.client.dto;

public record UserResponseDTO(
        Long id,
        String name,
        String email
) {}