package com.innowise.payment.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void shouldHandleRandomNumberException() {

        RandomNumberException ex = new RandomNumberException("Random error");

        ResponseEntity<Map<String, Object>> response =
                handler.handleRandomNumberException(ex);

        assertEquals(500, response.getStatusCode().value());
        assertEquals("Random error", response.getBody().get("message"));
        assertEquals("Internal Server Error", response.getBody().get("error"));
    }

    @Test
    void shouldHandleAccessDeniedException() {

        org.springframework.security.access.AccessDeniedException ex =
                new org.springframework.security.access.AccessDeniedException("Denied");

        ResponseEntity<Map<String, Object>> response =
                handler.handleAccessDenied(ex);

        assertEquals(403, response.getStatusCode().value());
        assertEquals("Access Denied", response.getBody().get("message"));
        assertEquals("Forbidden", response.getBody().get("error"));
    }

    @Test
    void shouldHandleGenericException() {

        Exception ex = new Exception("Something went wrong");

        ResponseEntity<Map<String, Object>> response =
                handler.handleGenericException(ex);

        assertEquals(500, response.getStatusCode().value());
        assertEquals("Something went wrong", response.getBody().get("message"));
        assertEquals("Internal Server Error", response.getBody().get("error"));
    }

    @Test
    void shouldHandleValidationException() {

        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);

        FieldError fieldError = new FieldError("object", "field", "must not be null");

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(java.util.List.of(fieldError));

        ResponseEntity<Map<String, Object>> response =
                handler.handleValidation(ex);

        assertEquals(400, response.getStatusCode().value());

        Map<String, Object> body = response.getBody();

        assertEquals("Validation error", body.get("error"));

        @SuppressWarnings("unchecked")
        Map<String, String> messages =
                (Map<String, String>) body.get("messages");

        assertEquals("must not be null", messages.get("field"));
    }

}
