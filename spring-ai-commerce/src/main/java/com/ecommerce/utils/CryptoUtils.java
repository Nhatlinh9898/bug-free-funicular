package com.ecommerce.utils;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

public class CryptoUtils {
    
    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";
    
    private CryptoUtils() {}
    
    // Generate secure random string
    public static String generateSecureRandomString(int length) {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[length];
        random.nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }
    
    // Generate secure random number
    public static long generateSecureRandomNumber() {
        SecureRandom random = new SecureRandom();
        return random.nextLong();
    }
    
    // Generate AES key
    public static SecretKey generateAESKey() throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance(ALGORITHM);
        keyGen.init(256);
        return keyGen.generateKey();
    }
    
    // Encrypt text
    public static String encrypt(String text, SecretKey key, byte[] iv) throws Exception {
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(iv));
        byte[] encrypted = cipher.doFinal(text.getBytes());
        return Base64.getEncoder().encodeToString(encrypted);
    }
    
    // Decrypt text
    public static String decrypt(String encryptedText, SecretKey key, byte[] iv) throws Exception {
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(iv));
        byte[] decoded = Base64.getDecoder().decode(encryptedText);
        byte[] decrypted = cipher.doFinal(decoded);
        return new String(decrypted);
    }
    
    // Generate initialization vector
    public static byte[] generateIV() {
        byte[] iv = new byte[16];
        new SecureRandom().nextBytes(iv);
        return iv;
    }
    
    // Hash password with salt
    public static String hashWithSalt(String password, String salt) {
        StringBuilder hash = new StringBuilder();
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(salt.getBytes());
            byte[] hashBytes = digest.digest(password.getBytes());
            for (byte b : hashBytes) {
                hash.append(String.format("%02x", b));
            }
        } catch (Exception e) {
            throw new RuntimeException("Error hashing password", e);
        }
        return hash.toString();
    }
    
    // Generate salt
    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }
    
    // Generate JWT token
    public static String generateJWTToken(String userId, String secret) {
        // Simple JWT generation (in production use a proper JWT library)
        long timestamp = System.currentTimeMillis();
        String payload = userId + ":" + timestamp;
        String signature = hashWithSalt(payload, secret);
        return Base64.getEncoder().encodeToString((payload + ":" + signature).getBytes());
    }
    
    // Verify JWT token
    public static boolean verifyJWTToken(String token, String secret) {
        try {
            String decoded = new String(Base64.getDecoder().decode(token));
            String[] parts = decoded.split(":");
            if (parts.length != 3) return false;
            String userId = parts[0];
            long timestamp = Long.parseLong(parts[1]);
            String signature = parts[2];
            String payload = userId + ":" + timestamp;
            String expectedSignature = hashWithSalt(payload, secret);
            return signature.equals(expectedSignature);
        } catch (Exception e) {
            return false;
        }
    }
    
    // Generate secure password
    public static String generateSecurePassword(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()";
        StringBuilder password = new StringBuilder();
        SecureRandom random = new SecureRandom();
        for (int i = 0; i < length; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }
        return password.toString();
    }
    
    // Generate secure API key
    public static String generateAPIKey() {
        return generateSecureRandomString(32);
    }
    
    // Generate secure session token
    public static String generateSessionToken() {
        return generateSecureRandomString(64);
    }
    
    // Generate secure CSRF token
    public static String generateCSRFToken() {
        return generateSecureRandomString(32);
    }
}
