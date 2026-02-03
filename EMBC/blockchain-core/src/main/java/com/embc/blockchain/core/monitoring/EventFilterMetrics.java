package com.embc.blockchain.core.monitoring;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class EventFilterMetrics {
    private final String filterId;
    private final String filterType;
    private final String filterDescription;
    
    private long eventsProcessed;
    private long eventsFiltered;
    private long eventsPassed;
    private double filterRate;
    private double passRate;
    private long processingTimeNs;
    private long averageProcessingTimeNs;
    
    public void recordEvent(boolean filtered, long processingTimeNs) {
        eventsProcessed++;
        processingTimeNs += processingTimeNs;
        averageProcessingTimeNs = processingTimeNs / eventsProcessed;
        
        if (filtered) {
            eventsFiltered++;
        } else {
            eventsPassed++;
        }
        
        filterRate = ((double) eventsFiltered / eventsProcessed) * 100;
        passRate = ((double) eventsPassed / eventsProcessed) * 100;
    }
    
    public void reset() {
        eventsProcessed = 0;
        eventsFiltered = 0;
        eventsPassed = 0;
        processingTimeNs = 0;
        averageProcessingTimeNs = 0;
        filterRate = 0;
        passRate = 0;
    }
}
