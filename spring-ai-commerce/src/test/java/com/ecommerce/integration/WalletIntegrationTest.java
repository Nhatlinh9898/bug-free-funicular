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
public class WalletIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    private static final String TEST_TOKEN = "Bearer test-token";
    private static final double TEST_AMOUNT = 100.0;
    private static final String TEST_CURRENCY = "USD";
    
    @Test
    public void testWalletCreation() throws Exception {
        String json = "{\"currency\":\"" + TEST_CURRENCY + "\"}";
        
        mockMvc.perform(post("/api/wallets")
                .header("Authorization", TEST_TOKEN)
                .contentType("application/json")
                .content(json))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("currency").value(TEST_CURRENCY));
    }
    
    @Test
    public void testWalletRetrieval() throws Exception {
        mockMvc.perform(get("/api/wallets")
                .header("Authorization", TEST_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("balance").exists());
    }
    
    @Test
    public void testDeposit() throws Exception {
        String json = "{\"amount\":" + TEST_AMOUNT + "}";
        
        mockMvc.perform(post("/api/wallets/deposit")
                .header("Authorization", TEST_TOKEN)
                .contentType("application/json")
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("balance").value(TEST_AMOUNT));
    }
    
    @Test
    public void testWithdrawal() throws Exception {
        String json = "{\"amount\":50.0}";
        
        mockMvc.perform(post("/api/wallets/withdraw")
                .header("Authorization", TEST_TOKEN)
                .contentType("application/json")
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("balance").value(50.0));
    }
    
    @Test
    public void testTransfer() throws Exception {
        String json = "{\"recipientId\":\"user123\",\"amount\":50.0}";
        
        mockMvc.perform(post("/api/wallets/transfer")
                .header("Authorization", TEST_TOKEN)
                .contentType("application/json")
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("message").value("Transfer successful"));
    }
    
    @Test
    public void testPayment() throws Exception {
        String json = "{\"orderId\":\"123\",\"amount\":100.0}";
        
        mockMvc.perform(post("/api/wallets/payment")
                .header("Authorization", TEST_TOKEN)
                .contentType("application/json")
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("transactionId").exists());
    }
    
    @Test
    public void testTransactionHistory() throws Exception {
        mockMvc.perform(get("/api/wallets/transactions")
                .header("Authorization", TEST_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].amount").exists());
    }
    
    @Test
    public void testExchangeRate() throws Exception {
        String json = "{\"fromCurrency\":\"USD\",\"toCurrency\":\"EUR\",\"amount\":100.0}";
        
        mockMvc.perform(post("/api/wallets/exchange")
                .contentType("application/json")
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("convertedAmount").exists());
    }
    
    @Test
    public void testWalletAnalytics() throws Exception {
        mockMvc.perform(get("/api/wallets/analytics")
                .header("Authorization", TEST_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("totalSpent").exists())
            .andExpect(jsonPath("totalEarned").exists());
    }
}
