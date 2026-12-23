package com.sepulveda.tienda.service;

import com.sepulveda.tienda.dto.ItemPedidoRequest;
import com.sepulveda.tienda.model.AppUser;
import com.sepulveda.tienda.model.Order;
import com.sepulveda.tienda.model.OrderItem;
import com.sepulveda.tienda.model.Product;
import com.sepulveda.tienda.repository.AppUserRepository;
import com.sepulveda.tienda.repository.OrderRepository;
import com.sepulveda.tienda.repository.ProductRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OrderServiceTest {

    private final OrderRepository orderRepository = mock(OrderRepository.class);
    private final ProductRepository productRepository = mock(ProductRepository.class);
    private final AppUserRepository appUserRepository = mock(AppUserRepository.class);
    private final OrderService orderService = new OrderService(orderRepository, productRepository, appUserRepository);

    @Test
    void createDeductsTheOrderedQuantityFromStock() {
        AppUser user = new AppUser();
        user.setId(7L);
        Product product = new Product();
        product.setId(3L);
        product.setStock(5);
        product.setPrice(new BigDecimal("12.50"));

        when(appUserRepository.findById(7L)).thenReturn(Optional.of(user));
        when(productRepository.findById(3L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        orderService.create(7L, Set.of(new ItemPedidoRequest(3L, 2)));

        assertEquals(3, product.getStock());
    }

    @Test
    void cancellingOwnedPendingOrderReturnsItsStock() {
        AppUser user = new AppUser();
        user.setId(7L);
        Product product = new Product();
        product.setStock(3);
        Order order = new Order();
        order.setId(10L);
        order.setUser(user);
        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(2);
        order.addItem(item);

        when(appUserRepository.findById(7L)).thenReturn(Optional.of(user));
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        orderService.cancelarPedidoPropio(10L, 7L);

        assertEquals(Order.Status.CANCELLED, order.getStatus());
        assertEquals(5, product.getStock());
    }

    @Test
    void changingStatusToCancelledReturnsStockOnce() {
        Product product = new Product();
        product.setStock(3);
        Order order = new Order();
        order.setId(11L);
        order.setStatus(Order.Status.CONFIRMED);
        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(2);
        order.addItem(item);

        when(orderRepository.findById(11L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        orderService.cambiarEstado(11L, Order.Status.CANCELLED);
        orderService.cambiarEstado(11L, Order.Status.CANCELLED);

        assertEquals(Order.Status.CANCELLED, order.getStatus());
        assertEquals(5, product.getStock());
    }
}