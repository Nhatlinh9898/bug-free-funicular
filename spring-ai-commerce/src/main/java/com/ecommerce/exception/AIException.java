package com.ecommerce.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class AIException extends RuntimeException {
    private final String errorCode;
    private final String errorMessage;
    private final String errorDetails;

    public AIException(String errorCode, String errorMessage) {
        this(errorCode, errorMessage, null);
    }

    public AIException(String errorCode, String errorMessage, String errorDetails) {
        super(errorMessage);
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.errorDetails = errorDetails;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public String getErrorDetails() {
        return errorDetails;
    }
}
