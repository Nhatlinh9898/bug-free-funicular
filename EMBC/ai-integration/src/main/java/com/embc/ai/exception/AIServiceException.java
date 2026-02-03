package com.embc.ai.exception;

/**
 * Base exception class for all AI service related exceptions.
 */
public class AIServiceException extends RuntimeException {
    
    /**
     * Creates a new AIServiceException with the specified detail message.
     * 
     * @param message The detail message
     */
    public AIServiceException(String message) {
        super(message);
    }
    
    /**
     * Creates a new AIServiceException with the specified detail message and cause.
     * 
     * @param message The detail message
     * @param cause The cause
     */
    public AIServiceException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Creates a new AIServiceException with the specified cause.
     * 
     * @param cause The cause
     */
    public AIServiceException(Throwable cause) {
        super(cause);
    }
}
