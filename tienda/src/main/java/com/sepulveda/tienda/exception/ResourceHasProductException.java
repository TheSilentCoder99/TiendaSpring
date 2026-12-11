package com.sepulveda.tienda.exception;

public class ResourceHasProductException extends RuntimeException {

    public ResourceHasProductException(String resource) {
        super("No se puede borrar esta '" + resource + "' porque tiene productos asociados.");
    }
}


