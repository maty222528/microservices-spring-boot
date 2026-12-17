
package com.matias.orderservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

import com.matias.orderservice.entity.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

     List<Order> findByUserId(Long userId);
}
