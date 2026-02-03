package com.ecommerce.exception;

public class ContractException extends AIException {
    public ContractException(String errorCode, String errorMessage) {
        super(errorCode, errorMessage);
    }

    public ContractException(String errorCode, String errorMessage, String errorDetails) {
        super(errorCode, errorMessage, errorDetails);
    }
}
