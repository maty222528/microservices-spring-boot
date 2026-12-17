package com.matias.orderservice.mapper;

import org.mapstruct.Mapper;

import com.matias.orderservice.dto.OrderResponseDTO;
import com.matias.orderservice.entity.Order;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    OrderResponseDTO toResponseDTO(Order order);
}