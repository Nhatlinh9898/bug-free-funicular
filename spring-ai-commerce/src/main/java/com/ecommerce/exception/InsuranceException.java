package com.ecommerce.exception;

public class InsuranceException extends AIException {
    public InsuranceException(String errorCode, String errorMessage) {
        super(errorCode, errorMessage);
    }

    public InsuranceException(String errorCode, String errorMessage, String errorDetails) {
        super(errorCode, errorMessage, errorDetails);
    }
}
