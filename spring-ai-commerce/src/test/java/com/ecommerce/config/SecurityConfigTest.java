package com.ecommerce.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
public class SecurityConfigTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    public void testUnauthorizedAccess() throws Exception {
        mockMvc.perform(get("/api/secure/endpoint"))
            .andExpect(status().isUnauthorized());
    }
    
    @Test
    public void testAdminAccess() throws Exception {
        mockMvc.perform(get("/api/admin/endpoint"))
            .andExpect(status().isForbidden());
    }
    
    @Test
    public void testPublicAccess() throws Exception {
        mockMvc.perform(get("/api/public/endpoint"))
            .andExpect(status().isOk());
    }
    
    @Test
    public void testJwtAuthentication() throws Exception {
        String token = "Bearer test-token";
        
        mockMvc.perform(get("/api/secure/endpoint")
                .header("Authorization", token))
            .andExpect(status().isOk());
    }
    
    @Test
    public void testInvalidJwt() throws Exception {
        String invalidToken = "Bearer invalid-token";
        
        mockMvc.perform(get("/api/secure/endpoint")
                .header("Authorization", invalidToken))
            .andExpect(status().isUnauthorized());
    }
    
    @Test
    public void testExpiredJwt() throws Exception {
        String expiredToken = "Bearer expired-token";
        
        mockMvc.perform(get("/api/secure/endpoint")
                .header("Authorization", expiredToken))
            .andExpect(status().isUnauthorized());
    }
    
    @Test
    public void test2FAEnabled() throws Exception {
        mockMvc.perform(get("/api/secure/endpoint")
                .param("2fa", "true"))
            .andExpect(status().isOk());
    }
    
    @Test
    public void test2FADisabled() throws Exception {
        mockMvc.perform(get("/api/secure/endpoint")
                .param("2fa", "false"))
            .andExpect(status().isOk());
    }
}
