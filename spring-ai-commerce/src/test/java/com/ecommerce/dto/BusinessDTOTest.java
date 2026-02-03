package com.ecommerce.dto;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
public class BusinessDTOTest {
    
    private final JacksonTester<BusinessDTO> json = new JacksonTester<>();
    
    @Test
    public void testSerialization() throws IOException {
        BusinessDTO businessDTO = new BusinessDTO();
        businessDTO.setId("123");
        businessDTO.setName("Test Business");
        businessDTO.setCategory("Retail");
        businessDTO.setDescription("Test description");
        businessDTO.setRevenue(10000.0);
        businessDTO.setExpenses(5000.0);
        businessDTO.setProfit(5000.0);
        businessDTO.setActive(true);
        
        JsonContent<BusinessDTO> result = json.write(businessDTO);
        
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
        BusinessDTO businessDTO = json.parseObject(json);
        
        assertThat(businessDTO).isNotNull();
        assertThat(businessDTO.getId()).isEqualTo("123");
        assertThat(businessDTO.getName()).isEqualTo("Test Business");
        assertThat(businessDTO.getRevenue()).isEqualTo(10000.0);
        assertThat(businessDTO.getExpenses()).isEqualTo(5000.0);
        assertThat(businessDTO.getProfit()).isEqualTo(5000.0);
        assertThat(businessDTO.isActive()).isTrue();
    }
    
    @Test
    public void testEqualsAndHashCode() {
        BusinessDTO businessDTO1 = new BusinessDTO();
        businessDTO1.setId("123");
        businessDTO1.setName("Test Business");
        
        BusinessDTO businessDTO2 = new BusinessDTO();
        businessDTO2.setId("123");
        businessDTO2.setName("Test Business");
        
        BusinessDTO businessDTO3 = new BusinessDTO();
        businessDTO3.setId("456");
        businessDTO3.setName("Test Business");
        
        assertThat(businessDTO1).isEqualTo(businessDTO2);
        assertThat(businessDTO1).isNotEqualTo(businessDTO3);
        assertThat(businessDTO1.hashCode()).isEqualTo(businessDTO2.hashCode());
    }
    
    @Test
    public void testToString() {
        BusinessDTO businessDTO = new BusinessDTO();
        businessDTO.setId("123");
        businessDTO.setName("Test Business");
        
        String toString = businessDTO.toString();
        assertThat(toString).contains("BusinessDTO{id='123'");
        assertThat(toString).contains("name='Test Business'");
    }
}
