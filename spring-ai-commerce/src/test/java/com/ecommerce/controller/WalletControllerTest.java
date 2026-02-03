package com.ecommerce.controller;

import com.ecommerce.service.WalletService;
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
public class WalletControllerTest {
    
    private MockMvc mockMvc;
    
    @Mock
    private WalletService walletService;
    
    @InjectMocks
    private WalletController walletController;
    
    @BeforeEach
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(walletController).build();
    }
    
    @Test
    public void testCreateWallet() throws Exception {
        String userId = "123";
        
        mockMvc.perform(post("/api/wallet")
                .param("userId", userId)
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testGetWallet() throws Exception {
        String userId = "123";
        
        mockMvc.perform(get("/api/wallet/" + userId))
            .andExpect(status().isOk());
    }
    
    @Test
    public void testDeposit() throws Exception {
        String userId = "123";
        double amount = 100.0;
        
        mockMvc.perform(post("/api/wallet/deposit")
                .param("userId", userId)
                .param("amount", String.valueOf(amount))
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testWithdraw() throws Exception {
        String userId = "123";
        double amount = 100.0;
        
        mockMvc.perform(post("/api/wallet/withdraw")
                .param("userId", userId)
                .param("amount", String.valueOf(amount))
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testTransfer() throws Exception {
        String fromUserId = "123";
        String toUserId = "456";
        double amount = 100.0;
        
        mockMvc.perform(post("/api/wallet/transfer")
                .param("fromUserId", fromUserId)
                .param("toUserId", toUserId)
                .param("amount", String.valueOf(amount))
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testPay() throws Exception {
        String userId = "123";
        double amount = 100.0;
        String orderId = "order123";
        
        mockMvc.perform(post("/api/wallet/pay")
                .param("userId", userId)
                .param("amount", String.valueOf(amount))
                .param("orderId", orderId)
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testGetTransactions() throws Exception {
        String userId = "123";
        
        mockMvc.perform(get("/api/wallet/transactions/" + userId)
                .param("page", "0")
                .param("size", "10")
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testGetWalletAnalytics() throws Exception {
        String userId = "123";
        
        mockMvc.perform(get("/api/wallet/analytics/" + userId))
            .andExpect(status().isOk());
    }
}
