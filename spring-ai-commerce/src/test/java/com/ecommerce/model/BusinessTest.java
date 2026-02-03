package com.ecommerce.model;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
public class BusinessTest {
    
    private final JacksonTester<Business> json = new JacksonTester<>();
    
    @Test
    public void testSerialization() throws IOException {
        Business business = new Business();
        business.setId("123");
        business.setName("Test Business");
        business.setCategory("Retail");
        business.setDescription("Test description");
        business.setRevenue(10000.0);
        business.setExpenses(5000.0);
        business.setProfit(5000.0);
        business.setActive(true);
        business.setCreatedDate(System.currentTimeMillis());
        
        JsonContent<Business> result = json.write(business);
        
        assertThat(result).extractingJsonPathStringValue("@.id").isEqualTo("123");
        assertThat(result).extractingJsonPathStringValue("@.name").isEqualTo("Test Business");
        assertThat(result).extractingJsonPathDoubleValue("@.revenue").isEqualTo(10000.0);
        assertThat(result).extractingJsonPathDoubleValue("@.expenses").isEqualTo(5000.0);
        assertThat(result).extractingJsonPathDoubleValue("@.profit").isEqualTo(5000.0);
        assertThat(result).extractingJsonPathBooleanValue("@.active").isTrue();
    }
    
    @Test
    public void testDeserialization() throws IOException {
        String json = "{"id":"123","name":"Test Business","revenue":10000.0,"expenses":5000.0,"profit":5000.0,"active":true}";
        Business business = json.parseObject(json);
        
        assertThat(business).isNotNull();
        assertThat(business.getId()).isEqualTo("123");
        assertThat(business.getName()).isEqualTo("Test Business");
        assertThat(business.getRevenue()).isEqualTo(10000.0);
        assertThat(business.getExpenses()).isEqualTo(5000.0);
        assertThat(business.getProfit()).isEqualTo(5000.0);
        assertThat(business.isActive()).isTrue();
    }
    
    @Test
    public void testEqualsAndHashCode() {
        Business business1 = new Business();
        business1.setId("123");
        business1.setName("Test Business");
        
        Business business2 = new Business();
        business2.setId("123");
        business2.setName("Test Business");
        
        Business business3 = new Business();
        business3.setId("456");
        business3.setName("Test Business");
        
        assertThat(business1).isEqualTo(business2);
        assertThat(business1).isNotEqualTo(business3);
        assertThat(business1.hashCode()).isEqualTo(business2.hashCode());
    }
    
    @Test
    public void testToString() {
        Business business = new Business();
        business.setId("123");
        business.setName("Test Business");
        
        String toString = business.toString();
        assertThat(toString).contains("Business{id='123'");
        assertThat(toString).contains("name='Test Business'");
    }
}
