package com.sepulveda.tienda.exception;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.nio.channels.AcceptPendingException;
import java.nio.file.AccessDeniedException;
import java.util.NoSuchElementException;

@ControllerAdvice(basePackages = "com.sepulveda.tienda.controller.web")
public class WebExceptionHandler {

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(NoSuchElementException ex, Model model) {
        return poblarError(model, HttpStatus.NOT_FOUND, "No encontrado", ex.getMessage());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleResourceNotFound(ResourceNotFoundException ex, Model model) {
        return poblarError(model, HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage());
    }

    @ExceptionHandler(UserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleUserNotFound(UserNotFoundException ex, Model model) {
        return poblarError(model, HttpStatus.NOT_FOUND, "Usuario no encontrado", ex.getMessage());
    }

    @ExceptionHandler(ResourceHasProductException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleResourceHasProduct(ResourceHasProductException ex, Model model) {
        return poblarError(model, HttpStatus.CONFLICT, "No se puede eliminar", ex.getMessage());
    }

    @ExceptionHandler(InsufficientStockException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleInsufficientStock(InsufficientStockException ex, Model model) {
        return poblarError(model, HttpStatus.CONFLICT, "Stock insuficiente", ex.getMessage());
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleUserExists(UserAlreadyExistsException ex, Model model) {
        return poblarError(model, HttpStatus.CONFLICT, "Usuario duplicado", ex.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleConflict(IllegalStateException ex, Model model) {
        return poblarError(model, HttpStatus.CONFLICT, "Operación no permitida", ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleDenied(AccessDeniedException ex, Model model) {
        return poblarError(model, HttpStatus.FORBIDDEN, "Acceso denegado", ex.getMessage());
    }

    @ExceptionHandler(InsufficientAuthenticationException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleUnauthorized(AccessDeniedException ex, Model model) {
        return poblarError(model, HttpStatus.FORBIDDEN,"Acceso denegado", ex.getMessage());
    }

//    Se asegura de que todos los métodos de control devuelvan los atributos necesarios para generar la vista
    private String poblarError(Model model, HttpStatus httpStatus, String titulo, String mensajeError) {
        model.addAttribute("status", httpStatus.value());
        model.addAttribute("titulo", titulo);
        model.addAttribute("mensajeError", mensajeError);
        return "error/custom-error";
    }
}