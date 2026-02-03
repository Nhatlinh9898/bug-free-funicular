package ecommerce_tests;

import com.ecommerce.controller.SecurityController;
import com.ecommerce.service.SecurityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class SecurityTest {
    
    @Mock
    private SecurityService securityService;
    
    @InjectMocks
    private SecurityController securityController;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    void testAuthenticate() {
        String username = "testuser";
        String password = "password123";
        
        when(securityService.authenticate(username, password)).thenReturn(new HashMap<>());
        
        ResponseEntity<?> response = securityController.authenticate(username, password);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testChangePassword() {
        String userId = "123";
        String currentPassword = "password123";
        String newPassword = "newpassword123";
        
        doNothing().when(securityService).changePassword(userId, currentPassword, newPassword);
        
        ResponseEntity<?> response = securityController.changePassword(userId, currentPassword, newPassword);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testEnable2FA() {
        String userId = "123";
        
        doNothing().when(securityService).enable2FA(userId);
        
        ResponseEntity<?> response = securityController.enable2FA(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testDisable2FA() {
        String userId = "123";
        
        doNothing().when(securityService).disable2FA(userId);
        
        ResponseEntity<?> response = securityController.disable2FA(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testGenerate2FASecret() {
        String userId = "123";
        
        when(securityService.generate2FASecret(userId)).thenReturn(new HashMap<>());
        
        ResponseEntity<?> response = securityController.generate2FASecret(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testVerify2FA() {
        String userId = "123";
        String code = "123456";
        
        when(securityService.verify2FA(userId, code)).thenReturn(true);
        
        ResponseEntity<?> response = securityController.verify2FA(userId, code);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testGetSecurityStatus() {
        String userId = "123";
        
        when(securityService.getSecurityStatus(userId)).thenReturn(new HashMap<>());
        
        ResponseEntity<?> response = securityController.getSecurityStatus(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testGetSecurityAnalytics() {
        String userId = "123";
        
        when(securityService.getSecurityAnalytics(userId)).thenReturn(new HashMap<>());
        
        ResponseEntity<?> response = securityController.getSecurityAnalytics(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
}
