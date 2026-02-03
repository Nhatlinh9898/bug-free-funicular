package com.ecommerce.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ResourceNotFoundExceptionTest {
    
    private static final String TEST_MESSAGE = "Test resource not found";
    
    @Test
    public void testConstructor() {
        ResourceNotFoundException exception = new ResourceNotFoundException(TEST_MESSAGE);
        assertEquals(TEST_MESSAGE, exception.getMessage());
    }
    
    @Test
    public void testConstructorWithCause() {
        Throwable cause = new Throwable("Cause");
        ResourceNotFoundException exception = new ResourceNotFoundException(TEST_MESSAGE, cause);
        assertEquals(TEST_MESSAGE, exception.getMessage());
        assertEquals(cause, exception.getCause());
    }
    
    @Test
    public void testConstructorWithCode() {
        ResourceNotFoundException exception = new ResourceNotFoundException(TEST_MESSAGE, "NOT_FOUND");
        assertEquals(TEST_MESSAGE, exception.getMessage());
        assertEquals("NOT_FOUND", exception.getCode());
    }
    
    @Test
    public void testConstructorWithAll() {
        Throwable cause = new Throwable("Cause");
        ResourceNotFoundException exception = new ResourceNotFoundException(
            TEST_MESSAGE,
            cause,
            "NOT_FOUND"
        );
        assertEquals(TEST_MESSAGE, exception.getMessage());
        assertEquals(cause, exception.getCause());
        assertEquals("NOT_FOUND", exception.getCode());
    }
    
    @Test
    public void testEqualsAndHashCode() {
        ResourceNotFoundException exception1 = new ResourceNotFoundException(TEST_MESSAGE, "NOT_FOUND");
        ResourceNotFoundException exception2 = new ResourceNotFoundException(TEST_MESSAGE, "NOT_FOUND");
        ResourceNotFoundException exception3 = new ResourceNotFoundException("Different message", "NOT_FOUND");
        
        assertEquals(exception1, exception2);
        assertNotEquals(exception1, exception3);
        assertEquals(exception1.hashCode(), exception2.hashCode());
    }
    
    @Test
    public void testToString() {
        ResourceNotFoundException exception = new ResourceNotFoundException(TEST_MESSAGE, "NOT_FOUND");
        String toString = exception.toString();
        assertTrue(toString.contains("ResourceNotFoundException"));
        assertTrue(toString.contains(TEST_MESSAGE));
        assertTrue(toString.contains("NOT_FOUND"));
    }
}
