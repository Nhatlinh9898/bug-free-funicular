package com.ecommerce.controller;

import com.ecommerce.model.User;
import com.ecommerce.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {
    
    private MockMvc mockMvc;
    
    @Mock
    private UserService userService;
    
    @InjectMocks
    private UserController userController;
    
    @BeforeEach
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
    }
    
    @Test
    public void testRegisterUser() throws Exception {
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password123");
        
        when(userService.registerUser(user)).thenReturn(user);
        
        mockMvc.perform(post("/api/users/register")
                .contentType("application/json")
                .content("{\"username\":\"testuser\",\"password\":\"password123\"}")
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testLoginUser() throws Exception {
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password123");
        
        when(userService.loginUser(user)).thenReturn(user);
        
        mockMvc.perform(post("/api/users/login")
                .contentType("application/json")
                .content("{\"username\":\"testuser\",\"password\":\"password123\"}")
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testGetUser() throws Exception {
        String userId = "123";
        User user = new User();
        user.setId(userId);
        user.setUsername("testuser");
        
        when(userService.getUser(userId)).thenReturn(user);
        
        mockMvc.perform(get("/api/users/" + userId))
            .andExpect(status().isOk());
    }
    
    @Test
    public void testUpdateUser() throws Exception {
        String userId = "123";
        User user = new User();
        user.setId(userId);
        user.setUsername("updateduser");
        
        when(userService.updateUser(userId, user)).thenReturn(user);
        
        mockMvc.perform(put("/api/users/" + userId)
                .contentType("application/json")
                .content("{\"username\":\"updateduser\"}")
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testDeleteUser() throws Exception {
        String userId = "123";
        
        doNothing().when(userService).deleteUser(userId);
        
        mockMvc.perform(delete("/api/users/" + userId))
            .andExpect(status().isOk());
    }
    
    @Test
    public void testSearchUsers() throws Exception {
        String query = "test";
        
        mockMvc.perform(get("/api/users/search")
                .param("query", query)
            )
            .andExpect(status().isOk());
    }
}
