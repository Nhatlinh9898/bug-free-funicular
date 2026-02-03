package com.ecommerce.controller;

import com.ecommerce.service.BusinessService;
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
public class BusinessControllerTest {
    
    private MockMvc mockMvc;
    
    @Mock
    private BusinessService businessService;
    
    @InjectMocks
    private BusinessController businessController;
    
    @BeforeEach
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(businessController).build();
    }
    
    @Test
    public void testCreateBusiness() throws Exception {
        mockMvc.perform(post("/api/business")
                .contentType("application/json")
                .content("{\"name\":\"Test Business\",\"category\":\"Retail\"}")
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testGetBusiness() throws Exception {
        String businessId = "123";
        
        mockMvc.perform(get("/api/business/" + businessId))
            .andExpect(status().isOk());
    }
    
    @Test
    public void testUpdateBusiness() throws Exception {
        String businessId = "123";
        
        mockMvc.perform(put("/api/business/" + businessId)
                .contentType("application/json")
                .content("{\"name\":\"Updated Business\"}")
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testForecastRevenue() throws Exception {
        String businessId = "123";
        int days = 30;
        
        mockMvc.perform(post("/api/business/forecast")
                .param("businessId", businessId)
                .param("days", String.valueOf(days))
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testOptimizeBusiness() throws Exception {
        mockMvc.perform(post("/api/business/optimize"))
            .andExpect(status().isOk());
    }
    
    @Test
    public void testGetBusinessAnalytics() throws Exception {
        String businessId = "123";
        
        mockMvc.perform(get("/api/business/analytics/" + businessId))
            .andExpect(status().isOk());
    }
    
    @Test
    public void testGetBusinessRecommendations() throws Exception {
        String businessId = "123";
        int count = 5;
        
        mockMvc.perform(post("/api/business/recommendations")
                .param("businessId", businessId)
                .param("count", String.valueOf(count))
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testGenerateBusinessReport() throws Exception {
        String businessId = "123";
        String type = "financial";
        
        mockMvc.perform(post("/api/business/report")
                .param("businessId", businessId)
                .param("type", type)
            )
            .andExpect(status().isOk());
    }
}
