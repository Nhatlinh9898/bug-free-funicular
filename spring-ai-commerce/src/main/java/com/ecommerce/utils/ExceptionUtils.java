package com.ecommerce.utils;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class ExceptionUtils {
    
    public static void throwBadRequest(String message) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
    
    public static void throwUnauthorized(String message) {
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, message);
    }
    
    public static void throwForbidden(String message) {
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, message);
    }
    
    public static void throwNotFound(String message) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
    
    public static void throwConflict(String message) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
    
    public static void throwInternalServerError(String message) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, message);
    }
    
    public static void throwResourceNotFound(String resource, String id) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, resource + " with ID " + id + " not found");
    }
    
    public static void throwResourceAlreadyExists(String resource, String id) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, resource + " with ID " + id + " already exists");
    }
    
    public static void throwMissingParameter(String parameter) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing required parameter: " + parameter);
    }
    
    public static void throwInvalidParameter(String parameter, String message) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid parameter " + parameter + ": " + message);
    }
    
    public static void throwInvalidState(String message) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Invalid state: " + message);
    }
    
    public static void throwInvalidOperation(String message) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid operation: " + message);
    }
    
    public static void throwInvalidInput(String message) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid input: " + message);
    }
    
    public static void throwInvalidCredentials(String message) {
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials: " + message);
    }
    
    public static void throwInvalidToken(String message) {
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token: " + message);
    }
    
    public static void throwRateLimitExceeded(String message) {
        throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Rate limit exceeded: " + message);
    }
    
    public static void throwInvalidData(String message) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid data: " + message);
    }
    
    public static void throwInvalidFormat(String message) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid format: " + message);
    }
    
    public static void throwInvalidVersion(String version) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid version: " + version);
    }
    
    public static void throwInvalidConfiguration(String message) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Invalid configuration: " + message);
    }
    
    public static void throwOperationNotAllowed(String message) {
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Operation not allowed: " + message);
    }
    
    public static void throwResourceLocked(String message) {
        throw new ResponseStatusException(HttpStatus.LOCKED, "Resource locked: " + message);
    }
    
    public static void throwInvalidStateTransition(String currentState, String targetState) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Invalid state transition from " + currentState + " to " + targetState);
    }
    
    public static void throwInvalidRelationship(String message) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid relationship: " + message);
    }
    
    public static void throwInvalidDependency(String message) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid dependency: " + message);
    }
    
    public static void throwInvalidOperationOrder(String message) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid operation order: " + message);
    }
    
    public static void throwServiceUnavailable(String message) {
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, message);
    }
    
    public static void throwGatewayTimeout(String message) {
        throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, message);
    }
    
    public static void throwVersionConflict(String message) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Version conflict: " + message);
    }
    
    public static void throwInvalidOperationOrder(String message) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid operation order: " + message);
    }
}
