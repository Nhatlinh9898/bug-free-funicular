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
public class FraudDetectionAIIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    private static final String TEST_TOKEN = "Bearer test-token";
    private static final String TEST_TRANSACTION_ID = "trans123";
    private static final String TEST_USER_ID = "user123";
    
    @Test
    public void testAnalyzeTransaction() throws Exception {
        String json = "{\"transactionId\":\"" + TEST_TRANSACTION_ID + "\",\"amount\":1000.0,\"userId\":\"" + TEST_USER_ID + "\"}";
        
        mockMvc.perform(post("/api/ai/fraud/analyze")
                .header("Authorization", TEST_TOKEN)
                .contentType("application/json")
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("riskScore").exists())
            .andExpect(jsonPath("isSuspicious").exists());
    }
    
    @Test
    public void testGetTransactionHistory() throws Exception {
        mockMvc.perform(get("/api/ai/fraud/history")
                .header("Authorization", TEST_TOKEN)
                .param("userId", TEST_USER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].transactionId").exists());
    }
    
    @Test
    public void testGetBehaviorPatterns() throws Exception {
        mockMvc.perform(get("/api/ai/fraud/patterns")
                .header("Authorization", TEST_TOKEN)
                .param("userId", TEST_USER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].pattern").exists());
    }
    
    @Test
    public void testGetRiskScore() throws Exception {
        mockMvc.perform(get("/api/ai/fraud/risk")
                .header("Authorization", TEST_TOKEN)
                .param("userId", TEST_USER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("riskLevel").exists());
    }
    
    @Test
    public void testGetSuspiciousTransactions() throws Exception {
        mockMvc.perform(get("/api/ai/fraud/suspicious")
                .header("Authorization", TEST_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].transactionId").exists());
    }
    
    @Test
    public void testGetFraudPatterns() throws Exception {
        mockMvc.perform(get("/api/ai/fraud/patterns")
                .header("Authorization", TEST_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].pattern").exists());
    }
    
    @Test
    public void testGetTransactionAnalysis() throws Exception {
        mockMvc.perform(get("/api/ai/fraud/analysis")
                .header("Authorization", TEST_TOKEN)
                .param("transactionId", TEST_TRANSACTION_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("analysis").exists());
    }
    
    @Test
    public void testGetUserRiskProfile() throws Exception {
        mockMvc.perform(get("/api/ai/fraud/profile")
                .header("Authorization", TEST_TOKEN)
                .param("userId", TEST_USER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("riskProfile").exists());
    }
    
    @Test
    public void testGetLocationAnalysis() throws Exception {
        String json = "{\"latitude\":37.7749,\"longitude\":-122.4194,\"transactionId\":\"" + TEST_TRANSACTION_ID + "\"}";
        
        mockMvc.perform(post("/api/ai/fraud/location")
                .header("Authorization", TEST_TOKEN)
                .contentType("application/json")
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("locationRisk").exists());
    }
    
    @Test
    public void testGetDeviceAnalysis() throws Exception {
        String json = "{\"deviceId\":\"device123\",\"transactionId\":\"" + TEST_TRANSACTION_ID + "\"}";
        
        mockMvc.perform(post("/api/ai/fraud/device")
                .header("Authorization", TEST_TOKEN)
                .contentType("application/json")
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("deviceRisk").exists());
    }
}
