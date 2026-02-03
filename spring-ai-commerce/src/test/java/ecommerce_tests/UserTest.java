package ecommerce_tests;

import com.ecommerce.controller.UserController;
import com.ecommerce.service.UserService;
import com.ecommerce.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserTest {
    
    @Mock
    private UserService userService;
    
    @InjectMocks
    private UserController userController;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    void testRegisterUser() {
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password123");
        
        when(userService.registerUser(user)).thenReturn(user);
        
        ResponseEntity<?> response = userController.registerUser(user);
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals(user, response.getBody());
    }
    
    @Test
    void testLoginUser() {
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password123");
        
        when(userService.loginUser(user)).thenReturn(user);
        
        ResponseEntity<?> response = userController.loginUser(user);
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals(user, response.getBody());
    }
    
    @Test
    void testGetUser() {
        String userId = "123";
        User user = new User();
        user.setId(userId);
        
        when(userService.getUser(userId)).thenReturn(user);
        
        ResponseEntity<?> response = userController.getUser(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals(user, response.getBody());
    }
    
    @Test
    void testUpdateUser() {
        String userId = "123";
        User user = new User();
        user.setId(userId);
        user.setUsername("updateduser");
        
        when(userService.updateUser(userId, user)).thenReturn(user);
        
        ResponseEntity<?> response = userController.updateUser(userId, user);
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals(user, response.getBody());
    }
    
    @Test
    void testDeleteUser() {
        String userId = "123";
        
        doNothing().when(userService).deleteUser(userId);
        
        ResponseEntity<?> response = userController.deleteUser(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testSearchUsers() {
        String query = "test";
        
        when(userService.searchUsers(query)).thenReturn(new ArrayList<>());
        
        ResponseEntity<?> response = userController.searchUsers(query);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testGetUserRecommendations() {
        String userId = "123";
        
        when(userService.getUserRecommendations(userId)).thenReturn(new ArrayList<>());
        
        ResponseEntity<?> response = userController.getUserRecommendations(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testGetUserAnalytics() {
        String userId = "123";
        
        when(userService.getUserAnalytics(userId)).thenReturn(new HashMap<>());
        
        ResponseEntity<?> response = userController.getUserAnalytics(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
}
