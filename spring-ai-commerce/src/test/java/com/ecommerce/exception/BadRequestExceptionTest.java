package com.ecommerce.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BadRequestExceptionTest {
    
    private static final String TEST_MESSAGE = "Test bad request";
    
    @Test
    public void testConstructor() {
        BadRequestException exception = new BadRequestException(TEST_MESSAGE);
        assertEquals(TEST_MESSAGE, exception.getMessage());
    }
    
    @Test
    public void testConstructorWithCause() {
        Throwable cause = new Throwable("Cause");
        BadRequestException exception = new BadRequestException(TEST_MESSAGE, cause);
        assertEquals(TEST_MESSAGE, exception.getMessage());
        assertEquals(cause, exception.getCause());
    }
    
    @Test
    public void testConstructorWithCode() {
        BadRequestException exception = new BadRequestException(TEST_MESSAGE, "BAD_REQUEST");
        assertEquals(TEST_MESSAGE, exception.getMessage());
        assertEquals("BAD_REQUEST", exception.getCode());
    }
    
    @Test
    public void testConstructorWithAll() {
        Throwable cause = new Throwable("Cause");
        BadRequestException exception = new BadRequestException(
            TEST_MESSAGE,
            cause,
            "BAD_REQUEST"
        );
        assertEquals(TEST_MESSAGE, exception.getMessage());
        assertEquals(cause, exception.getCause());
        assertEquals("BAD_REQUEST", exception.getCode());
    }
    
    @Test
    public void testEqualsAndHashCode() {
        BadRequestException exception1 = new BadRequestException(TEST_MESSAGE, "BAD_REQUEST");
        BadRequestException exception2 = new BadRequestException(TEST_MESSAGE, "BAD_REQUEST");
        BadRequestException exception3 = new BadRequestException("Different message", "BAD_REQUEST");
        
        assertEquals(exception1, exception2);
        assertNotEquals(exception1, exception3);
        assertEquals(exception1.hashCode(), exception2.hashCode());
    }
    
    @Test
    public void testToString() {
        BadRequestException exception = new BadRequestException(TEST_MESSAGE, "BAD_REQUEST");
        String toString = exception.toString();
        assertTrue(toString.contains("BadRequestException"));
        assertTrue(toString.contains(TEST_MESSAGE));
        assertTrue(toString.contains("BAD_REQUEST"));
    }
}
