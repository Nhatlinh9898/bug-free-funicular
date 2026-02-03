package com.ecommerce.service.impl;

import com.ecommerce.model.Cart;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.service.CartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CartServiceImplTest {
    
    @Mock
    private CartRepository cartRepository;
    
    @InjectMocks
    private CartServiceImpl cartService;
    
    private Cart testCart;
    
    @BeforeEach
    public void setUp() {
        testCart = new Cart();
        testCart.setId("123");
        testCart.setUserId("user123");
        testCart.setSubtotal(100.0);
        testCart.setTax(10.0);
        testCart.setShipping(5.0);
        testCart.setTotal(115.0);
    }
    
    @Test
    public void testCreateCart() {
        when(cartRepository.findByUserId(anyString())).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);
        
        Cart createdCart = cartService.createCart(testCart);
        
        assertNotNull(createdCart);
        assertEquals(testCart.getUserId(), createdCart.getUserId());
        assertEquals(testCart.getTotal(), createdCart.getTotal());
    }
    
    @Test
    public void testGetCart() {
        when(cartRepository.findById(anyString())).thenReturn(Optional.of(testCart));
        
        Cart retrievedCart = cartService.getCart("123");
        
        assertNotNull(retrievedCart);
        assertEquals(testCart.getId(), retrievedCart.getId());
    }
    
    @Test
    public void testGetUserCart() {
        when(cartRepository.findByUserId(anyString())).thenReturn(Optional.of(testCart));
        
        Cart userCart = cartService.getUserCart("user123");
        
        assertNotNull(userCart);
        assertEquals(testCart.getUserId(), userCart.getUserId());
    }
    
    @Test
    public void testAddItemToCart() {
        when(cartRepository.findByUserId(anyString())).thenReturn(Optional.of(testCart));
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);
        
        Cart updatedCart = cartService.addItemToCart("123", "item123", 2);
        
        assertNotNull(updatedCart);
    }
    
    @Test
    public void testUpdateItemQuantity() {
        when(cartRepository.findById(anyString())).thenReturn(Optional.of(testCart));
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);
        
        Cart updatedCart = cartService.updateItemQuantity("123", "item123", 3);
        
        assertNotNull(updatedCart);
    }
    
    @Test
    public void testRemoveItem() {
        when(cartRepository.findById(anyString())).thenReturn(Optional.of(testCart));
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);
        
        Cart updatedCart = cartService.removeItem("123", "item123");
        
        assertNotNull(updatedCart);
    }
    
    @Test
    public void testCheckout() {
        when(cartRepository.findById(anyString())).thenReturn(Optional.of(testCart));
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);
        
        Cart checkedOutCart = cartService.checkout("123");
        
        assertNotNull(checkedOutCart);
        assertTrue(checkedOutCart.isCheckedOut());
    }
}
