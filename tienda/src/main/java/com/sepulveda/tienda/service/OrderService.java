package com.sepulveda.tienda.service;

import com.sepulveda.tienda.dto.ItemPedidoRequest;
import com.sepulveda.tienda.exception.ResourceNotFoundException;
import com.sepulveda.tienda.exception.UserNotFoundException;
import com.sepulveda.tienda.model.AppUser;
import com.sepulveda.tienda.model.Order;
import com.sepulveda.tienda.model.OrderItem;
import com.sepulveda.tienda.model.Product;
import com.sepulveda.tienda.repository.AppUserRepository;
import com.sepulveda.tienda.repository.OrderRepository;
import com.sepulveda.tienda.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final AppUserRepository appUserRepository;


    public List<Order> findAll(){
        return orderRepository.findAll();
    }

    public Optional<Order> findbyId(Long OrderId){
        return orderRepository.findById(OrderId);
    }

    public List<Order> findByUser(String userId){
        return orderRepository.findByUserOrderByCreatedAtDesc(userId);
    }


    @Transactional
    public Order create(Long UserId, List<ItemPedidoRequest> itemsSolicitados) {

        AppUser usuario = appUserRepository.findById(UserId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", UserId));

        if (itemsSolicitados == null || itemsSolicitados.isEmpty()) {
            throw new IllegalArgumentException("El pedido debe contener al menos un producto.");
        }

        Order order = new Order();
        order.setUser(usuario);

        for (ItemPedidoRequest pedidoItem : itemsSolicitados) {
            if (pedidoItem.quantity() <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
            }

            Product producto = productRepository.findById(pedidoItem.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto", pedidoItem.productId()));

            OrderItem item = new OrderItem();
            item.setProduct(producto);
            item.setQuantity(pedidoItem.quantity());
            item.setUnitPrice(producto.getPrice());

            order.addItem(item);
        }
        return orderRepository.save(order);
    }

    public void delete(Long OrderId){

        Order order = this.findbyId(OrderId).orElseThrow( ()-> new NoSuchElementException("Esta orden de pedido no existe"));

        orderRepository.delete(order);
    }


}
