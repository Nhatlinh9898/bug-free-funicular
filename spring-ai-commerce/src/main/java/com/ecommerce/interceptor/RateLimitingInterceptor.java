package com.ecommerce.interceptor;

import com.ecommerce.exception.RateLimitExceededException;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class RateLimitingInterceptor implements HandlerInterceptor {
    private static final int MAX_REQUESTS_PER_MINUTE = 100;
    private static final int MAX_REQUESTS_PER_HOUR = 1000;
    
    private final ConcurrentHashMap<String, AtomicInteger> minuteRequestCounts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicInteger> hourRequestCounts = new ConcurrentHashMap<>();
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String clientId = getClientId(request);
        
        // Check minute limit
        AtomicInteger minuteCount = minuteRequestCounts.computeIfAbsent(clientId, k -> new AtomicInteger(0));
        if (minuteCount.incrementAndGet() > MAX_REQUESTS_PER_MINUTE) {
            throw new RateLimitExceededException("Rate limit exceeded. Please wait a minute before making more requests.");
        }
        
        // Check hour limit
        AtomicInteger hourCount = hourRequestCounts.computeIfAbsent(clientId, k -> new AtomicInteger(0));
        if (hourCount.incrementAndGet() > MAX_REQUESTS_PER_HOUR) {
            throw new RateLimitExceededException("Rate limit exceeded. Please wait an hour before making more requests.");
        }
        
        // Set rate limit headers
        response.setHeader("X-RateLimit-Limit", String.valueOf(MAX_REQUESTS_PER_MINUTE));
        response.setHeader("X-RateLimit-Remaining", String.valueOf(MAX_REQUESTS_PER_MINUTE - minuteCount.get()));
        
        return true;
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        String clientId = getClientId(request);
        
        // Reset counters periodically
        minuteRequestCounts.computeIfPresent(clientId, (k, v) -> v.get() > 0 ? new AtomicInteger(v.get() - 1) : null);
        hourRequestCounts.computeIfPresent(clientId, (k, v) -> v.get() > 0 ? new AtomicInteger(v.get() - 1) : null);
    }
    
    private String getClientId(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
