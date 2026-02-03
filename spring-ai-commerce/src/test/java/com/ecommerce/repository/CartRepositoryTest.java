package com.ecommerce.repository;

import com.ecommerce.model.Cart;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
public class CartRepositoryTest {
    
    @Autowired
    private CartRepository cartRepository;
    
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
    public void testSaveCart() {
        Cart savedCart = cartRepository.save(testCart);
        
        assertNotNull(savedCart);
        assertNotNull(savedCart.getId());
    }
    
    @Test
    public void testFindById() {
        Cart savedCart = cartRepository.save(testCart);
        Optional<Cart> foundCart = cartRepository.findById(savedCart.getId());
        
        assertTrue(foundCart.isPresent());
        assertEquals(savedCart.getId(), foundCart.get().getId());
    }
    
    @Test
    public void testFindByUserId() {
        Cart savedCart = cartRepository.save(testCart);
        Optional<Cart> foundCart = cartRepository.findByUserId(savedCart.getUserId());
        
        assertTrue(foundCart.isPresent());
        assertEquals(savedCart.getUserId(), foundCart.get().getUserId());
    }
    
    @Test
    public void testDeleteById() {
        Cart savedCart = cartRepository.save(testCart);
        cartRepository.deleteById(savedCart.getId());
        
        Optional<Cart> foundCart = cartRepository.findById(savedCart.getId());
        assertFalse(foundCart.isPresent());
    }
    
    @Test
    public void testUpdateCart() {
        Cart savedCart = cartRepository.save(testCart);
        savedCart.setTotal(200.0);
        Cart updatedCart = cartRepository.save(savedCart);
        
        assertNotNull(updatedCart);
        assertEquals(200.0, updatedCart.getTotal());
    }
    
    @Test
    public void testFindAllByCheckedOutFalse() {
        Cart savedCart = cartRepository.save(testCart);
        List<Cart> carts = cartRepository.findAllByCheckedOutFalse();
        
        assertNotNull(carts);
        assertFalse(carts.isEmpty());
    }
}
