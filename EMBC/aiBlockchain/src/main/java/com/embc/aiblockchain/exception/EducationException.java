package com.embc.aiblockchain.exception;

import org.springframework.http.HttpStatus;

public class EducationException extends RuntimeException {
    private final HttpStatus status;

    public EducationException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public EducationException(String message, Throwable cause, HttpStatus status) {
        super(message, cause);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
