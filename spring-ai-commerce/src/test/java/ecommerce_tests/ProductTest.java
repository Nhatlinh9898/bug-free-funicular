package ecommerce_tests;

import com.ecommerce.controller.ProductController;
import com.ecommerce.service.ProductService;
import com.ecommerce.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ProductTest {
    
    @Mock
    private ProductService productService;
    
    @InjectMocks
    private ProductController productController;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    void testCreateProduct() {
        Product product = new Product();
        product.setName("Test Product");
        product.setPrice(100.0);
        
        when(productService.createProduct(product)).thenReturn(product);
        
        ResponseEntity<?> response = productController.createProduct(product);
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals(product, response.getBody());
    }
    
    @Test
    void testGetProduct() {
        String productId = "123";
        Product product = new Product();
        product.setId(productId);
        
        when(productService.getProduct(productId)).thenReturn(product);
        
        ResponseEntity<?> response = productController.getProduct(productId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals(product, response.getBody());
    }
    
    @Test
    void testUpdateProduct() {
        String productId = "123";
        Product product = new Product();
        product.setId(productId);
        product.setName("Updated Product");
        
        when(productService.updateProduct(productId, product)).thenReturn(product);
        
        ResponseEntity<?> response = productController.updateProduct(productId, product);
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals(product, response.getBody());
    }
    
    @Test
    void testDeleteProduct() {
        String productId = "123";
        
        doNothing().when(productService).deleteProduct(productId);
        
        ResponseEntity<?> response = productController.deleteProduct(productId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testSearchProducts() {
        String query = "test";
        
        when(productService.searchProducts(query)).thenReturn(new ArrayList<>());
        
        ResponseEntity<?> response = productController.searchProducts(query);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testGetProductRecommendations() {
        String userId = "123";
        
        when(productService.getProductRecommendations(userId)).thenReturn(new ArrayList<>());
        
        ResponseEntity<?> response = productController.getProductRecommendations(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testGetProductAnalytics() {
        String productId = "123";
        
        when(productService.getProductAnalytics(productId)).thenReturn(new HashMap<>());
        
        ResponseEntity<?> response = productController.getProductAnalytics(productId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
}
