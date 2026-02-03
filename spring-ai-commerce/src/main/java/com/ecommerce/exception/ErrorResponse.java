package com.ecommerce.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Standardized error response for API exceptions.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    /**
     * HTTP status code
     */
    private int status;

    /**
     * Application-specific error code
     */
    private String code;

    /**
     * Human-readable error message
     */
    private String message;

    /**
     * Timestamp when the error occurred
     */
    private long timestamp;

    /**
     * Detailed error messages for validation errors
     */
    private List<String> errors;

    /**
     * Additional error details
     */
    private Map<String, Object> details;

    /**
     * Path where the error occurred
     */
    private String path;

    public ErrorResponse(int status, String code, String message) {
        this(status, code, message, null, null);
    }

    public ErrorResponse(int status, String code, String message, List<String> errors) {
        this(status, code, message, errors, null);
    }

    public ErrorResponse(int status, String code, String message, List<String> errors, Map<String, Object> details) {
        this.status = status;
        this.code = code;
        this.message = message;
        this.errors = errors;
        this.details = details;
        this.timestamp = Instant.now().toEpochMilli();
    }

    /**
     * Creates a builder for ErrorResponse with status and code pre-set
     */
    public static ErrorResponseBuilder status(int status, String code) {
        return builder().status(status).code(code).timestamp(Instant.now().toEpochMilli());
    }

    /**
     * Creates a builder for a bad request error
     */
    public static ErrorResponseBuilder badRequest() {
        return status(400, "BAD_REQUEST");
    }

    /**
     * Creates a builder for an unauthorized error
     */
    public static ErrorResponseBuilder unauthorized() {
        return status(401, "UNAUTHORIZED");
    }

    /**
     * Creates a builder for a forbidden error
     */
    public static ErrorResponseBuilder forbidden() {
        return status(403, "FORBIDDEN");
    }

    /**
     * Creates a builder for a not found error
     */
    public static ErrorResponseBuilder notFound() {
        return status(404, "NOT_FOUND");
    }

    /**
     * Creates a builder for a conflict error
     */
    public static ErrorResponseBuilder conflict() {
        return status(409, "CONFLICT");
    }

    /**
     * Creates a builder for an internal server error
     */
    public static ErrorResponseBuilder internalError() {
        return status(500, "INTERNAL_SERVER_ERROR");
    }
}
