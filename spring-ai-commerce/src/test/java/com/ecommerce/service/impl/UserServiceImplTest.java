package com.ecommerce.service.impl;

import com.ecommerce.model.User;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @InjectMocks
    private UserServiceImpl userService;
    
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
    public void testCreateUser() {
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        
        User createdUser = userService.createUser(testUser);
        
        assertNotNull(createdUser);
        assertEquals(testUser.getUsername(), createdUser.getUsername());
        assertEquals(testUser.getEmail(), createdUser.getEmail());
    }
    
    @Test
    public void testGetUser() {
        when(userRepository.findById(anyString())).thenReturn(Optional.of(testUser));
        
        User retrievedUser = userService.getUser("123");
        
        assertNotNull(retrievedUser);
        assertEquals(testUser.getId(), retrievedUser.getId());
    }
    
    @Test
    public void testUpdateUser() {
        User updatedUser = new User();
        updatedUser.setId("123");
        updatedUser.setUsername("updateduser");
        
        when(userRepository.findById(anyString())).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(updatedUser);
        
        User result = userService.updateUser("123", updatedUser);
        
        assertNotNull(result);
        assertEquals("updateduser", result.getUsername());
    }
    
    @Test
    public void testDeleteUser() {
        when(userRepository.findById(anyString())).thenReturn(Optional.of(testUser));
        
        userService.deleteUser("123");
        
        verify(userRepository, times(1)).delete(testUser);
    }
    
    @Test
    public void testFindByUsername() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(testUser));
        
        User foundUser = userService.findByUsername("testuser");
        
        assertNotNull(foundUser);
        assertEquals(testUser.getUsername(), foundUser.getUsername());
    }
}
