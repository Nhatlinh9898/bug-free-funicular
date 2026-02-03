package com.ecommerce.blockchain;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class Transaction {
    private String id;
    private String sender;
    private String recipient;
    private BigDecimal amount;
    private String signature;
    private Date timestamp;
    private String metadata;

    public Transaction(String sender, String recipient, BigDecimal amount, String metadata) {
        this.sender = sender;
        this.recipient = recipient;
        this.amount = amount;
        this.metadata = metadata;
        this.timestamp = new Date();
        this.id = generateTransactionId();
    }

    private String generateTransactionId() {
        return "TX-" + System.currentTimeMillis() + "-" + Math.abs(new Random().nextLong());
    }

    public String calculateHash() {
        return CryptoUtils.hashWithSalt(
            sender + recipient + amount + timestamp.getTime() + metadata,
            "transaction_salt"
        );
    }

    public void signTransaction(String privateKey) {
        // In a real implementation, this would use a proper digital signature
        this.signature = CryptoUtils.hashWithSalt(
            calculateHash() + privateKey,
            "signature_salt"
        );
    }

    public boolean isValid() {
        if (sender == null || recipient == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        
        if (signature == null || signature.isEmpty()) {
            return false;
        }
        
        // Verify signature
        // In a real implementation, this would verify the digital signature
        String calculatedHash = calculateHash();
        String calculatedSignature = CryptoUtils.hashWithSalt(
            calculatedHash + "private_key_placeholder",
            "signature_salt"
        );
        
        return calculatedSignature.equals(signature);
    }
}
