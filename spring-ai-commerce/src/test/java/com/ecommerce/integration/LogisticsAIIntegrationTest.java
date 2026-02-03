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
public class LogisticsAIIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    private static final String TEST_TOKEN = "Bearer test-token";
    private static final String TEST_ORDER_ID = "order123";
    private static final String TEST_WAREHOUSE_ID = "warehouse123";
    
    @Test
    public void testOptimizeRoute() throws Exception {
        String json = "{\"origin\":\"37.7749,-122.4194\",\"destination\":\"34.0522,-118.2437\",\"orderIds\":[\"" + TEST_ORDER_ID + "\"]}";
        
        mockMvc.perform(post("/api/ai/logistics/route")
                .header("Authorization", TEST_TOKEN)
                .contentType("application/json")
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("optimizedRoute").exists());
    }
    
    @Test
    public void testPredictDeliveryTime() throws Exception {
        String json = "{\"orderId\":\"" + TEST_ORDER_ID + "\",\"distance\":1000.0}";
        
        mockMvc.perform(post("/api/ai/logistics/delivery-time")
                .header("Authorization", TEST_TOKEN)
                .contentType("application/json")
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("estimatedDeliveryTime").exists());
    }
    
    @Test
    public void testOptimizeInventory() throws Exception {
        mockMvc.perform(get("/api/ai/logistics/inventory")
                .header("Authorization", TEST_TOKEN)
                .param("warehouseId", TEST_WAREHOUSE_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("optimizationSuggestions").exists());
    }
    
    @Test
    public void testPredictDemand() throws Exception {
        mockMvc.perform(get("/api/ai/logistics/demand")
                .header("Authorization", TEST_TOKEN)
                .param("productId", TEST_ORDER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("predictedDemand").exists());
    }
    
    @Test
    public void testOptimizeWarehouseLayout() throws Exception {
        mockMvc.perform(get("/api/ai/logistics/layout")
                .header("Authorization", TEST_TOKEN)
                .param("warehouseId", TEST_WAREHOUSE_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("layoutOptimization").exists());
    }
    
    @Test
    public void testTrackShipment() throws Exception {
        mockMvc.perform(get("/api/ai/logistics/track")
                .header("Authorization", TEST_TOKEN)
                .param("orderId", TEST_ORDER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("shipmentStatus").exists());
    }
    
    @Test
    public void testPredictReturnRate() throws Exception {
        mockMvc.perform(get("/api/ai/logistics/returns")
                .header("Authorization", TEST_TOKEN)
                .param("productId", TEST_ORDER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("predictedReturnRate").exists());
    }
    
    @Test
    public void testOptimizeDeliverySchedule() throws Exception {
        mockMvc.perform(get("/api/ai/logistics/schedule")
                .header("Authorization", TEST_TOKEN)
                .param("warehouseId", TEST_WAREHOUSE_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("optimizedSchedule").exists());
    }
    
    @Test
    public void testPredictShippingCost() throws Exception {
        String json = "{\"weight\":10.0,\"distance\":1000.0,\"orderIds\":[\"" + TEST_ORDER_ID + "\"]}";
        
        mockMvc.perform(post("/api/ai/logistics/cost")
                .header("Authorization", TEST_TOKEN)
                .contentType("application/json")
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("estimatedCost").exists());
    }
    
    @Test
    public void testOptimizePackaging() throws Exception {
        mockMvc.perform(get("/api/ai/logistics/packaging")
                .header("Authorization", TEST_TOKEN)
                .param("orderId", TEST_ORDER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("packagingOptimization").exists());
    }
    
    @Test
    public void testPredictDeliveryWindow() throws Exception {
        mockMvc.perform(get("/api/ai/logistics/window")
                .header("Authorization", TEST_TOKEN)
                .param("orderId", TEST_ORDER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("deliveryWindow").exists());
    }
}
