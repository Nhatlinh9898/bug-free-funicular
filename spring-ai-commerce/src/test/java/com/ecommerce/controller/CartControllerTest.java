package com.ecommerce.controller;

import com.ecommerce.service.CartService;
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
public class CartControllerTest {
    
    private MockMvc mockMvc;
    
    @Mock
    private CartService cartService;
    
    @InjectMocks
    private CartController cartController;
    
    @BeforeEach
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(cartController).build();
    }
    
    @Test
    public void testAddToCart() throws Exception {
        String userId = "123";
        String productId = "456";
        int quantity = 2;
        
        mockMvc.perform(post("/api/cart")
                .param("productId", productId)
                .param("userId", userId)
                .param("quantity", String.valueOf(quantity))
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testGetCart() throws Exception {
        String userId = "123";
        
        mockMvc.perform(get("/api/cart/" + userId))
            .andExpect(status().isOk());
    }
    
    @Test
    public void testUpdateCart() throws Exception {
        String userId = "123";
        String productId = "456";
        int quantity = 2;
        
        mockMvc.perform(put("/api/cart/" + userId)
                .param("productId", productId)
                .param("quantity", String.valueOf(quantity))
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testRemoveFromCart() throws Exception {
        String userId = "123";
        String productId = "456";
        
        mockMvc.perform(delete("/api/cart/" + userId)
                .param("productId", productId)
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testCheckout() throws Exception {
        String userId = "123";
        String paymentMethod = "credit_card";
        
        mockMvc.perform(post("/api/cart/checkout")
                .param("userId", userId)
                .param("paymentMethod", paymentMethod)
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testGetCartRecommendations() throws Exception {
        String userId = "123";
        
        mockMvc.perform(get("/api/cart/recommendations/" + userId))
            .andExpect(status().isOk());
    }
    
    @Test
    public void testGetCartAnalytics() throws Exception {
        String userId = "123";
        
        mockMvc.perform(get("/api/cart/analytics/" + userId))
            .andExpect(status().isOk());
    }
}
