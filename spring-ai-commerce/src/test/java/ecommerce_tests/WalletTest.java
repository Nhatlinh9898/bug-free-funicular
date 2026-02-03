package ecommerce_tests;

import com.ecommerce.controller.WalletController;
import com.ecommerce.service.WalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class WalletTest {
    
    @Mock
    private WalletService walletService;
    
    @InjectMocks
    private WalletController walletController;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    void testCreateWallet() {
        String userId = "123";
        
        when(walletService.createWallet(userId)).thenReturn(new HashMap<>());
        
        ResponseEntity<?> response = walletController.createWallet(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testDeposit() {
        String userId = "123";
        BigDecimal amount = new BigDecimal("100.00");
        
        when(walletService.deposit(userId, amount)).thenReturn(new HashMap<>());
        
        ResponseEntity<?> response = walletController.deposit(userId, amount);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testWithdraw() {
        String userId = "123";
        BigDecimal amount = new BigDecimal("50.00");
        
        when(walletService.withdraw(userId, amount)).thenReturn(new HashMap<>());
        
        ResponseEntity<?> response = walletController.withdraw(userId, amount);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testTransfer() {
        String fromUserId = "123";
        String toUserId = "456";
        BigDecimal amount = new BigDecimal("25.00");
        
        when(walletService.transfer(fromUserId, toUserId, amount)).thenReturn(new HashMap<>());
        
        ResponseEntity<?> response = walletController.transfer(fromUserId, toUserId, amount);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testGetWalletBalance() {
        String userId = "123";
        
        when(walletService.getWalletBalance(userId)).thenReturn(new BigDecimal("100.00"));
        
        ResponseEntity<?> response = walletController.getWalletBalance(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testGetWalletTransactions() {
        String userId = "123";
        
        when(walletService.getWalletTransactions(userId)).thenReturn(new ArrayList<>());
        
        ResponseEntity<?> response = walletController.getWalletTransactions(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testGetWalletAnalytics() {
        String userId = "123";
        
        when(walletService.getWalletAnalytics(userId)).thenReturn(new HashMap<>());
        
        ResponseEntity<?> response = walletController.getWalletAnalytics(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testGetWalletStatus() {
        String userId = "123";
        
        when(walletService.getWalletStatus(userId)).thenReturn(new HashMap<>());
        
        ResponseEntity<?> response = walletController.getWalletStatus(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
}
