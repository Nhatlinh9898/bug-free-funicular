package com.ecommerce.dto;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
public class ProductDTOTest {
    
    private final JacksonTester<ProductDTO> json = new JacksonTester<>();
    
    @Test
    public void testSerialization() throws IOException {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setId("123");
        productDTO.setName("Test Product");
        productDTO.setDescription("Test description");
        productDTO.setPrice(100.0);
        productDTO.setStock(10);
        productDTO.setCategory("Electronics");
        productDTO.setBrand("Test Brand");
        productDTO.setSku("SKU123");
        productDTO.setWeight(1.5);
        productDTO.setDimensions("10x10x10");
        productDTO.setActive(true);
        
        JsonContent<ProductDTO> result = json.write(productDTO);
        
        assertThat(result).extractingJsonPathStringValue("@.id").isEqualTo("123");
        assertThat(result).extractingJsonPathStringValue("@.name").isEqualTo("Test Product");
        assertThat(result).extractingJsonPathDoubleValue("@.price").isEqualTo(100.0);
        assertThat(result).extractingJsonPathNumberValue("@.stock").isEqualTo(10);
        assertThat(result).extractingJsonPathBooleanValue("@.active").isTrue();
    }
    
    @Test
    public void testDeserialization() throws IOException {
        String json = "{"id":"123","name":"Test Product","price":100.0,"stock":10,"category":"Electronics","active":true}";
        ProductDTO productDTO = json.parseObject(json);
        
        assertThat(productDTO).isNotNull();
        assertThat(productDTO.getId()).isEqualTo("123");
        assertThat(productDTO.getName()).isEqualTo("Test Product");
        assertThat(productDTO.getPrice()).isEqualTo(100.0);
        assertThat(productDTO.getStock()).isEqualTo(10);
        assertThat(productDTO.getCategory()).isEqualTo("Electronics");
        assertThat(productDTO.isActive()).isTrue();
    }
    
    @Test
    public void testEqualsAndHashCode() {
        ProductDTO productDTO1 = new ProductDTO();
        productDTO1.setId("123");
        productDTO1.setSku("SKU123");
        
        ProductDTO productDTO2 = new ProductDTO();
        productDTO2.setId("123");
        productDTO2.setSku("SKU123");
        
        ProductDTO productDTO3 = new ProductDTO();
        productDTO3.setId("456");
        productDTO3.setSku("SKU123");
        
        assertThat(productDTO1).isEqualTo(productDTO2);
        assertThat(productDTO1).isNotEqualTo(productDTO3);
        assertThat(productDTO1.hashCode()).isEqualTo(productDTO2.hashCode());
    }
    
    @Test
    public void testToString() {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setId("123");
        productDTO.setName("Test Product");
        
        String toString = productDTO.toString();
        assertThat(toString).contains("ProductDTO{id='123'");
        assertThat(toString).contains("name='Test Product'");
    }
}
