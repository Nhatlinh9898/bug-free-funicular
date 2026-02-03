package com.embc.aiblockchain.exception;

import com.embc.aiblockchain.dto.company.AffiliatedCompanyRequest;
import com.embc.aiblockchain.exception.handler.GlobalExceptionHandler;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Collections;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    @InjectMocks
    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void handleMethodArgumentNotValid_ShouldReturnBadRequest() {
        // Arrange
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("objectName", "fieldName", "defaultMessage");
        when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(fieldError));
        
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);
        WebRequest request = mock(WebRequest.class);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleMethodArgumentNotValid(
            ex, null, null, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(Objects.requireNonNull(response.getBody()).toString().contains("defaultMessage"));
    }

    @Test
    void handleConstraintViolation_ShouldReturnBadRequest() {
        // Arrange
        ConstraintViolationException ex = new ConstraintViolationException("Validation failed", null);
        WebRequest request = mock(WebRequest.class);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleConstraintViolation(ex, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void handleDataIntegrityViolation_ShouldReturnConflict() {
        // Arrange
        DataIntegrityViolationException ex = new DataIntegrityViolationException("Constraint violation");
        WebRequest request = mock(WebRequest.class);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleDataIntegrityViolation(ex, request);

        // Assert
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void handleMethodArgumentTypeMismatch_ShouldReturnBadRequest() {
        // Arrange
        MethodArgumentTypeMismatchException ex = new MethodArgumentTypeMismatchException("value", Integer.class, "fieldName", null, null);
        WebRequest request = mock(WebRequest.class);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleMethodArgumentTypeMismatch(ex, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void handleHttpMessageNotReadable_ShouldReturnBadRequest() {
        // Arrange
        HttpMessageNotReadableException ex = new HttpMessageNotReadableException("Malformed JSON");
        WebRequest request = mock(WebRequest.class);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleHttpMessageNotReadable(ex, null, null, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void handleAll_ShouldReturnInternalServerError() {
        // Arrange
        Exception ex = new Exception("Unexpected error");
        WebRequest request = mock(WebRequest.class);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleAll(ex, request);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
    }
}
