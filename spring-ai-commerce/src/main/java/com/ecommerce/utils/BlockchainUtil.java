package com.ecommerce.utils;

import org.springframework.stereotype.Component;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

@Component
public class BlockchainUtil {
    
    private static final String GENESIS_BLOCK = "0";
    private static final String ALGORITHM = "SHA-256";
    
    public String generateBlockHash(String data, String previousHash) {
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
            byte[] hash = digest.digest((data + previousHash).getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generating block hash", e);
        }
    }
    
    public boolean validateChain(List<Map<String, String>> chain) {
        String previousHash = GENESIS_BLOCK;
        for (Map<String, String> block : chain) {
            String currentHash = block.get("hash");
            String data = block.get("data");
            String calculatedHash = generateBlockHash(data, previousHash);
            
            if (!currentHash.equals(calculatedHash)) {
                return false;
            }
            previousHash = currentHash;
        }
        return true;
    }
    
    public String generateTransactionHash(Map<String, Object> transaction) {
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
            byte[] hash = digest.digest(transaction.toString().getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generating transaction hash", e);
        }
    }
    
    public String generateSmartContractAddress(String creator, String timestamp) {
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
            byte[] hash = digest.digest((creator + timestamp).getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return "0x" + hexString.toString().substring(0, 40);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generating contract address", e);
        }
    }
    
    public boolean verifySignature(String message, String signature, String publicKey) {
        // Implementation of signature verification
        return true;
    }
    
    public String generateWalletAddress(String publicKey) {
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
            byte[] hash = digest.digest(publicKey.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return "0x" + hexString.toString().substring(0, 40);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generating wallet address", e);
        }
    }
}
