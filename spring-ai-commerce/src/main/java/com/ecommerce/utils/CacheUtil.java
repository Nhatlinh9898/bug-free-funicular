package com.ecommerce.utils;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

@Component
public class CacheUtil {
    
    private final CacheManager cacheManager;
    
    public CacheUtil(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }
    
    @Cacheable(value = "nodes", key = "#id")
    public Object getNodeFromCache(String id) {
        return cacheManager.getCache("nodes")
                .map(cache -> cache.get(id, Object.class))
                .orElse(null);
    }
    
    @CachePut(value = "nodes", key = "#id")
    public void putNodeInCache(String id, Object node) {
        cacheManager.getCache("nodes")
                .ifPresent(cache -> cache.put(id, node));
    }
    
    @CacheEvict(value = "nodes", key = "#id")
    public void evictNodeFromCache(String id) {
        cacheManager.getCache("nodes")
                .ifPresent(cache -> cache.evict(id));
    }
    
    @Cacheable(value = "metrics", key = "#key.concat(#start).concat(#end)")
    public Object getMetricsFromCache(String key, String start, String end) {
        String cacheKey = key + start + end;
        return cacheManager.getCache("metrics")
                .map(cache -> cache.get(cacheKey, Object.class))
                .orElse(null);
    }
    
    @CachePut(value = "metrics", key = "#key.concat(#start).concat(#end)")
    public void putMetricsInCache(String key, String start, String end, Object metrics) {
        String cacheKey = key + start + end;
        cacheManager.getCache("metrics")
                .ifPresent(cache -> cache.put(cacheKey, metrics));
    }
    
    @CacheEvict(value = "metrics", key = "#key.concat(#start).concat(#end)")
    public void evictMetricsFromCache(String key, String start, String end) {
        String cacheKey = key + start + end;
        cacheManager.getCache("metrics")
                .ifPresent(cache -> cache.evict(cacheKey));
    }
    
    public void evictAllCaches() {
        cacheManager.getCacheNames()
                .forEach(cacheName -> cacheManager.getCache(cacheName)
                        .ifPresent(cache -> cache.clear()));
    }
}
