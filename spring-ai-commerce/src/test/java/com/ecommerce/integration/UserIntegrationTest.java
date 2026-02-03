package com.ecommerce.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
public class UserIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    private static final String TEST_USERNAME = "testuser";
    private static final String TEST_PASSWORD = "Password123!";
    private static final String TEST_EMAIL = "test@example.com";
    
    @Test
    public void testUserRegistration() throws Exception {
        String json = "{\"username\":\"" + TEST_USERNAME + "\",\"password\":\"" + TEST_PASSWORD + "\",\"email\":\"" + TEST_EMAIL + "\"}";
        
        mockMvc.perform(post("/api/auth/register")
                .contentType("application/json")
                .content(json))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("username").value(TEST_USERNAME))
            .andExpect(jsonPath("email").value(TEST_EMAIL));
    }
    
    @Test
    public void testUserLogin() throws Exception {
        String json = "{\"username\":\"" + TEST_USERNAME + "\",\"password\":\"" + TEST_PASSWORD + "\"}";
        
        mockMvc.perform(post("/api/auth/login")
                .contentType("application/json")
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("token").exists())
            .andExpect(jsonPath("username").value(TEST_USERNAME));
    }
    
    @Test
    public void testUserProfile() throws Exception {
        String token = "Bearer test-token";
        
        mockMvc.perform(get("/api/users/profile")
                .header("Authorization", token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("username").value(TEST_USERNAME))
            .andExpect(jsonPath("email").value(TEST_EMAIL));
    }
    
    @Test
    public void testUserUpdate() throws Exception {
        String token = "Bearer test-token";
        String json = "{\"firstName\":\"Test\",\"lastName\":\"User\"}";
        
        mockMvc.perform(put("/api/users/profile")
                .header("Authorization", token)
                .contentType("application/json")
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("firstName").value("Test"))
            .andExpect(jsonPath("lastName").value("User"));
    }
    
    @Test
    public void testUserSearch() throws Exception {
        mockMvc.perform(get("/api/users/search?query=" + TEST_USERNAME))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].username").value(TEST_USERNAME));
    }
    
    @Test
    public void testUserDeletion() throws Exception {
        String token = "Bearer test-token";
        
        mockMvc.perform(delete("/api/users/profile")
                .header("Authorization", token))
            .andExpect(status().isNoContent());
    }
    
    @Test
    public void testUserVerification() throws Exception {
        String token = "test-verification-token";
        
        mockMvc.perform(get("/api/auth/verify?token=" + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("verified").value(true));
    }
    
    @Test
    public void testPasswordReset() throws Exception {
        String token = "test-reset-token";
        String json = "{\"password\":\"" + TEST_PASSWORD + "\"}";
        
        mockMvc.perform(post("/api/auth/reset-password")
                .param("token", token)
                .contentType("application/json")
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("message").value("Password reset successful"));
    }
}
