package com.matias.orderservice.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.matias.orderservice.dto.OrderRequestDTO;
import com.matias.orderservice.dto.OrderResponseDTO;
import com.matias.orderservice.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;


@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Crear pedido
    /*@PostMapping
    public ResponseEntity<OrderResponseDTO> createOrder(
            @Valid @RequestBody OrderRequestDTO dto,
            @AuthenticationPrincipal Jwt jwt) {

        Number userIdClaim = jwt.getClaim("userId");

        Long authenticatedUserId = userIdClaim.longValue();

        OrderResponseDTO response =
                orderService.createOrder(dto, authenticatedUserId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }*/

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponseDTO createOrder(
            @Valid @RequestBody OrderRequestDTO dto,
            @AuthenticationPrincipal Jwt jwt) {

        Long authenticatedUserId =
                ((Number) jwt.getClaim("userId")).longValue();

        return orderService.createOrder(dto, authenticatedUserId);
    }



    // Listar todos los pedidos
    /*@GetMapping
    public List<OrderResponseDTO> getAllOrders() {
        return orderService.getAllOrders();
    }*/
   // Listar pedidos con paginación y ordenamiento
    @GetMapping
    public Page<OrderResponseDTO> getAllOrders(
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return orderService.getAllOrders(pageable);
    }

    // Buscar pedido por ID
   @GetMapping("/{id}")
    public OrderResponseDTO getOrderById(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        Long authenticatedUserId =
                ((Number) jwt.getClaim("userId")).longValue();

        List<String> roles = jwt.getClaimAsStringList("roles");

        boolean isAdmin = roles != null
                && roles.contains("ROLE_ADMIN");

        return orderService.getOrderById(
                id,
                authenticatedUserId,
                isAdmin);
    }

    // Buscar pedidos por usuario
    @GetMapping("/user/{userId}")
    public List<OrderResponseDTO> getOrdersByUserId(
            @PathVariable Long userId,
            @AuthenticationPrincipal Jwt jwt) {

        Long authenticatedUserId =
                ((Number) jwt.getClaim("userId")).longValue();

        List<String> roles = jwt.getClaimAsStringList("roles");

        boolean isAdmin = roles != null
                && roles.contains("ROLE_ADMIN");

        return orderService.getOrdersByUserId(
                userId,
                authenticatedUserId,
                isAdmin);
    }

    // Cancelar pedido
    // Cancelar pedido
    @PatchMapping("/{id}/cancel")
    public OrderResponseDTO cancelOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        Long authenticatedUserId =
                ((Number) jwt.getClaim("userId")).longValue();

        List<String> roles = jwt.getClaimAsStringList("roles");

        boolean isAdmin = roles != null
                && roles.contains("ROLE_ADMIN");

        return orderService.cancelOrder(
                id,
                authenticatedUserId,
                isAdmin);
    }

        // Confirmar pedido
    @PatchMapping("/{id}/confirm")
    public OrderResponseDTO confirmOrder(@PathVariable Long id) {
        return orderService.confirmOrder(id);
    }

    // Enviar pedido
    @PatchMapping("/{id}/ship")
    public OrderResponseDTO shipOrder(@PathVariable Long id) {
        return orderService.shipOrder(id);
    }

    // Entregar pedido
    @PatchMapping("/{id}/deliver")
    public OrderResponseDTO deliverOrder(@PathVariable Long id) {
        return orderService.deliverOrder(id);
    }
}