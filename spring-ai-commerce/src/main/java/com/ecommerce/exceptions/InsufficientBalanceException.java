package com.ecommerce.exceptions;

public class InsufficientBalanceException extends BaseException {
    public InsufficientBalanceException(String message) {
        super(HttpStatus.PAYMENT_REQUIRED, "INSUFFICIENT_BALANCE", message);
    }
    
    public InsufficientBalanceException(double required, double available) {
        super(HttpStatus.PAYMENT_REQUIRED, "INSUFFICIENT_BALANCE", 
            String.format("Insufficient balance. Required: %.2f, Available: %.2f", required, available));
    }
}
