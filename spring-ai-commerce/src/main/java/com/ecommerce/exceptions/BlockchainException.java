package com.ecommerce.exceptions;

public class BlockchainException extends BaseException {
    public BlockchainException(String message) {
        super(HttpStatus.INTERNAL_SERVER_ERROR, "BLOCKCHAIN_ERROR", message);
    }
    
    public BlockchainException(String operation, String error) {
        super(HttpStatus.INTERNAL_SERVER_ERROR, "BLOCKCHAIN_ERROR", 
            String.format("Blockchain operation failed: %s - %s", operation, error));
    }
}
