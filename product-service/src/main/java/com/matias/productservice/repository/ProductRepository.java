
package com.matias.productservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.matias.productservice.entity.Product;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByActiveTrue();

    List<Product> findByNameContainingIgnoreCase(String name);

    List<Product> findByActiveTrueAndNameContainingIgnoreCase(String name);

    //Esta operación evita el problema habitual de dos pedidos que leen simultáneamente el mismo stock y luego lo descuentan por separado.
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE Product p
        SET p.stock = p.stock - :quantity
        WHERE p.id = :productId
        AND p.active = true
        AND p.stock >= :quantity
        """)
    int reserveStock(
            @Param("productId") Long productId,
            @Param("quantity") Integer quantity);


            
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE Product p
        SET p.stock = p.stock + :quantity
        WHERE p.id = :productId
        """)
    int releaseStock(
            @Param("productId") Long productId,
            @Param("quantity") Integer quantity);
}
