package com.ecommerce.exception;

public class MarketAnalysisException extends AIException {
    public MarketAnalysisException(String errorCode, String errorMessage) {
        super(errorCode, errorMessage);
    }

    public MarketAnalysisException(String errorCode, String errorMessage, String errorDetails) {
        super(errorCode, errorMessage, errorDetails);
    }
}
