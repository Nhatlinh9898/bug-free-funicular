package com.ecommerce.exceptions;

public class ResourceNotFoundException extends BaseException {
    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", message);
    }
    
    public ResourceNotFoundException(String resourceName, String id) {
        super(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", 
            String.format("%s with id '%s' not found", resourceName, id));
    }
}
