package com.ecommerce.dto;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
public class CartDTOTest {
    
    private final JacksonTester<CartDTO> json = new JacksonTester<>();
    
    @Test
    public void testSerialization() throws IOException {
        CartDTO cartDTO = new CartDTO();
        cartDTO.setId("123");
        cartDTO.setUserId("user123");
        cartDTO.setSubtotal(100.0);
        cartDTO.setTax(10.0);
        cartDTO.setShipping(5.0);
        cartDTO.setTotal(115.0);
        cartDTO.setCheckedOut(false);
        
        JsonContent<CartDTO> result = json.write(cartDTO);
        
        assertThat(result).extractingJsonPathStringValue("@.id").isEqualTo("123");
        assertThat(result).extractingJsonPathStringValue("@.userId").isEqualTo("user123");
        assertThat(result).extractingJsonPathDoubleValue("@.subtotal").isEqualTo(100.0);
        assertThat(result).extractingJsonPathDoubleValue("@.tax").isEqualTo(10.0);
        assertThat(result).extractingJsonPathDoubleValue("@.shipping").isEqualTo(5.0);
        assertThat(result).extractingJsonPathDoubleValue("@.total").isEqualTo(115.0);
        assertThat(result).extractingJsonPathBooleanValue("@.checkedOut").isFalse();
    }
    
    @Test
    public void testDeserialization() throws IOException {
        String json = "{"id":"123","userId":"user123","subtotal":100.0,"tax":10.0,"shipping":5.0,"total":115.0,"checkedOut":false}";
        CartDTO cartDTO = json.parseObject(json);
        
        assertThat(cartDTO).isNotNull();
        assertThat(cartDTO.getId()).isEqualTo("123");
        assertThat(cartDTO.getUserId()).isEqualTo("user123");
        assertThat(cartDTO.getSubtotal()).isEqualTo(100.0);
        assertThat(cartDTO.getTax()).isEqualTo(10.0);
        assertThat(cartDTO.getShipping()).isEqualTo(5.0);
        assertThat(cartDTO.getTotal()).isEqualTo(115.0);
        assertThat(cartDTO.isCheckedOut()).isFalse();
    }
    
    @Test
    public void testEqualsAndHashCode() {
        CartDTO cartDTO1 = new CartDTO();
        cartDTO1.setId("123");
        cartDTO1.setUserId("user123");
        
        CartDTO cartDTO2 = new CartDTO();
        cartDTO2.setId("123");
        cartDTO2.setUserId("user123");
        
        CartDTO cartDTO3 = new CartDTO();
        cartDTO3.setId("456");
        cartDTO3.setUserId("user123");
        
        assertThat(cartDTO1).isEqualTo(cartDTO2);
        assertThat(cartDTO1).isNotEqualTo(cartDTO3);
        assertThat(cartDTO1.hashCode()).isEqualTo(cartDTO2.hashCode());
    }
    
    @Test
    public void testToString() {
        CartDTO cartDTO = new CartDTO();
        cartDTO.setId("123");
        cartDTO.setUserId("user123");
        
        String toString = cartDTO.toString();
        assertThat(toString).contains("CartDTO{id='123'");
        assertThat(toString).contains("userId='user123'");
    }
}
