package com.sepulveda.tienda.repository;

import com.sepulveda.tienda.model.Order;

import java.util.List;

public interface OrderRepository {

    List<Order>FindAllOrderByCreateAt();
}
