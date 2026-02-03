package com.ecommerce.model;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
public class CartTest {
    
    private final JacksonTester<Cart> json = new JacksonTester<>();
    
    @Test
    public void testSerialization() throws IOException {
        Cart cart = new Cart();
        cart.setId("123");
        cart.setUserId("user123");
        cart.setSubtotal(100.0);
        cart.setTax(10.0);
        cart.setShipping(5.0);
        cart.setTotal(115.0);
        cart.setCheckedOut(false);
        cart.setCreatedDate(System.currentTimeMillis());
        cart.setLastUpdated(System.currentTimeMillis());
        
        JsonContent<Cart> result = json.write(cart);
        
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
        Cart cart = json.parseObject(json);
        
        assertThat(cart).isNotNull();
        assertThat(cart.getId()).isEqualTo("123");
        assertThat(cart.getUserId()).isEqualTo("user123");
        assertThat(cart.getSubtotal()).isEqualTo(100.0);
        assertThat(cart.getTax()).isEqualTo(10.0);
        assertThat(cart.getShipping()).isEqualTo(5.0);
        assertThat(cart.getTotal()).isEqualTo(115.0);
        assertThat(cart.isCheckedOut()).isFalse();
    }
    
    @Test
    public void testEqualsAndHashCode() {
        Cart cart1 = new Cart();
        cart1.setId("123");
        cart1.setUserId("user123");
        
        Cart cart2 = new Cart();
        cart2.setId("123");
        cart2.setUserId("user123");
        
        Cart cart3 = new Cart();
        cart3.setId("456");
        cart3.setUserId("user123");
        
        assertThat(cart1).isEqualTo(cart2);
        assertThat(cart1).isNotEqualTo(cart3);
        assertThat(cart1.hashCode()).isEqualTo(cart2.hashCode());
    }
    
    @Test
    public void testToString() {
        Cart cart = new Cart();
        cart.setId("123");
        cart.setUserId("user123");
        
        String toString = cart.toString();
        assertThat(toString).contains("Cart{id='123'");
        assertThat(toString).contains("userId='user123'");
    }
}
