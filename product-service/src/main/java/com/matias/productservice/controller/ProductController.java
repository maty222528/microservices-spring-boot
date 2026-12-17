
package com.matias.productservice.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.matias.productservice.dto.ProductRequestDTO;
import com.matias.productservice.dto.ProductResponseDTO;
import com.matias.productservice.dto.StockReleaseRequestDTO;
import com.matias.productservice.dto.StockReservationRequestDTO;
import com.matias.productservice.service.ProductService;

@RestController
@RequestMapping("/products")
public class ProductController {

    private static final Logger log =
            LoggerFactory.getLogger(ProductController.class);

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductResponseDTO> getAllProducts() {

        log.info("Consultando todos los productos");

        return productService.getAllProducts();
    }

    @GetMapping("/active")
    public List<ProductResponseDTO> getActiveProducts() {

        log.info("Consultando productos activos");

        return productService.getActiveProducts();
    }

    @GetMapping("/{id}")
    public ProductResponseDTO getProductById(@PathVariable Long id) {

        log.info("Consultando producto con ID: {}", id);

        return productService.getProductById(id);
    }

    @GetMapping("/search")
    public List<ProductResponseDTO> searchProductsByName(
            @RequestParam String name) {

        log.info("Buscando productos por nombre: {}", name);

        return productService.searchProductsByName(name);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponseDTO createProduct(
            @Valid @RequestBody ProductRequestDTO dto) {

        log.info("Creando un nuevo producto");

        return productService.createProduct(dto);
    }

    @PutMapping("/{id}")
    public ProductResponseDTO updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequestDTO dto) {

        log.info("Actualizando producto con ID: {}", id);

        return productService.updateProduct(id, dto);
    }

    @PatchMapping("/{id}/deactivate")
    public ProductResponseDTO deactivateProduct(@PathVariable Long id) {

        log.info("Desactivando producto con ID: {}", id);

        return productService.deactivateProduct(id);
    }

    @PatchMapping("/{id}/activate")
    public ProductResponseDTO activateProduct(@PathVariable Long id) {

        log.info("Activando producto con ID: {}", id);

        return productService.activateProduct(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long id) {

        log.info("Eliminando producto con ID: {}", id);

        productService.deleteProduct(id);
    }

    @PostMapping("/{id}/reserve")
    public ProductResponseDTO reserveStock(
            @PathVariable Long id,
            @Valid @RequestBody StockReservationRequestDTO dto) {

        log.info("Reservando stock del producto ID: {}", id);

        return productService.reserveStock(id, dto);
    }

    @PostMapping("/{id}/release")
    public ProductResponseDTO releaseStock(
            @PathVariable Long id,
            @Valid @RequestBody StockReleaseRequestDTO dto) {

        log.info("Liberando stock del producto ID: {}", id);

        return productService.releaseStock(id, dto);
    }
}
