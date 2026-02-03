package ecommerce_tests;

import com.ecommerce.controller.CartController;
import com.ecommerce.service.CartService;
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

public class CartTest {
    
    @Mock
    private CartService cartService;
    
    @InjectMocks
    private CartController cartController;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    void testAddToCart() {
        String userId = "123";
        String productId = "456";
        int quantity = 1;
        
        when(cartService.addToCart(userId, productId, quantity)).thenReturn(new HashMap<>());
        
        ResponseEntity<?> response = cartController.addToCart(userId, productId, quantity);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testUpdateCart() {
        String userId = "123";
        String productId = "456";
        int quantity = 2;
        
        when(cartService.updateCart(userId, productId, quantity)).thenReturn(new HashMap<>());
        
        ResponseEntity<?> response = cartController.updateCart(userId, productId, quantity);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testRemoveFromCart() {
        String userId = "123";
        String productId = "456";
        
        doNothing().when(cartService).removeFromCart(userId, productId);
        
        ResponseEntity<?> response = cartController.removeFromCart(userId, productId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testGetCart() {
        String userId = "123";
        
        when(cartService.getCart(userId)).thenReturn(new HashMap<>());
        
        ResponseEntity<?> response = cartController.getCart(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testCheckout() {
        String userId = "123";
        
        when(cartService.checkout(userId)).thenReturn(new HashMap<>());
        
        ResponseEntity<?> response = cartController.checkout(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testGetCartAnalytics() {
        String userId = "123";
        
        when(cartService.getCartAnalytics(userId)).thenReturn(new HashMap<>());
        
        ResponseEntity<?> response = cartController.getCartAnalytics(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testGetCartStatus() {
        String userId = "123";
        
        when(cartService.getCartStatus(userId)).thenReturn(new HashMap<>());
        
        ResponseEntity<?> response = cartController.getCartStatus(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testOptimizeCart() {
        String userId = "123";
        
        when(cartService.optimizeCart(userId)).thenReturn(new HashMap<>());
        
        ResponseEntity<?> response = cartController.optimizeCart(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
}
