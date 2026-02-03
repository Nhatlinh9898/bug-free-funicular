package com.ecommerce.controller;

import com.ecommerce.model.Product;
import com.ecommerce.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class ProductControllerTest {
    
    private MockMvc mockMvc;
    
    @Mock
    private ProductService productService;
    
    @InjectMocks
    private ProductController productController;
    
    @BeforeEach
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(productController).build();
    }
    
    @Test
    public void testCreateProduct() throws Exception {
        Product product = new Product();
        product.setName("Test Product");
        product.setPrice(100.0);
        
        when(productService.createProduct(product)).thenReturn(product);
        
        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Test Product\",\"price\":100.0}")
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testGetProduct() throws Exception {
        String productId = "123";
        Product product = new Product();
        product.setId(productId);
        product.setName("Test Product");
        
        when(productService.getProduct(productId)).thenReturn(product);
        
        mockMvc.perform(get("/api/products/" + productId))
            .andExpect(status().isOk());
    }
    
    @Test
    public void testSearchProducts() throws Exception {
        String query = "test";
        
        mockMvc.perform(get("/api/products/search")
                .param("query", query)
                .param("page", "0")
                .param("size", "10")
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testUploadProductImage() throws Exception {
        String productId = "123";
        MockMultipartFile image = new MockMultipartFile("image", "test.jpg", "image/jpeg", new byte[0]);
        
        mockMvc.perform(multipart("/api/products/upload-image/" + productId)
                .file(image)
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testGetRecommendations() throws Exception {
        String userId = "123";
        
        mockMvc.perform(post("/api/products/recommendations")
                .param("userId", userId)
                .param("count", "5")
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testGetProductAnalytics() throws Exception {
        String productId = "123";
        
        mockMvc.perform(post("/api/products/analytics")
                .param("productId", productId)
            )
            .andExpect(status().isOk());
    }
}
