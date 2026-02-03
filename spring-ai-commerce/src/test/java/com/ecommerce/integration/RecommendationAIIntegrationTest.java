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
public class RecommendationAIIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    private static final String TEST_TOKEN = "Bearer test-token";
    private static final String TEST_USER_ID = "user123";
    private static final String TEST_PRODUCT_ID = "prod123";
    
    @Test
    public void testGetRecommendations() throws Exception {
        mockMvc.perform(get("/api/ai/recommendations")
                .header("Authorization", TEST_TOKEN)
                .param("userId", TEST_USER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].productId").exists());
    }
    
    @Test
    public void testUpdatePreferences() throws Exception {
        String json = "{\"productId\":\"" + TEST_PRODUCT_ID + "\",\"rating\":4.5}";
        
        mockMvc.perform(post("/api/ai/preferences")
                .header("Authorization", TEST_TOKEN)
                .contentType("application/json")
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("message").value("Preferences updated successfully"));
    }
    
    @Test
    public void testGetUserVector() throws Exception {
        mockMvc.perform(get("/api/ai/user-vector")
                .header("Authorization", TEST_TOKEN)
                .param("userId", TEST_USER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("vector").isArray());
    }
    
    @Test
    public void testGetSimilarProducts() throws Exception {
        mockMvc.perform(get("/api/ai/similar-products")
                .header("Authorization", TEST_TOKEN)
                .param("productId", TEST_PRODUCT_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].productId").exists());
    }
    
    @Test
    public void testGetBehaviorAnalysis() throws Exception {
        mockMvc.perform(get("/api/ai/behavior")
                .header("Authorization", TEST_TOKEN)
                .param("userId", TEST_USER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("purchaseFrequency").exists())
            .andExpect(jsonPath("averageSpend").exists());
    }
    
    @Test
    public void testGetCategoryPreferences() throws Exception {
        mockMvc.perform(get("/api/ai/category-preferences")
                .header("Authorization", TEST_TOKEN)
                .param("userId", TEST_USER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].category").exists());
    }
    
    @Test
    public void testGetTrendingProducts() throws Exception {
        mockMvc.perform(get("/api/ai/trending")
                .header("Authorization", TEST_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].productId").exists());
    }
    
    @Test
    public void testGetPersonalizedOffers() throws Exception {
        mockMvc.perform(get("/api/ai/offers")
                .header("Authorization", TEST_TOKEN)
                .param("userId", TEST_USER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].offerId").exists());
    }
    
    @Test
    public void testGetCrossSellRecommendations() throws Exception {
        mockMvc.perform(get("/api/ai/cross-sell")
                .header("Authorization", TEST_TOKEN)
                .param("productId", TEST_PRODUCT_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].productId").exists());
    }
    
    @Test
    public void testGetUpSellRecommendations() throws Exception {
        mockMvc.perform(get("/api/ai/up-sell")
                .header("Authorization", TEST_TOKEN)
                .param("productId", TEST_PRODUCT_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].productId").exists());
    }
}
