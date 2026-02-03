package com.ecommerce.utils;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class JWTUtilTest {
    
    @Autowired
    private JWTUtil jwtUtil;
    
    private static final String TEST_USERNAME = "testuser";
    private static final String TEST_ROLE = "USER";
    
    @Test
    public void testGenerateToken() {
        String token = jwtUtil.generateToken(TEST_USERNAME, TEST_ROLE);
        assertNotNull(token);
        assertTrue(token.startsWith("Bearer "));
    }
    
    @Test
    public void testExtractUsername() {
        String token = jwtUtil.generateToken(TEST_USERNAME, TEST_ROLE);
        String username = jwtUtil.extractUsername(token);
        assertEquals(TEST_USERNAME, username);
    }
    
    @Test
    public void testIsTokenValid() {
        String token = jwtUtil.generateToken(TEST_USERNAME, TEST_ROLE);
        assertTrue(jwtUtil.isTokenValid(token, TEST_USERNAME));
    }
    
    @Test
    public void testIsTokenExpired() {
        String token = jwtUtil.generateToken(TEST_USERNAME, TEST_ROLE);
        assertFalse(jwtUtil.isTokenExpired(token));
    }
    
    @Test
    public void testGetExpirationDate() {
        String token = jwtUtil.generateToken(TEST_USERNAME, TEST_ROLE);
        Date expiration = jwtUtil.getExpirationDate(token);
        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }
    
    @Test
    public void testGetRole() {
        String token = jwtUtil.generateToken(TEST_USERNAME, TEST_ROLE);
        String role = jwtUtil.getRole(token);
        assertEquals(TEST_ROLE, role);
    }
    
    @Test
    public void testInvalidToken() {
        String invalidToken = "Bearer invalid-token";
        assertFalse(jwtUtil.isTokenValid(invalidToken, TEST_USERNAME));
    }
    
    @Test
    public void testExpiredToken() {
        String token = jwtUtil.generateToken(TEST_USERNAME, TEST_ROLE);
        // Wait for token to expire
        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        assertTrue(jwtUtil.isTokenExpired(token));
    }
}
