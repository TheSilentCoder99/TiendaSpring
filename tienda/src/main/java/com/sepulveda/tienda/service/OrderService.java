package com.sepulveda.tienda.service;

import com.sepulveda.tienda.dto.ItemPedidoRequest;
import com.sepulveda.tienda.exception.InsufficientStockException;
import com.sepulveda.tienda.exception.ResourceNotFoundException;
import com.sepulveda.tienda.exception.UserAlreadyExistsException;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;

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

    public List<Order> findAllByUserId(Long UserId){
        return orderRepository.findByUserIdOrderByCreatedAtDesc(UserId);
    }

    @Transactional
    public Order create(Long UserId, Set<ItemPedidoRequest> itemsSolicitados) {

//        Busco al usuario que está realizando el pedido
        AppUser usuario = appUserRepository.findById(UserId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", UserId));

//        Si no hay items seleccionados, se rechaza el proceso
        if (itemsSolicitados == null || itemsSolicitados.isEmpty()) {
            throw new IllegalArgumentException("El pedido debe contener al menos un producto.");
        }

//        Creo la orden y le asigno el usuario encontrado
        Order order = new Order();
        order.setUser(usuario);

//        Recorro cada DTO del Set y voy buscando su producto en la BD
        for (ItemPedidoRequest pedidoItem : itemsSolicitados) {

            if (pedidoItem.quantity() <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
            }

            Product producto = productRepository.findById(pedidoItem.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto", pedidoItem.productId()));

            if (producto.getStock() < pedidoItem.quantity()) {
                throw new InsufficientStockException(
                        "Stock insuficiente para el producto '" + producto.getName()
                                + "' (disponible: " + producto.getStock()
                                + ", solicitado: " + pedidoItem.quantity() + ")"
                );
            }

//           Por cada producto encontrado, creo una línea de pedido
            OrderItem item = new OrderItem();

//            A cada línea de pedido le agrego su información correspondiente
            item.setProduct(producto);
            item.setQuantity(pedidoItem.quantity());
            item.setUnitPrice(producto.getPrice());

//            Añado la línea de pedido al pedido
            order.addItem(item);
        }
        return orderRepository.save(order);
    }

    public Order cancel(Long orderId) {

        Order order = this.findbyId(orderId)
                .orElseThrow(() -> new NoSuchElementException("Esta orden de pedido no existe"));

        // 2. Solo se puede cancelar un pedido en estado PENDING
        if (order.getStatus() != Order.Status.PENDING) {
            throw new IllegalStateException("Solo se pueden cancelar pedidos en estado PENDING.");
        }

        // 3. Devolvemos al stock de cada producto la cantidad que tenía su línea de pedido
        for (OrderItem item : order.getItems()) {
            Product producto = item.getProduct();
            producto.setStock(producto.getStock() + item.getQuantity());
        }

        // 4. Cambiamos el estado a CANCELLED y guardamos el pedido actualizado
        order.setStatus(Order.Status.CANCELLED);
        return orderRepository.save(order);
    }

    @Transactional
    public BigDecimal calcularTotal(Order order) {
        // Acumulador inicializado en BigDecimal.ZERO (evita problemas de precisión con decimales)
        BigDecimal total = BigDecimal.ZERO;

        // Sumamos el importe de cada línea: unitPrice * quantity
        for (OrderItem item : order.getItems()) {
            BigDecimal subtotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            total = total.add(subtotal);
        }
        return total;
    }

    public void delete(Long orderId) {

        Order order = this.findbyId(orderId)
                .orElseThrow(() -> new NoSuchElementException("Esta orden de pedido no existe"));

        orderRepository.delete(order);
    }


    public void cambiarEstado(Long pedidoId, Order.Status status) {

        Order PedidoActual = orderRepository.findById(pedidoId)
                .orElseThrow(()->new NoSuchElementException("El pedido buscado no existe"));

        PedidoActual.setStatus(status);
    }

    public void cancelarPedidoPropio(Long UserId, Long pedidoId) {
        AppUser UserActual = appUserRepository.findById(UserId)
                .orElseThrow(()->new UserNotFoundException("El usuario buscado no existe"));

        Order PedidoActual = orderRepository.findById(pedidoId)
                .orElseThrow(()->new NoSuchElementException("El pedido buscado no existe"));

        if(PedidoActual.getStatus().equals(Order.Status.PENDING)){
            throw new IllegalStateException("Este pedido no se puede borrar. NO está PENDIENTE de procesar.");
        }

//        Solo se puede borrar un pedido propio y cuyo estado esté en pendiente
        if(UserActual.getId().equals(PedidoActual.getUser().getId())){
            orderRepository.delete(PedidoActual);
        }else{
            throw new IllegalStateException("Este pedido no te pertenece. No lo puedes borrar");
        }
    }

}
