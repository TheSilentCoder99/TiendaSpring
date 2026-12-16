package com.sepulveda.tienda.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String producto) {
        super("No hay stock suficiente de "+ producto +" para realizar este pedido. ");
    }
}
