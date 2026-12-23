package com.sepulveda.tienda.repository;

import com.sepulveda.tienda.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
public interface OrderRepository extends JpaRepository<Order,Long> {

    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

}
