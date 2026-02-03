package com.ecommerce.model;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
public class UserTest {
    
    private final JacksonTester<User> json = new JacksonTester<>();
    
    @Test
    public void testSerialization() throws IOException {
        User user = new User();
        user.setId("123");
        user.setUsername("testuser");
        user.setPassword("password123");
        user.setEmail("test@example.com");
        user.setFirstName("Test");
        user.setLastName("User");
        user.setPhone("1234567890");
        user.setAddress("123 Test St");
        user.setCity("Test City");
        user.setState("Test State");
        user.setCountry("Test Country");
        user.setPostalCode("12345");
        user.setRole("USER");
        user.setActive(true);
        user.setVerified(true);
        user.setLastLogin(System.currentTimeMillis());
        
        JsonContent<User> result = json.write(user);
        
        assertThat(result).extractingJsonPathStringValue("@.id").isEqualTo("123");
        assertThat(result).extractingJsonPathStringValue("@.username").isEqualTo("testuser");
        assertThat(result).extractingJsonPathStringValue("@.email").isEqualTo("test@example.com");
        assertThat(result).extractingJsonPathStringValue("@.firstName").isEqualTo("Test");
        assertThat(result).extractingJsonPathStringValue("@.lastName").isEqualTo("User");
        assertThat(result).extractingJsonPathBooleanValue("@.active").isTrue();
        assertThat(result).extractingJsonPathBooleanValue("@.verified").isTrue();
    }
    
    @Test
    public void testDeserialization() throws IOException {
        String json = "{"id":"123","username":"testuser","email":"test@example.com","firstName":"Test","lastName":"User","active":true,"verified":true}";
        User user = json.parseObject(json);
        
        assertThat(user).isNotNull();
        assertThat(user.getId()).isEqualTo("123");
        assertThat(user.getUsername()).isEqualTo("testuser");
        assertThat(user.getEmail()).isEqualTo("test@example.com");
        assertThat(user.getFirstName()).isEqualTo("Test");
        assertThat(user.getLastName()).isEqualTo("User");
        assertThat(user.isActive()).isTrue();
        assertThat(user.isVerified()).isTrue();
    }
    
    @Test
    public void testEqualsAndHashCode() {
        User user1 = new User();
        user1.setId("123");
        user1.setUsername("testuser");
        
        User user2 = new User();
        user2.setId("123");
        user2.setUsername("testuser");
        
        User user3 = new User();
        user3.setId("456");
        user3.setUsername("testuser");
        
        assertThat(user1).isEqualTo(user2);
        assertThat(user1).isNotEqualTo(user3);
        assertThat(user1.hashCode()).isEqualTo(user2.hashCode());
    }
    
    @Test
    public void testToString() {
        User user = new User();
        user.setId("123");
        user.setUsername("testuser");
        
        String toString = user.toString();
        assertThat(toString).contains("User{id='123'");
        assertThat(toString).contains("username='testuser'");
    }
}
