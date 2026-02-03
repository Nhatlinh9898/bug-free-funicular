package com.ecommerce.repository;

import com.ecommerce.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
public class ProductRepositoryTest {
    
    @Autowired
    private ProductRepository productRepository;
    
    private Product testProduct;
    
    @BeforeEach
    public void setUp() {
        testProduct = new Product();
        testProduct.setId("123");
        testProduct.setName("Test Product");
        testProduct.setPrice(100.0);
        testProduct.setStock(10);
        testProduct.setCategory("Electronics");
    }
    
    @Test
    public void testSaveProduct() {
        Product savedProduct = productRepository.save(testProduct);
        
        assertNotNull(savedProduct);
        assertNotNull(savedProduct.getId());
    }
    
    @Test
    public void testFindById() {
        Product savedProduct = productRepository.save(testProduct);
        Optional<Product> foundProduct = productRepository.findById(savedProduct.getId());
        
        assertTrue(foundProduct.isPresent());
        assertEquals(savedProduct.getId(), foundProduct.get().getId());
    }
    
    @Test
    public void testFindBySku() {
        Product savedProduct = productRepository.save(testProduct);
        Optional<Product> foundProduct = productRepository.findBySku(savedProduct.getSku());
        
        assertTrue(foundProduct.isPresent());
        assertEquals(savedProduct.getSku(), foundProduct.get().getSku());
    }
    
    @Test
    public void testFindByCategory() {
        Product savedProduct = productRepository.save(testProduct);
        List<Product> products = productRepository.findByCategory(savedProduct.getCategory());
        
        assertNotNull(products);
        assertFalse(products.isEmpty());
    }
    
    @Test
    public void testSearchProducts() {
        Product savedProduct = productRepository.save(testProduct);
        List<Product> results = productRepository.searchProducts("Test");
        
        assertNotNull(results);
        assertFalse(results.isEmpty());
    }
    
    @Test
    public void testDeleteById() {
        Product savedProduct = productRepository.save(testProduct);
        productRepository.deleteById(savedProduct.getId());
        
        Optional<Product> foundProduct = productRepository.findById(savedProduct.getId());
        assertFalse(foundProduct.isPresent());
    }
    
    @Test
    public void testUpdateProduct() {
        Product savedProduct = productRepository.save(testProduct);
        savedProduct.setPrice(150.0);
        Product updatedProduct = productRepository.save(savedProduct);
        
        assertNotNull(updatedProduct);
        assertEquals(150.0, updatedProduct.getPrice());
    }
}
