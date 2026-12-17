
package com.matias.productservice.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.matias.productservice.dto.ProductRequestDTO;
import com.matias.productservice.dto.ProductResponseDTO;
import com.matias.productservice.entity.Product;
import com.matias.productservice.mapper.ProductMapper;
import com.matias.productservice.repository.ProductRepository;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

import com.matias.productservice.dto.StockReservationRequestDTO;

import com.matias.productservice.dto.StockReleaseRequestDTO;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductService(
            ProductRepository productRepository,
            ProductMapper productMapper) {

        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    public List<ProductResponseDTO> getAllProducts() {

        return productRepository.findAll()
                .stream()
                .map(productMapper::toResponseDTO)
                .toList();
    }

    public List<ProductResponseDTO> getActiveProducts() {

        return productRepository.findByActiveTrue()
                .stream()
                .map(productMapper::toResponseDTO)
                .toList();
    }

    public ProductResponseDTO getProductById(Long id) {

        Product product = findProductById(id);

        return productMapper.toResponseDTO(product);
    }

    public List<ProductResponseDTO> searchProductsByName(String name) {

        return productRepository
                .findByActiveTrueAndNameContainingIgnoreCase(name)
                .stream()
                .map(productMapper::toResponseDTO)
                .toList();
    }

    public ProductResponseDTO createProduct(ProductRequestDTO dto) {

        Product product = productMapper.toEntity(dto);

        product.setId(null);
        product.setActive(true);

        Product savedProduct = productRepository.save(product);

        return productMapper.toResponseDTO(savedProduct);
    }

    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO dto) {

        Product product = findProductById(id);

        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());

        Product updatedProduct = productRepository.save(product);

        return productMapper.toResponseDTO(updatedProduct);
    }

    public ProductResponseDTO deactivateProduct(Long id) {

        Product product = findProductById(id);

        product.setActive(false);

        Product updatedProduct = productRepository.save(product);

        return productMapper.toResponseDTO(updatedProduct);
    }

    public ProductResponseDTO activateProduct(Long id) {

        Product product = findProductById(id);

        product.setActive(true);

        Product updatedProduct = productRepository.save(product);

        return productMapper.toResponseDTO(updatedProduct);
    }

    public void deleteProduct(Long id) {

        Product product = findProductById(id);

        productRepository.delete(product);
    }

    private Product findProductById(Long id) {

        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Producto no encontrado: " + id));
    }

    //La transacción garantiza que la operación se gestione dentro de un contexto transaccional.
    @Transactional
    public ProductResponseDTO reserveStock(
            Long productId,
            StockReservationRequestDTO dto) {

        // Intentar reservar y descontar el stock
        int updatedRows = productRepository.reserveStock(
                productId,
                dto.getQuantity());

        // Si no se modificó ninguna fila, debemos identificar el motivo
        if (updatedRows == 0) {

            Product product = findProductById(productId);

            if (!product.isActive()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El producto no está activo");
            }

            if (product.getStock() < dto.getQuantity()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Stock insuficiente para el producto");
            }

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se pudo reservar el stock");
        }

        // Recuperar el producto actualizado
        Product updatedProduct = findProductById(productId);

        return productMapper.toResponseDTO(updatedProduct);
    }



    @Transactional
    public ProductResponseDTO releaseStock(
            Long productId,
            StockReleaseRequestDTO dto) {

        int updatedRows = productRepository.releaseStock(
                productId,
                dto.getQuantity());

        if (updatedRows == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Producto no encontrado: " + productId);
        }

        Product updatedProduct = findProductById(productId);

        return productMapper.toResponseDTO(updatedProduct);
    }
}
