package com.ecommerce.dto;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
public class UserDTOTest {
    
    private final JacksonTester<UserDTO> json = new JacksonTester<>();
    
    @Test
    public void testSerialization() throws IOException {
        UserDTO userDTO = new UserDTO();
        userDTO.setId("123");
        userDTO.setUsername("testuser");
        userDTO.setEmail("test@example.com");
        userDTO.setFirstName("Test");
        userDTO.setLastName("User");
        userDTO.setPhone("1234567890");
        userDTO.setAddress("123 Test St");
        userDTO.setCity("Test City");
        userDTO.setState("Test State");
        userDTO.setCountry("Test Country");
        userDTO.setPostalCode("12345");
        userDTO.setRole("USER");
        userDTO.setActive(true);
        userDTO.setVerified(true);
        
        JsonContent<UserDTO> result = json.write(userDTO);
        
        assertThat(result).extractingJsonPathStringValue("@.id").isEqualTo("123");
        assertThat(result).extractingJsonPathStringValue("@.username").isEqualTo("testuser");
        assertThat(result).extractingJsonPathStringValue("@.email").isEqualTo("test@example.com");
        assertThat(result).extractingJsonPathStringValue("@.firstName").isEqualTo("Test");
        assertThat(result).extractingJsonPathBooleanValue("@.active").isTrue();
        assertThat(result).extractingJsonPathBooleanValue("@.verified").isTrue();
    }
    
    @Test
    public void testDeserialization() throws IOException {
        String json = "{"id":"123","username":"testuser","email":"test@example.com","firstName":"Test","lastName":"User","active":true,"verified":true}";
        UserDTO userDTO = json.parseObject(json);
        
        assertThat(userDTO).isNotNull();
        assertThat(userDTO.getId()).isEqualTo("123");
        assertThat(userDTO.getUsername()).isEqualTo("testuser");
        assertThat(userDTO.getEmail()).isEqualTo("test@example.com");
        assertThat(userDTO.getFirstName()).isEqualTo("Test");
        assertThat(userDTO.getLastName()).isEqualTo("User");
        assertThat(userDTO.isActive()).isTrue();
        assertThat(userDTO.isVerified()).isTrue();
    }
    
    @Test
    public void testEqualsAndHashCode() {
        UserDTO userDTO1 = new UserDTO();
        userDTO1.setId("123");
        userDTO1.setUsername("testuser");
        
        UserDTO userDTO2 = new UserDTO();
        userDTO2.setId("123");
        userDTO2.setUsername("testuser");
        
        UserDTO userDTO3 = new UserDTO();
        userDTO3.setId("456");
        userDTO3.setUsername("testuser");
        
        assertThat(userDTO1).isEqualTo(userDTO2);
        assertThat(userDTO1).isNotEqualTo(userDTO3);
        assertThat(userDTO1.hashCode()).isEqualTo(userDTO2.hashCode());
    }
    
    @Test
    public void testToString() {
        UserDTO userDTO = new UserDTO();
        userDTO.setId("123");
        userDTO.setUsername("testuser");
        
        String toString = userDTO.toString();
        assertThat(toString).contains("UserDTO{id='123'");
        assertThat(toString).contains("username='testuser'");
    }
}
