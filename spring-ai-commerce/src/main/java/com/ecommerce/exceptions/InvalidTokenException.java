package com.ecommerce.exceptions;

public class InvalidTokenException extends BaseException {
    public InvalidTokenException(String message) {
        super(HttpStatus.UNAUTHORIZED, "INVALID_TOKEN", message);
    }
    
    public InvalidTokenException() {
        super(HttpStatus.UNAUTHORIZED, "INVALID_TOKEN", "Invalid or expired token");
    }
}
