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
public class CartIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    private static final String TEST_TOKEN = "Bearer test-token";
    private static final String TEST_PRODUCT_ID = "123";
    private static final int TEST_QUANTITY = 2;
    
    @Test
    public void testAddToCart() throws Exception {
        String json = "{\"productId\":\"" + TEST_PRODUCT_ID + "\",\"quantity\":" + TEST_QUANTITY + "}";
        
        mockMvc.perform(post("/api/carts")
                .header("Authorization", TEST_TOKEN)
                .contentType("application/json")
                .content(json))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("productId").value(TEST_PRODUCT_ID))
            .andExpect(jsonPath("quantity").value(TEST_QUANTITY));
    }
    
    @Test
    public void testGetCart() throws Exception {
        mockMvc.perform(get("/api/carts")
                .header("Authorization", TEST_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("items").isArray())
            .andExpect(jsonPath("total").exists());
    }
    
    @Test
    public void testUpdateCart() throws Exception {
        String json = "{\"productId\":\"" + TEST_PRODUCT_ID + "\",\"quantity\":3}";
        
        mockMvc.perform(put("/api/carts")
                .header("Authorization", TEST_TOKEN)
                .contentType("application/json")
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("quantity").value(3));
    }
    
    @Test
    public void testRemoveFromCart() throws Exception {
        mockMvc.perform(delete("/api/carts/" + TEST_PRODUCT_ID)
                .header("Authorization", TEST_TOKEN))
            .andExpect(status().isNoContent());
    }
    
    @Test
    public void testCheckout() throws Exception {
        String json = "{\"shippingAddress\":\"Test Address\",\"paymentMethod\":\"CREDIT_CARD\"}";
        
        mockMvc.perform(post("/api/carts/checkout")
                .header("Authorization", TEST_TOKEN)
                .contentType("application/json")
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("orderId").exists());
    }
    
    @Test
    public void testCartRecommendations() throws Exception {
        mockMvc.perform(get("/api/carts/recommendations")
                .header("Authorization", TEST_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].productId").exists());
    }
    
    @Test
    public void testCartAnalytics() throws Exception {
        mockMvc.perform(get("/api/carts/analytics")
                .header("Authorization", TEST_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("itemsCount").exists())
            .andExpect(jsonPath("totalValue").exists());
    }
    
    @Test
    public void testCartHistory() throws Exception {
        mockMvc.perform(get("/api/carts/history")
                .header("Authorization", TEST_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].date").exists());
    }
    
    @Test
    public void testCartClear() throws Exception {
        mockMvc.perform(delete("/api/carts")
                .header("Authorization", TEST_TOKEN))
            .andExpect(status().isNoContent());
    }
}
