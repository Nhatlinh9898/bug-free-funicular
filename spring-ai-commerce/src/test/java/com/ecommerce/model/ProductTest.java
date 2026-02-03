package com.ecommerce.model;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
public class ProductTest {
    
    private final JacksonTester<Product> json = new JacksonTester<>();
    
    @Test
    public void testSerialization() throws IOException {
        Product product = new Product();
        product.setId("123");
        product.setName("Test Product");
        product.setDescription("Test description");
        product.setPrice(100.0);
        product.setStock(10);
        product.setCategory("Electronics");
        product.setBrand("Test Brand");
        product.setSku("SKU123");
        product.setWeight(1.5);
        product.setDimensions("10x10x10");
        product.setActive(true);
        product.setCreatedDate(System.currentTimeMillis());
        
        JsonContent<Product> result = json.write(product);
        
        assertThat(result).extractingJsonPathStringValue("@.id").isEqualTo("123");
        assertThat(result).extractingJsonPathStringValue("@.name").isEqualTo("Test Product");
        assertThat(result).extractingJsonPathDoubleValue("@.price").isEqualTo(100.0);
        assertThat(result).extractingJsonPathNumberValue("@.stock").isEqualTo(10);
        assertThat(result).extractingJsonPathBooleanValue("@.active").isTrue();
    }
    
    @Test
    public void testDeserialization() throws IOException {
        String json = "{"id":"123","name":"Test Product","price":100.0,"stock":10,"category":"Electronics","active":true}";
        Product product = json.parseObject(json);
        
        assertThat(product).isNotNull();
        assertThat(product.getId()).isEqualTo("123");
        assertThat(product.getName()).isEqualTo("Test Product");
        assertThat(product.getPrice()).isEqualTo(100.0);
        assertThat(product.getStock()).isEqualTo(10);
        assertThat(product.getCategory()).isEqualTo("Electronics");
        assertThat(product.isActive()).isTrue();
    }
    
    @Test
    public void testEqualsAndHashCode() {
        Product product1 = new Product();
        product1.setId("123");
        product1.setSku("SKU123");
        
        Product product2 = new Product();
        product2.setId("123");
        product2.setSku("SKU123");
        
        Product product3 = new Product();
        product3.setId("456");
        product3.setSku("SKU123");
        
        assertThat(product1).isEqualTo(product2);
        assertThat(product1).isNotEqualTo(product3);
        assertThat(product1.hashCode()).isEqualTo(product2.hashCode());
    }
    
    @Test
    public void testToString() {
        Product product = new Product();
        product.setId("123");
        product.setName("Test Product");
        
        String toString = product.toString();
        assertThat(toString).contains("Product{id='123'");
        assertThat(toString).contains("name='Test Product'");
    }
}
