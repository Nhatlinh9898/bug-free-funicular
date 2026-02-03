package com.ecommerce.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class CacheConfigTest {
    
    @Autowired
    private CacheManager cacheManager;
    
    @Test
    public void testCacheManager() {
        assertNotNull(cacheManager);
    }
    
    @Test
    public void testUserCache() {
        assertTrue(cacheManager.getCacheNames().contains("userCache"));
        assertNotNull(cacheManager.getCache("userCache"));
    }
    
    @Test
    public void testProductCache() {
        assertTrue(cacheManager.getCacheNames().contains("productCache"));
        assertNotNull(cacheManager.getCache("productCache"));
    }
    
    @Test
    public void testCartCache() {
        assertTrue(cacheManager.getCacheNames().contains("cartCache"));
        assertNotNull(cacheManager.getCache("cartCache"));
    }
    
    @Test
    public void testWalletCache() {
        assertTrue(cacheManager.getCacheNames().contains("walletCache"));
        assertNotNull(cacheManager.getCache("walletCache"));
    }
    
    @Test
    public void testBusinessCache() {
        assertTrue(cacheManager.getCacheNames().contains("businessCache"));
        assertNotNull(cacheManager.getCache("businessCache"));
    }
    
    @Test
    public void testCacheEviction() {
        var cache = cacheManager.getCache("userCache");
        cache.put("testKey", "testValue");
        assertTrue(cache.get("testKey").isPresent());
        cache.evict("testKey");
        assertFalse(cache.get("testKey").isPresent());
    }
    
    @Test
    public void testCacheExpiration() {
        var cache = cacheManager.getCache("productCache");
        cache.put("testKey", "testValue");
        assertTrue(cache.get("testKey").isPresent());
        // Wait for cache to expire
        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        assertFalse(cache.get("testKey").isPresent());
    }
}
