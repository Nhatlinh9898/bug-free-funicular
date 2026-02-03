package com.ecommerce.repository;

import com.ecommerce.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
public class UserRepositoryTest {
    
    @Autowired
    private UserRepository userRepository;
    
    private User testUser;
    
    @BeforeEach
    public void setUp() {
        testUser = new User();
        testUser.setId("123");
        testUser.setUsername("testuser");
        testUser.setPassword("password123");
        testUser.setEmail("test@example.com");
    }
    
    @Test
    public void testSaveUser() {
        User savedUser = userRepository.save(testUser);
        
        assertNotNull(savedUser);
        assertNotNull(savedUser.getId());
    }
    
    @Test
    public void testFindById() {
        User savedUser = userRepository.save(testUser);
        Optional<User> foundUser = userRepository.findById(savedUser.getId());
        
        assertTrue(foundUser.isPresent());
        assertEquals(savedUser.getId(), foundUser.get().getId());
    }
    
    @Test
    public void testFindByUsername() {
        User savedUser = userRepository.save(testUser);
        Optional<User> foundUser = userRepository.findByUsername(savedUser.getUsername());
        
        assertTrue(foundUser.isPresent());
        assertEquals(savedUser.getUsername(), foundUser.get().getUsername());
    }
    
    @Test
    public void testFindByEmail() {
        User savedUser = userRepository.save(testUser);
        Optional<User> foundUser = userRepository.findByEmail(savedUser.getEmail());
        
        assertTrue(foundUser.isPresent());
        assertEquals(savedUser.getEmail(), foundUser.get().getEmail());
    }
    
    @Test
    public void testDeleteById() {
        User savedUser = userRepository.save(testUser);
        userRepository.deleteById(savedUser.getId());
        
        Optional<User> foundUser = userRepository.findById(savedUser.getId());
        assertFalse(foundUser.isPresent());
    }
    
    @Test
    public void testUpdateUser() {
        User savedUser = userRepository.save(testUser);
        savedUser.setUsername("updateduser");
        User updatedUser = userRepository.save(savedUser);
        
        assertNotNull(updatedUser);
        assertEquals("updateduser", updatedUser.getUsername());
    }
}
