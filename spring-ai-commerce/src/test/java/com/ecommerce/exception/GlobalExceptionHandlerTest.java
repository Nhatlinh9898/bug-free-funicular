package com.ecommerce.exception;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
public class GlobalExceptionHandlerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    public void testHandleResourceNotFoundException() throws Exception {
        mockMvc.perform(get("/api/non-existent-endpoint"))
            .andExpect(status().isNotFound());
    }
    
    @Test
    public void testHandleBadRequestException() throws Exception {
        mockMvc.perform(get("/api/invalid-parameter?param=invalid"))
            .andExpect(status().isBadRequest());
    }
    
    @Test
    public void testHandleUnauthorizedException() throws Exception {
        mockMvc.perform(get("/api/secure/endpoint"))
            .andExpect(status().isUnauthorized());
    }
    
    @Test
    public void testHandleForbiddenException() throws Exception {
        mockMvc.perform(get("/api/admin/endpoint"))
            .andExpect(status().isForbidden());
    }
    
    @Test
    public void testHandleMethodNotAllowedException() throws Exception {
        mockMvc.perform(get("/api/only-post-endpoint"))
            .andExpect(status().isMethodNotAllowed());
    }
    
    @Test
    public void testHandleInternalServerError() throws Exception {
        mockMvc.perform(get("/api/error-endpoint"))
            .andExpect(status().isInternalServerError());
    }
    
    @Test
    public void testHandleValidationException() throws Exception {
        mockMvc.perform(get("/api/validate?param=invalid"))
            .andExpect(status().isBadRequest());
    }
    
    @Test
    public void testHandleAuthenticationException() throws Exception {
        mockMvc.perform(get("/api/auth/endpoint"))
            .andExpect(status().isUnauthorized());
    }
    
    @Test
    public void testHandleTimeoutException() throws Exception {
        mockMvc.perform(get("/api/timeout-endpoint"))
            .andExpect(status().isGatewayTimeout());
    }
    
    @Test
    public void testHandleConflictException() throws Exception {
        mockMvc.perform(get("/api/conflict-endpoint"))
            .andExpect(status().isConflict());
    }
    
    @Test
    public void testHandleNotAcceptableException() throws Exception {
        mockMvc.perform(get("/api/not-acceptable-endpoint"))
            .andExpect(status().isNotAcceptable());
    }
    
    @Test
    public void testHandleUnsupportedMediaTypeException() throws Exception {
        mockMvc.perform(get("/api/unsupported-media-endpoint"))
            .andExpect(status().isUnsupportedMediaType());
    }
}
