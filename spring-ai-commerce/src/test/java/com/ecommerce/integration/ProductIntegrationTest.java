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
public class ProductIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    private static final String TEST_NAME = "Test Product";
    private static final double TEST_PRICE = 100.0;
    
    @Test
    public void testProductCreation() throws Exception {
        String json = "{\"name\":\"" + TEST_NAME + "\",\"price\":" + TEST_PRICE + "}";
        
        mockMvc.perform(post("/api/products")
                .contentType("application/json")
                .content(json))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("name").value(TEST_NAME))
            .andExpect(jsonPath("price").value(TEST_PRICE));
    }
    
    @Test
    public void testProductRetrieval() throws Exception {
        mockMvc.perform(get("/api/products/123"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("name").value(TEST_NAME));
    }
    
    @Test
    public void testProductUpdate() throws Exception {
        String json = "{\"price\":200.0}";
        
        mockMvc.perform(put("/api/products/123")
                .contentType("application/json")
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("price").value(200.0));
    }
    
    @Test
    public void testProductDeletion() throws Exception {
        mockMvc.perform(delete("/api/products/123"))
            .andExpect(status().isNoContent());
    }
    
    @Test
    public void testProductSearch() throws Exception {
        mockMvc.perform(get("/api/products/search?query=" + TEST_NAME))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].name").value(TEST_NAME));
    }
    
    @Test
    public void testProductImageUpload() throws Exception {
        mockMvc.perform(multipart("/api/products/123/images")
                .file("image", "test-image.jpg".getBytes()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("imageUrl").exists());
    }
    
    @Test
    public void testProductRecommendations() throws Exception {
        mockMvc.perform(get("/api/products/123/recommendations"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].name").exists());
    }
    
    @Test
    public void testProductAnalytics() throws Exception {
        mockMvc.perform(get("/api/products/123/analytics"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("salesCount").exists())
            .andExpect(jsonPath("revenue").exists());
    }
    
    @Test
    public void testProductCategory() throws Exception {
        mockMvc.perform(get("/api/products/categories/Electronics"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].category").value("Electronics"));
    }
    
    @Test
    public void testProductPriceRange() throws Exception {
        mockMvc.perform(get("/api/products/price?min=50&max=150"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("[0].price").exists());
    }
}
