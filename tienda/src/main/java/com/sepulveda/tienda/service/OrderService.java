package com.sepulveda.tienda.service;
/*El servicio OrderService contiene la lógica de negocio de los pedidos. Debe ser @Transactional para evitar que los datos se corrompan si algo falla durante una transacción. Tiene que cumplir estas reglas de negocio:

    Al crear un pedido, comprobar que hay stock suficiente de cada producto; si no, lanzar una excepción propia.
    Descontar el stock y guardar en cada línea el unitPrice actual del producto.
    Calcular el total del pedido (no se guarda: se calcula).
    Al cancelar un pedido en estado PENDING, devolver el stock.
*/
public class OrderService {
}
