package com.ecommerce.exception;

public class ConsumerBehaviorException extends AIException {
    public ConsumerBehaviorException(String errorCode, String errorMessage) {
        super(errorCode, errorMessage);
    }

    public ConsumerBehaviorException(String errorCode, String errorMessage, String errorDetails) {
        super(errorCode, errorMessage, errorDetails);
    }
}
