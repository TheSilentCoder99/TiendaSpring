package com.sepulveda.tienda.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.NoSuchElementException;

@RestControllerAdvice(basePackages = "com.sepulveda.tienda.controller.api")
public class ApiExceptionHandler {

//    DTO de respuesta
    public record ErrorJson(int estado, String titulo, String mensaje) {}

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ErrorJson> handleNotFound(NoSuchElementException ex) {
        return devolverError(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorJson> handleResourceNotFound(ResourceNotFoundException ex) {
        return devolverError(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage());
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorJson> handleUserNotFound(UserNotFoundException ex) {
        return devolverError(HttpStatus.NOT_FOUND, "Usuario no encontrado", ex.getMessage());
    }

    @ExceptionHandler(ResourceHasProductException.class)
    public ResponseEntity<ErrorJson> handleResourceHasProduct(ResourceHasProductException ex) {
        return devolverError(HttpStatus.CONFLICT,"No se puede eliminar",ex.getMessage());
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ErrorJson> handleInsufficientStock(InsufficientStockException ex) {
        return devolverError(HttpStatus.CONFLICT,"Stock insuficiente",ex.getMessage());
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ErrorJson> handleUserExists(UserAlreadyExistsException ex) {
        return devolverError(HttpStatus.CONFLICT,"Usuario duplicado",ex.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorJson> handleConflict(IllegalStateException ex) {
        return devolverError(HttpStatus.CONFLICT,"Operación no permitida",ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorJson> handleDenied(AccessDeniedException ex) {
        return devolverError(HttpStatus.FORBIDDEN,"Acceso denegado",ex.getMessage());
    }

    @ExceptionHandler(InsufficientAuthenticationException.class)
    public ResponseEntity<ErrorJson> handleUnauthorized(InsufficientAuthenticationException ex) {
        return devolverError(HttpStatus.FORBIDDEN,"Acceso denegado",ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorJson> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex) {

        return devolverError(
                HttpStatus.BAD_REQUEST,
                "Parámetro inválido",
                "El parámetro '" + ex.getName() + "' tiene un formato incorrecto."
        );
    }

    // Usa el DTO para asegurarse de que todos los métodos de control devuelvan los atributos necesarios para generar el JSON
    private ResponseEntity<ErrorJson>devolverError(HttpStatus httpStatus, String titulo, String mensajeError) {
        return ResponseEntity
                .status(httpStatus)
                .body(new ErrorJson(httpStatus.value(), titulo, mensajeError));
    }
}