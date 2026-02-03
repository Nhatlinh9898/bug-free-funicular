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
public class TimeWindowFilter implements SmartContractEventFilter {
    
    private final Map<String, Instant> lastEventTimestamps = new HashMap<>();
    private final Duration minTimeWindow = Duration.ofMinutes(1); // Default 1 minute window
    
    @Override
    public String getFilterId() {
        return "time_window";
    }
    
    public void setMinTimeWindow(Duration minTimeWindow) {
        if (minTimeWindow.isNegative() || minTimeWindow.isZero()) {
            throw new IllegalArgumentException("Time window must be positive");
        }
        this.minTimeWindow = minTimeWindow;
    }
    
    @Override
    public boolean shouldFilter(SmartContractEventDTO event) {
        String fromAddress = event.getParameter("fromAddress");
        String toAddress = event.getParameter("toAddress");
        String eventId = event.getParameter("eventId");
        
        if (fromAddress == null || toAddress == null || eventId == null) {
            return false; // Don't filter if required parameters are missing
        }
        
        String key = fromAddress + toAddress + eventId;
        Instant lastTimestamp = lastEventTimestamps.get(key);
        Instant currentTimestamp = event.getCreationDate();
        
        if (lastTimestamp != null && 
            currentTimestamp != null &&
            currentTimestamp.isBefore(lastTimestamp.plus(minTimeWindow))) {
            return true; // Event is within time window
        }
        
        // Update last timestamp
        if (currentTimestamp != null) {
            lastEventTimestamps.put(key, currentTimestamp);
        }
        
        return false;
    }
    
    @Override
    public String getFilterDescription() {
        return "Time window filter (minimum interval: " + 
               minTimeWindow.toMinutes() + " minutes)";
    }
    
    public void clearHistory() {
        lastEventTimestamps.clear();
    }
}
