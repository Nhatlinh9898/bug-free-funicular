package com.embc.blockchain.core.event.filter.impl;

import com.embc.blockchain.core.dto.SmartContractEventDTO;
import com.embc.blockchain.core.event.filter.SmartContractEventFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class RateLimitFilter implements SmartContractEventFilter {
    
    private final Map<String, RateLimitState> rateLimits = new HashMap<>();
    private final int maxEvents = 100; // Default max events
    private final Duration timeWindow = Duration.ofMinutes(5); // Default 5 minute window
    
    @Override
    public String getFilterId() {
        return "rate_limit";
    }
    
    public void setMaxEvents(int maxEvents) {
        if (maxEvents <= 0) {
            throw new IllegalArgumentException("Max events must be positive");
        }
        this.maxEvents = maxEvents;
    }
    
    public void setTimeWindow(Duration timeWindow) {
        if (timeWindow.isNegative() || timeWindow.isZero()) {
            throw new IllegalArgumentException("Time window must be positive");
        }
        this.timeWindow = timeWindow;
    }
    
    @Override
    public boolean shouldFilter(SmartContractEventDTO event) {
        String address = event.getParameter("address");
        if (address == null) {
            return false; // Don't filter if address is missing
        }
        
        RateLimitState state = rateLimits.computeIfAbsent(
            address,
            k -> new RateLimitState(maxEvents, timeWindow)
        );
        
        return !state.allowEvent();
    }
    
    @Override
    public String getFilterDescription() {
        return "Rate limit filter (max " + maxEvents + " events per " + 
               timeWindow.toMinutes() + " minutes)";
    }
    
    public void clearRateLimits() {
        rateLimits.clear();
    }
    
    private static class RateLimitState {
        private final int maxEvents;
        private final Duration timeWindow;
        private final Map<Instant, Integer> eventCounts = new HashMap<>();
        private int currentCount = 0;
        private Instant lastReset = Instant.now();
        
        public RateLimitState(int maxEvents, Duration timeWindow) {
            this.maxEvents = maxEvents;
            this.timeWindow = timeWindow;
        }
        
        public synchronized boolean allowEvent() {
            Instant now = Instant.now();
            
            // Reset count if time window has passed
            if (now.isAfter(lastReset.plus(timeWindow))) {
                eventCounts.clear();
                currentCount = 0;
                lastReset = now;
            }
            
            // Check if we've reached the limit
            if (currentCount >= maxEvents) {
                return false;
            }
            
            // Update count
            currentCount++;
            eventCounts.put(now, currentCount);
            return true;
        }
    }
}
