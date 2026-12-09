package com.sepulveda.tienda.repository;

import com.sepulveda.tienda.model.Order;
import com.sepulveda.tienda.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem,Long> {
}
