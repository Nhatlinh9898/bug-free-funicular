package com.embc.blockchain.core.monitoring;

import com.embc.blockchain.core.event.filter.SmartContractEventFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class EventFilterMonitoringService {
    
    private final Map<String, EventFilterMetrics> metricsMap = 
        new ConcurrentHashMap<>();
    
    public void recordFilter(SmartContractEventFilter filter, 
                           boolean filtered, 
                           long processingTimeNs) {
        String filterId = filter.getFilterId();
        
        metricsMap.computeIfAbsent(
            filterId,
            id -> new EventFilterMetrics(
                filterId,
                filter.getClass().getSimpleName(),
                filter.getFilterDescription()
            )
        ).recordEvent(filtered, processingTimeNs);
    }
    
    public EventFilterMetrics getMetrics(String filterId) {
        return metricsMap.get(filterId);
    }
    
    public Map<String, EventFilterMetrics> getAllMetrics() {
        return new HashMap<>(metricsMap);
    }
    
    public void resetMetrics(String filterId) {
        metricsMap.get(filterId).reset();
    }
    
    public void resetAllMetrics() {
        metricsMap.values().forEach(EventFilterMetrics::reset);
    }
    
    public double getOverallFilterRate() {
        long totalProcessed = 0;
        long totalFiltered = 0;
        
        for (EventFilterMetrics metrics : metricsMap.values()) {
            totalProcessed += metrics.getEventsProcessed();
            totalFiltered += metrics.getEventsFiltered();
        }
        
        return totalProcessed > 0 
            ? ((double) totalFiltered / totalProcessed) * 100 
            : 0;
    }
    
    public double getOverallPassRate() {
        long totalProcessed = 0;
        long totalPassed = 0;
        
        for (EventFilterMetrics metrics : metricsMap.values()) {
            totalProcessed += metrics.getEventsProcessed();
            totalPassed += metrics.getEventsPassed();
        }
        
        return totalProcessed > 0 
            ? ((double) totalPassed / totalProcessed) * 100 
            : 0;
    }
    
    public long getOverallProcessingTime() {
        return metricsMap.values().stream()
            .mapToLong(EventFilterMetrics::getProcessingTimeNs)
            .sum();
    }
    
    public double getOverallAverageProcessingTime() {
        long totalProcessed = 0;
        long totalTime = 0;
        
        for (EventFilterMetrics metrics : metricsMap.values()) {
            totalProcessed += metrics.getEventsProcessed();
            totalTime += metrics.getProcessingTimeNs();
        }
        
        return totalProcessed > 0 
            ? (double) totalTime / totalProcessed 
            : 0;
    }
}
