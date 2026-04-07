package com.sccon.geospatialtest.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void shouldHandleGenericException() {
        final Exception ex = new Exception("Something failed");

        final ResponseEntity<ErrorResponse> response = handler.handleGenericException(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An unexpected error occurred", response.getBody().getMessage());
    }

    @Test
    void shouldHandleIllegalArgumentException() {
        final IllegalArgumentException ex = new IllegalArgumentException("Invalid param");

        final ResponseEntity<ErrorResponse> response = handler.handleIllegalArgumentException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid param", response.getBody().getMessage());
    }

    @Test
    void shouldHandleResponseStatusException() {
        final ResponseStatusException ex =
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Person not found");

        final ResponseEntity<ErrorResponse> response = handler.handleResponseStatusException(ex);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Person not found", response.getBody().getMessage());
    }

    @Test
    void shouldHandleValidationErrors() {
        final BindingResult binding = mock(BindingResult.class);
        final FieldError fieldError = new FieldError("object", "name", "must not be null");

        when(binding.getFieldErrors()).thenReturn(List.of(fieldError));

        final MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, binding);

        final ResponseEntity<ErrorResponse> response = handler.handleValidationErrors(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("name: must not be null", response.getBody().getMessage());
    }

    @Test
    void shouldHandleValidationErrorsWhenNoFieldErrors() {
        final BindingResult binding = mock(BindingResult.class);
        when(binding.getFieldErrors()).thenReturn(List.of());

        final MethodArgumentNotValidException ex =
                new MethodArgumentNotValidException(null, binding);

        final ResponseEntity<ErrorResponse> response = handler.handleValidationErrors(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Validation error", response.getBody().getMessage());
    }
}
