package com.embc.blockchain.core;

import lombok.Data;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;

@Data
public class Transaction {
    private String id;
    private String fromAddress;
    private String toAddress;
    private double amount;
    private String timestamp;
    private String signature;

    public Transaction(String fromAddress, String toAddress, double amount) {
        this.fromAddress = fromAddress;
        this.toAddress = toAddress;
        this.amount = amount;
        this.timestamp = new Date().toString();
        this.id = calculateHash();
    }

    public String calculateHash() {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String toHash = fromAddress + toAddress + Double.toString(amount) + timestamp;
            byte[] bytes = digest.digest(toHash.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error calculating transaction hash", e);
        }
    }

    public void signTransaction(String signature) {
        this.signature = signature;
    }

    public boolean isValid() {
        if (signature == null || signature.isEmpty()) {
            return false;
        }
        return true;
    }
}
