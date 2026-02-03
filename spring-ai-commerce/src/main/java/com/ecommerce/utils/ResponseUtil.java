package com.ecommerce.utils;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.HashMap;
import java.util.Map;

public class ResponseUtil {
    
    public static ResponseEntity<?> success(Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", data);
        return ResponseEntity.ok(response);
    }
    
    public static ResponseEntity<?> error(String message, HttpStatus status) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return new ResponseEntity<>(response, status);
    }
    
    public static ResponseEntity<?> error(String message, Throwable exception, HttpStatus status) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        response.put("error", exception.getMessage());
        return new ResponseEntity<>(response, status);
    }
    
    public static ResponseEntity<?> notFound(String message) {
        return error(message, HttpStatus.NOT_FOUND);
    }
    
    public static ResponseEntity<?> badRequest(String message) {
        return error(message, HttpStatus.BAD_REQUEST);
    }
    
    public static ResponseEntity<?> unauthorized(String message) {
        return error(message, HttpStatus.UNAUTHORIZED);
    }
    
    public static ResponseEntity<?> forbidden(String message) {
        return error(message, HttpStatus.FORBIDDEN);
    }
    
    public static ResponseEntity<?> internalError(String message) {
        return error(message, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
