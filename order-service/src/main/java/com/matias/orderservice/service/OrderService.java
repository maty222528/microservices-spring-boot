package com.matias.orderservice.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.matias.orderservice.client.ProductClient;
import com.matias.orderservice.dto.OrderRequestDTO;
import com.matias.orderservice.dto.OrderResponseDTO;
import com.matias.orderservice.entity.Order;
import com.matias.orderservice.entity.OrderStatus;
import com.matias.orderservice.mapper.OrderMapper;
import com.matias.orderservice.metrics.OrderMetrics;
import com.matias.orderservice.repository.OrderRepository;

import com.matias.orderservice.exception.ResourceNotFoundException;
import com.matias.orderservice.exception.InvalidOrderOperationException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.matias.orderservice.client.ProductClient;
import com.matias.orderservice.client.dto.ProductResponseDTO;
import com.matias.orderservice.metrics.OrderMetrics;


@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final ProductClient productClient;
    private final OrderMetrics orderMetrics;
    

    public OrderService(
        OrderRepository orderRepository,
        OrderMapper orderMapper,
        ProductClient productClient,
        OrderMetrics orderMetrics) {

        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.productClient = productClient;
        this.orderMetrics = orderMetrics;
    }

    //Supplier<T> representa una operación que devuelve un resultado de tipo T. 
    //Es una expresión lambda que le entrega al Timer la operación que debe medir.El Timer se ocupa de registrar automáticamente cuánto tarda
    public OrderResponseDTO createOrder(
            OrderRequestDTO dto,
            Long authenticatedUserId) {

        try {
            return orderMetrics.recordOrderCreationTime(
                    () -> createOrderInternal(dto, authenticatedUserId)
            );

        } catch (RuntimeException ex) {

            orderMetrics.incrementOrderCreationErrors();

            throw ex;
        }
    }

    private OrderResponseDTO createOrderInternal(
            OrderRequestDTO dto,
            Long authenticatedUserId) {

        // 1. Consultar el producto
        ProductResponseDTO product =
                productClient.getProductById(dto.getProductId());

        // 2. Validar que esté activo
        if (!product.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El producto no está activo");
        }

        // 3. Reservar el stock
        ProductResponseDTO reservedProduct =
                productClient.reserveStock(
                        dto.getProductId(),
                        dto.getQuantity());

        // 4. Calcular el total
        BigDecimal total = reservedProduct.getPrice()
                .multiply(BigDecimal.valueOf(dto.getQuantity()));

        // 5. Construir el pedido
        Order order = new Order();

        order.setUserId(authenticatedUserId);
        order.setProductId(reservedProduct.getId());
        order.setProductName(reservedProduct.getName());
        order.setQuantity(dto.getQuantity());
        order.setUnitPrice(reservedProduct.getPrice());
        order.setTotal(total);
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());

        // 6. Guardar el pedido
        Order savedOrder;

        try {

            savedOrder = orderRepository.saveAndFlush(order);
            orderMetrics.incrementOrdersCreated();

        } catch (RuntimeException ex) {

            // Si falla el guardado, devolver el stock reservado
            try {

                productClient.releaseStock(
                        dto.getProductId(),
                        dto.getQuantity());

            } catch (RuntimeException compensationException) {

                // Conservar también el error de la compensación
                ex.addSuppressed(compensationException);
            }

            // Propagar el error original
            throw ex;
        }

        // Convertir a DTO
        return orderMapper.toResponseDTO(savedOrder);
    }


    

    // Buscar pedido por ID
    public OrderResponseDTO getOrderById(
        Long id,
        Long authenticatedUserId,
        boolean isAdmin) {

    Order order = orderRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Pedido no encontrado: " + id));

    validateOwnership(order, authenticatedUserId, isAdmin);

    return orderMapper.toResponseDTO(order);
}

    // Buscar todos los pedidos
    /*public List<OrderResponseDTO> getAllOrders() {

        return orderRepository.findAll()
                .stream()
                .map(orderMapper::toResponseDTO)
                .toList();
    }*/

    public Page<OrderResponseDTO> getAllOrders(Pageable pageable) {

        // Consultamos los pedidos en la base de datos aplicando paginación.
        // Convertimos cada Order en OrderResponseDTO y conservamos los datos de paginación.
        return orderRepository.findAll(pageable)
                .map(orderMapper::toResponseDTO);
    }

    // Buscar pedidos de un usuario
    public List<OrderResponseDTO> getOrdersByUserId(
        Long userId,
        Long authenticatedUserId,
        boolean isAdmin) {

        if (!isAdmin && !userId.equals(authenticatedUserId)) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "No tenés permisos para consultar pedidos de otro usuario");
        }

        return orderRepository.findByUserId(userId)
                .stream()
                .map(orderMapper::toResponseDTO)
                .toList();
        }

    // Cancelar pedido
    public OrderResponseDTO cancelOrder(
            Long id,
            Long authenticatedUserId,
            boolean isAdmin) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Pedido no encontrado: " + id));

        validateOwnership(order, authenticatedUserId, isAdmin);

        if (order.getStatus() != OrderStatus.PENDING &&
                order.getStatus() != OrderStatus.CONFIRMED) {

            throw new InvalidOrderOperationException(
                    "No se puede cancelar un pedido en estado: " + order.getStatus()
            );
        }

        // 1. Devolver el stock reservado
        productClient.releaseStock(
                order.getProductId(),
                order.getQuantity());

        // 2. Cambiar el estado y guardar
        order.setStatus(OrderStatus.CANCELLED);

        try {
            Order savedOrder = orderRepository.saveAndFlush(order);

            orderMetrics.incrementOrdersCancelled();

            return orderMapper.toResponseDTO(savedOrder);

        } catch (RuntimeException persistenceException) {

            // 3. Si falla el guardado, volver a reservar el stock
            try {
                productClient.reserveStock(
                        order.getProductId(),
                        order.getQuantity());

            } catch (RuntimeException compensationException) {
                persistenceException.addSuppressed(compensationException);
            }

            throw persistenceException;
        }
    }

    private void validateStatus(Order order, OrderStatus expectedStatus) {

        if (order.getStatus() != expectedStatus) {
            throw new InvalidOrderOperationException(
                    "Operación no permitida. Estado actual: " + order.getStatus()
            );
        }
    }

    // Confirmar pedido
    public OrderResponseDTO confirmOrder(Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Pedido no encontrado: " + id)
                );

        validateStatus(order, OrderStatus.PENDING);

        order.setStatus(OrderStatus.CONFIRMED);

        return orderMapper.toResponseDTO(orderRepository.save(order));
    }

    // Enviar pedido
    public OrderResponseDTO shipOrder(Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Pedido no encontrado: " + id)
                );

        validateStatus(order, OrderStatus.CONFIRMED);

        order.setStatus(OrderStatus.SHIPPED);

        return orderMapper.toResponseDTO(orderRepository.save(order));
    }

    // Entregar pedido
    public OrderResponseDTO deliverOrder(Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Pedido no encontrado: " + id)
                );

        validateStatus(order, OrderStatus.SHIPPED);

        order.setStatus(OrderStatus.DELIVERED);

        return orderMapper.toResponseDTO(orderRepository.save(order));
    }

    private void validateOwnership(
        Order order,
        Long authenticatedUserId,
        boolean isAdmin) {

    if (!isAdmin && !order.getUserId().equals(authenticatedUserId)) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "No tenés permisos para acceder a este pedido");
    }
}
}