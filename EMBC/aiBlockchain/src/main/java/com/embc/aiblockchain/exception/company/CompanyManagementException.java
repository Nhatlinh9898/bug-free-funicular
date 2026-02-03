package com.embc.aiblockchain.exception.company;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class CompanyManagementException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public CompanyManagementException(String message) {
        super(message);
    }

    public CompanyManagementException(String message, Throwable cause) {
        super(message, cause);
    }
}
