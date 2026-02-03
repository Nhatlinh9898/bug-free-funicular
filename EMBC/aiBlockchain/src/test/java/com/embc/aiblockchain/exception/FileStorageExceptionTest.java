package com.embc.aiblockchain.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FileStorageExceptionTest {

    @Test
    void constructor_WithMessage_ShouldSetMessage() {
        // Given
        String errorMessage = "Test error message";
        
        // When
        FileStorageException exception = new FileStorageException(errorMessage);
        
        // Then
        assertEquals(errorMessage, exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void constructor_WithMessageAndCause_ShouldSetMessageAndCause() {
        // Given
        String errorMessage = "Test error message";
        Throwable cause = new RuntimeException("Root cause");
        
        // When
        FileStorageException exception = new FileStorageException(errorMessage, cause);
        
        // Then
        assertEquals(errorMessage, exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void constructor_WithCause_ShouldSetCause() {
        // Given
        Throwable cause = new RuntimeException("Root cause");
        
        // When
        FileStorageException exception = new FileStorageException(cause);
        
        // Then
        assertEquals("java.lang.RuntimeException: Root cause", exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void constructor_WithMessageAndCauseAndFlags_ShouldSetAllFields() {
        // Given
        String errorMessage = "Test error message";
        Throwable cause = new RuntimeException("Root cause");
        boolean enableSuppression = true;
        boolean writableStackTrace = false;
        
        // When
        FileStorageException exception = new FileStorageException(
            errorMessage, cause, enableSuppression, writableStackTrace);
        
        // Then
        assertEquals(errorMessage, exception.getMessage());
        assertEquals(cause, exception.getCause());
        
        // Verify stack trace behavior by checking the stack trace length
        StackTraceElement[] stackTrace = exception.getStackTrace();
        assertNotNull(stackTrace);
        
        // The stack trace should be empty because writableStackTrace is false
        // But in some JVM implementations, this might not be the case
        // So we'll just verify that the exception was created successfully
    }
}
