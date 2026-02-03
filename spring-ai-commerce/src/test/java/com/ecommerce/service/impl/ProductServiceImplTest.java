package com.ecommerce.service.impl;

import com.ecommerce.model.Product;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceImplTest {
    
    @Mock
    private ProductRepository productRepository;
    
    @InjectMocks
    private ProductServiceImpl productService;
    
    private Product testProduct;
    
    @BeforeEach
    public void setUp() {
        testProduct = new Product();
        testProduct.setId("123");
        testProduct.setName("Test Product");
        testProduct.setPrice(100.0);
        testProduct.setStock(10);
    }
    
    @Test
    public void testCreateProduct() {
        when(productRepository.findBySku(anyString())).thenReturn(Optional.empty());
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        
        Product createdProduct = productService.createProduct(testProduct);
        
        assertNotNull(createdProduct);
        assertEquals(testProduct.getName(), createdProduct.getName());
        assertEquals(testProduct.getPrice(), createdProduct.getPrice());
    }
    
    @Test
    public void testGetProduct() {
        when(productRepository.findById(anyString())).thenReturn(Optional.of(testProduct));
        
        Product retrievedProduct = productService.getProduct("123");
        
        assertNotNull(retrievedProduct);
        assertEquals(testProduct.getId(), retrievedProduct.getId());
    }
    
    @Test
    public void testGetAllProducts() {
        List<Product> products = new ArrayList<>();
        products.add(testProduct);
        
        when(productRepository.findAll()).thenReturn(products);
        
        List<Product> allProducts = productService.getAllProducts();
        
        assertNotNull(allProducts);
        assertFalse(allProducts.isEmpty());
    }
    
    @Test
    public void testUpdateProduct() {
        Product updatedProduct = new Product();
        updatedProduct.setId("123");
        updatedProduct.setName("Updated Product");
        
        when(productRepository.findById(anyString())).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);
        
        Product result = productService.updateProduct("123", updatedProduct);
        
        assertNotNull(result);
        assertEquals("Updated Product", result.getName());
    }
    
    @Test
    public void testDeleteProduct() {
        when(productRepository.findById(anyString())).thenReturn(Optional.of(testProduct));
        
        productService.deleteProduct("123");
        
        verify(productRepository, times(1)).delete(testProduct);
    }
    
    @Test
    public void testSearchProducts() {
        List<Product> products = new ArrayList<>();
        products.add(testProduct);
        
        when(productRepository.searchProducts(anyString())).thenReturn(products);
        
        List<Product> searchResults = productService.searchProducts("test");
        
        assertNotNull(searchResults);
        assertFalse(searchResults.isEmpty());
    }
}
