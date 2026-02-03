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
public class BusinessIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    private static final String TEST_TOKEN = "Bearer test-token";
    private static final String TEST_BUSINESS_NAME = "Test Business";
    private static final String TEST_CATEGORY = "Retail";
    
    @Test
    public void testBusinessCreation() throws Exception {
        String json = "{\"name\":\"" + TEST_BUSINESS_NAME + "\",\"category\":\"" + TEST_CATEGORY + "\"}";
        
        mockMvc.perform(post("/api/businesses")
                .header("Authorization", TEST_TOKEN)
                .contentType("application/json")
                .content(json))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("name").value(TEST_BUSINESS_NAME))
            .andExpect(jsonPath("category").value(TEST_CATEGORY));
    }
    
    @Test
    public void testBusinessRetrieval() throws Exception {
        mockMvc.perform(get("/api/businesses/123")
                .header("Authorization", TEST_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("name").value(TEST_BUSINESS_NAME));
    }
    
    @Test
    public void testBusinessUpdate() throws Exception {
        String json = "{\"name\":\"Updated Business\",\"category\":\"Wholesale\"}";
        
        mockMvc.perform(put("/api/businesses/123")
                .header("Authorization", TEST_TOKEN)
                .contentType("application/json")
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("name").value("Updated Business"))
            .andExpect(jsonPath("category").value("Wholesale"));
    }
    
    @Test
    public void testBusinessAnalytics() throws Exception {
        mockMvc.perform(get("/api/businesses/123/analytics")
                .header("Authorization", TEST_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("revenue").exists())
            .andExpect(jsonPath("expenses").exists())
            .andExpect(jsonPath("profit").exists());
    }
    
    @Test
    public void testBusinessForecast() throws Exception {
        mockMvc.perform(get("/api/businesses/123/forecast")
                .header("Authorization", TEST_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("predictedRevenue").exists())
            .andExpect(jsonPath("predictedExpenses").exists());
    }
    
    @Test
    public void testBusinessOptimization() throws Exception {
        mockMvc.perform(get("/api/businesses/123/optimize")
                .header("Authorization", TEST_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("recommendations").isArray());
    }
    
    @Test
    public void testBusinessReport() throws Exception {
        mockMvc.perform(get("/api/businesses/123/report")
                .header("Authorization", TEST_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("financialMetrics").exists())
            .andExpect(jsonPath("operationalMetrics").exists());
    }
    
    @Test
    public void testBusinessSearch() throws Exception {
        mockMvc.perform(get("/api/businesses/search?query=" + TEST_BUSINESS_NAME)
                .header("Authorization", TEST_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].name").value(TEST_BUSINESS_NAME));
    }
    
    @Test
    public void testBusinessCategory() throws Exception {
        mockMvc.perform(get("/api/businesses/categories/" + TEST_CATEGORY)
                .header("Authorization", TEST_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].category").value(TEST_CATEGORY));
    }
    
    @Test
    public void testBusinessRevenue() throws Exception {
        mockMvc.perform(get("/api/businesses/123/revenue")
                .header("Authorization", TEST_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("monthlyRevenue").isArray());
    }
    
    @Test
    public void testBusinessExpense() throws Exception {
        mockMvc.perform(get("/api/businesses/123/expenses")
                .header("Authorization", TEST_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("monthlyExpenses").isArray());
    }
}
