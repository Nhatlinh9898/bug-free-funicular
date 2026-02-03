package com.ecommerce.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class ApplicationConfigTest {
    
    @Autowired
    private ApplicationContext context;
    
    @Test
    public void testApplicationContext() {
        assertNotNull(context);
    }
    
    @Test
    public void testBeanDefinitions() {
        assertTrue(context.containsBean("userService"));
        assertTrue(context.containsBean("productService"));
        assertTrue(context.containsBean("cartService"));
        assertTrue(context.containsBean("walletService"));
        assertTrue(context.containsBean("businessService"));
    }
    
    @Test
    public void testProfileConfiguration() {
        assertTrue(context.getEnvironment().acceptsProfiles("test"));
    }
    
    @Test
    public void testPropertyConfiguration() {
        assertNotNull(context.getEnvironment().getProperty("spring.datasource.url"));
        assertNotNull(context.getEnvironment().getProperty("spring.datasource.username"));
        assertNotNull(context.getEnvironment().getProperty("spring.datasource.password"));
        assertNotNull(context.getEnvironment().getProperty("spring.jpa.hibernate.ddl-auto"));
    }
    
    @Test
    public void testCacheConfiguration() {
        assertNotNull(context.getBean("cacheManager"));
    }
    
    @Test
    public void testSecurityConfiguration() {
        assertNotNull(context.getBean("authenticationManager"));
        assertNotNull(context.getBean("jwtTokenProvider"));
    }
    
    @Test
    public void testAIConfiguration() {
        assertNotNull(context.getBean("recommendationAI"));
        assertNotNull(context.getBean("fraudDetectionAI"));
        assertNotNull(context.getBean("logisticsAI"));
        assertNotNull(context.getBean("chatbotAI"));
    }
    
    @Test
    public void testDatabaseConfiguration() {
        assertNotNull(context.getBean("dataSource"));
        assertNotNull(context.getBean("entityManagerFactory"));
        assertNotNull(context.getBean("transactionManager"));
    }
}
