package com.ecommerce.exceptions;

public class InvalidRequestException extends BaseException {
    public InvalidRequestException(String message) {
        super(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", message);
    }
    
    public InvalidRequestException(String field, String value) {
        super(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", 
            String.format("Invalid value '%s' for field '%s'", value, field));
    }
}
