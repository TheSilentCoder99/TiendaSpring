package com.sepulveda.tienda.service;

import com.sepulveda.tienda.dto.ItemPedidoRequest;
import com.sepulveda.tienda.exception.InsufficientStockException;
import com.sepulveda.tienda.exception.ResourceNotFoundException;
import com.sepulveda.tienda.exception.UserNotFoundException;
import com.sepulveda.tienda.model.AppUser;
import com.sepulveda.tienda.model.Order;
import com.sepulveda.tienda.model.OrderItem;
import com.sepulveda.tienda.model.Product;
import com.sepulveda.tienda.repository.AppUserRepository;
import com.sepulveda.tienda.repository.OrderRepository;
import com.sepulveda.tienda.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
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

    public Order findById(Long orderId){

        return orderRepository.findById(orderId).orElseThrow(() -> new ResourceNotFoundException("El pedido que buscas no existe", orderId));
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

        Map<Long, Integer> cantidadesPorProducto = new LinkedHashMap<>();
        for (ItemPedidoRequest pedidoItem : itemsSolicitados) {
            if (pedidoItem == null || pedidoItem.productId() == null || pedidoItem.quantity() <= 0) {
                throw new IllegalArgumentException("El producto y una cantidad mayor que cero son obligatorios.");
            }
            cantidadesPorProducto.merge(pedidoItem.productId(), pedidoItem.quantity(), Math::addExact);
        }

//        Creo la orden y le asigno el usuario encontrado
        Order order = new Order();
        order.setUser(usuario);

        Map<Product, Integer> productosSolicitados = new LinkedHashMap<>();
        for (Map.Entry<Long, Integer> entrada : cantidadesPorProducto.entrySet()) {
            Product producto = productRepository.findByIdForUpdate(entrada.getKey())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto", entrada.getKey()));

            if (producto.getStock() < entrada.getValue()) {
                throw new InsufficientStockException(
                        "Stock insuficiente para el producto '" + producto.getName()
                                + "' (disponible: " + producto.getStock()
                                + ", solicitado: " + entrada.getValue() + ")"
                );
            }
            productosSolicitados.put(producto, entrada.getValue());
        }

        for (Map.Entry<Product, Integer> entrada : productosSolicitados.entrySet()) {
            Product producto = entrada.getKey();
            int cantidad = entrada.getValue();
            producto.setStock(producto.getStock() - cantidad);
            productRepository.save(producto);
//           Por cada producto encontrado, creo una línea de pedido
            OrderItem item = new OrderItem();

//            A cada línea de pedido le agrego su información correspondiente
            item.setProduct(producto);
            item.setQuantity(cantidad);
            item.setUnitPrice(producto.getPrice());

//            Añado la línea de pedido al pedido
            order.addItem(item);
        }
        return orderRepository.save(order);
    }

    @Transactional
    public Order cancel(Long orderId) {

        Order order = orderRepository.findByIdForUpdate(orderId).orElseThrow(() -> new NoSuchElementException("Esta orden de pedido no existe"));

        // 2. Solo se puede cancelar un pedido en estado PENDING
        if (order.getStatus() != Order.Status.PENDING) {
            throw new IllegalStateException("Solo se pueden cancelar pedidos en estado PENDING.");
        }

        // 3. Devolvemos al stock de cada producto la cantidad que tenía su línea de pedido
        devolverStock(order);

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

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Esta orden de pedido no existe"));

        orderRepository.delete(order);
    }

    @Transactional
    public void cambiarEstado(Long pedidoId, Order.Status status) {

        Order pedidoActual = orderRepository.findByIdForUpdate(pedidoId)
                .orElseThrow(() -> new NoSuchElementException("El pedido buscado no existe"));

        if (pedidoActual.getStatus() == Order.Status.CANCELLED && status != Order.Status.CANCELLED) {
            throw new IllegalStateException("No se puede reabrir un pedido cancelado.");
        }

        if (pedidoActual.getStatus() == Order.Status.SHIPPED && status != Order.Status.SHIPPED) {
            throw new IllegalStateException("El pedido ya ha sido enviado. No se puede modificar.");
        }

        if (status == Order.Status.CANCELLED && pedidoActual.getStatus() != Order.Status.CANCELLED) {
            devolverStock(pedidoActual);
        }

        pedidoActual.setStatus(status);
        orderRepository.save(pedidoActual);
    }

    @Transactional
    public void cancelarPedidoPropio(Long orderId, Long userId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("El usuario buscado no existe"));

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new NoSuchElementException("El pedido buscado no existe"));

        if (order.getUser() == null || !user.getId().equals(order.getUser().getId())) {
            throw new AccessDeniedException("Este pedido no te pertenece.");
        }
        if (order.getStatus() != Order.Status.PENDING) {
            throw new IllegalStateException("Solo se pueden cancelar pedidos pendientes.");
        }

        devolverStock(order);

        order.setStatus(Order.Status.CANCELLED);
        orderRepository.save(order);
    }

    @Transactional
    public void cancelarPedidoComoAdmin(Long orderId){
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new NoSuchElementException("El pedido buscado no existe"));

        if (order.getStatus() != Order.Status.PENDING) {
            throw new IllegalStateException("Solo se pueden cancelar pedidos pendientes.");
        }

        devolverStock(order);
        order.setStatus(Order.Status.CANCELLED);
        orderRepository.save(order);
    }

    private void devolverStock(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
            productRepository.save(product);
        }
    }

}
