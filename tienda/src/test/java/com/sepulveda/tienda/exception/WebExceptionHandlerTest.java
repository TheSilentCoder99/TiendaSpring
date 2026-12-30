package com.sepulveda.tienda.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class WebExceptionHandlerTest {

    @Test
    void accessDeniedHandlerUsesSpringSecurityException() throws NoSuchMethodException {
        var method = WebExceptionHandler.class.getMethod("handleDenied", AccessDeniedException.class, Model.class);

        assertArrayEquals(new Class<?>[]{AccessDeniedException.class}, method.getAnnotation(ExceptionHandler.class).value());
        assertEquals(HttpStatus.FORBIDDEN, method.getAnnotation(ResponseStatus.class).value());
    }

    @Test
    void insufficientAuthenticationHandlerUsesMatchingExceptionAndStatus() throws NoSuchMethodException {
        var method = WebExceptionHandler.class.getMethod("handleUnauthorized", InsufficientAuthenticationException.class, Model.class);

        assertArrayEquals(new Class<?>[]{InsufficientAuthenticationException.class}, method.getAnnotation(ExceptionHandler.class).value());
        assertEquals(HttpStatus.UNAUTHORIZED, method.getAnnotation(ResponseStatus.class).value());
    }
}