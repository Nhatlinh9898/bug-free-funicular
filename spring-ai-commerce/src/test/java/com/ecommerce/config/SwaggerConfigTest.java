package com.ecommerce.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import springfox.documentation.spring.web.plugins.Docket;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class SwaggerConfigTest {
    
    @Autowired
    private Docket docket;
    
    @Test
    public void testSwaggerConfiguration() {
        assertNotNull(docket);
    }
    
    @Test
    public void testApiInfo() {
        assertNotNull(docket.getApiInfo());
        assertEquals("E-Commerce API", docket.getApiInfo().getTitle());
        assertEquals("1.0", docket.getApiInfo().getVersion());
        assertEquals("API documentation for E-Commerce application", docket.getApiInfo().getDescription());
    }
    
    @Test
    public void testApiDocumentation() {
        assertNotNull(docket.getGroupNames());
        assertTrue(docket.getGroupNames().contains("public-api"));
        assertTrue(docket.getGroupNames().contains("admin-api"));
    }
    
    @Test
    public void testSecuritySchemes() {
        assertNotNull(docket.getSecuritySchemes());
        assertTrue(docket.getSecuritySchemes().stream()
            .anyMatch(scheme -> scheme.getName().equals("JWT")));
    }
    
    @Test
    public void testApiSelectors() {
        assertNotNull(docket.select());
        assertNotNull(docket.select().apis());
        assertNotNull(docket.select().paths());
    }
    
    @Test
    public void testResponseMessages() {
        assertNotNull(docket.getGlobalResponseMessageGet());
        assertNotNull(docket.getGlobalResponseMessagePost());
        assertNotNull(docket.getGlobalResponseMessagePut());
        assertNotNull(docket.getGlobalResponseMessageDelete());
    }
    
    @Test
    public void testTags() {
        assertNotNull(docket.getTags());
        assertTrue(docket.getTags().stream()
            .anyMatch(tag -> tag.getName().equals("User Management")));
        assertTrue(docket.getTags().stream()
            .anyMatch(tag -> tag.getName().equals("Product Management")));
        assertTrue(docket.getTags().stream()
            .anyMatch(tag -> tag.getName().equals("Cart Management")));
        assertTrue(docket.getTags().stream()
            .anyMatch(tag -> tag.getName().equals("Wallet Management")));
        assertTrue(docket.getTags().stream()
            .anyMatch(tag -> tag.getName().equals("Business Management")));
    }
}
