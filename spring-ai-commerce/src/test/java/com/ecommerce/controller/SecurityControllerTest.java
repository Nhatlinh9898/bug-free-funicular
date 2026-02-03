package com.ecommerce.controller;

import com.ecommerce.service.SecurityService;
import com.ecommerce.utils.JWTUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class SecurityControllerTest {
    
    private MockMvc mockMvc;
    
    @Mock
    private SecurityService securityService;
    
    @Mock
    private JWTUtil jwtUtil;
    
    @InjectMocks
    private SecurityController securityController;
    
    @BeforeEach
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(securityController).build();
    }
    
    @Test
    public void testAuthenticate() throws Exception {
        mockMvc.perform(post("/api/security/authenticate")
                .param("username", "testuser")
                .param("password", "password123")
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testRefreshToken() throws Exception {
        String token = "Bearer test-token";
        
        mockMvc.perform(post("/api/security/refresh-token")
                .header("Authorization", token)
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testChangePassword() throws Exception {
        mockMvc.perform(post("/api/security/change-password")
                .param("currentPassword", "password123")
                .param("newPassword", "newpassword123")
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testResetPassword() throws Exception {
        String email = "test@example.com";
        
        mockMvc.perform(post("/api/security/reset-password")
                .param("email", email)
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testVerifyToken() throws Exception {
        String token = "Bearer test-token";
        
        mockMvc.perform(post("/api/security/verify-token")
                .header("Authorization", token)
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testLogout() throws Exception {
        String token = "Bearer test-token";
        
        mockMvc.perform(post("/api/security/logout")
                .header("Authorization", token)
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testEnable2FA() throws Exception {
        String secret = "test-secret";
        
        mockMvc.perform(post("/api/security/2fa/enable")
                .param("secret", secret)
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testVerify2FA() throws Exception {
        String code = "123456";
        
        mockMvc.perform(post("/api/security/2fa/verify")
                .param("code", code)
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testDisable2FA() throws Exception {
        mockMvc.perform(post("/api/security/2fa/disable"))
            .andExpect(status().isOk());
    }
}
