package com.embc.blockchain.core.monitoring;

import com.embc.blockchain.core.event.filter.SmartContractEventFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventFilterDashboardService {
    
    private final EventFilterMonitoringService monitoringService;
    private final EventFilterMonitoringConfig monitoringConfig;
    
    @Transactional(readOnly = true)
    public List<FilterPerformance> getFilterPerformance() {
        return monitoringService.getAllMetrics()
            .entrySet()
            .stream()
            .map(entry -> {
                EventFilterMetrics metrics = entry.getValue();
                return new FilterPerformance(
                    metrics.getFilterId(),
                    metrics.getFilterType(),
                    metrics.getFilterDescription(),
                    metrics.getEventsProcessed(),
                    metrics.getEventsFiltered(),
                    metrics.getPassRate(),
                    metrics.getAverageProcessingTimeNs()
                );
            })
            .sorted(Comparator.comparingDouble(FilterPerformance::getFilterRate).reversed())
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public Map<String, Double> getFilterDistribution() {
        return monitoringService.getAllMetrics()
            .values()
            .stream()
            .collect(Collectors.groupingBy(
                EventFilterMetrics::getFilterType,
                Collectors.averagingDouble(EventFilterMetrics::getFilterRate)
            ));
    }
    
    @Transactional(readOnly = true)
    public List<FilterResponseTime> getFilterResponseTimes() {
        return monitoringService.getAllMetrics()
            .entrySet()
            .stream()
            .map(entry -> new FilterResponseTime(
                entry.getKey(),
                entry.getValue().getAverageProcessingTimeNs(),
                entry.getValue().getEventsProcessed()
            ))
            .sorted(Comparator.comparingLong(FilterResponseTime::getAverageProcessingTime).reversed())
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public Map<String, Long> getFilterEventCounts() {
        return monitoringService.getAllMetrics()
            .entrySet()
            .stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().getEventsProcessed()
            ));
    }
    
    @Transactional(readOnly = true)
    public List<FilterAlert> getFilterAlerts() {
        List<FilterAlert> alerts = new ArrayList<>();
        
        // Check for high filter rates
        monitoringService.getAllMetrics()
            .entrySet()
            .stream()
            .filter(entry -> entry.getValue().getFilterRate() > 90)
            .forEach(entry -> alerts.add(new FilterAlert(
                entry.getKey(),
                "High Filter Rate",
                "Filter rate is above 90%",
                entry.getValue().getFilterRate()
            )));
        
        // Check for slow processing
        monitoringService.getAllMetrics()
            .entrySet()
            .stream()
            .filter(entry -> entry.getValue().getAverageProcessingTimeNs() > 1000000)
            .forEach(entry -> alerts.add(new FilterAlert(
                entry.getKey(),
                "Slow Processing",
                "Average processing time above 1ms",
                entry.getValue().getAverageProcessingTimeNs()
            )));
        
        return alerts;
    }
    
    @Transactional(readOnly = true)
    public Map<String, Object> getSystemOverview() {
        return Map.of(
            "totalEventsProcessed", monitoringService.getAllMetrics()
                .values()
                .stream()
                .mapToLong(EventFilterMetrics::getEventsProcessed)
                .sum(),
            "totalFilters", monitoringService.getAllMetrics().size(),
            "overallFilterRate", monitoringService.getOverallFilterRate(),
            "overallPassRate", monitoringService.getOverallPassRate(),
            "averageProcessingTime", monitoringService.getOverallAverageProcessingTime()
        );
    }
    
    @Data
    public static class FilterPerformance {
        private final String filterId;
        private final String filterType;
        private final String filterDescription;
        private final long eventsProcessed;
        private final long eventsFiltered;
        private final double filterRate;
        private final long averageProcessingTimeNs;
    }
    
    @Data
    public static class FilterResponseTime {
        private final String filterId;
        private final long averageProcessingTime;
        private final long eventsProcessed;
    }
    
    @Data
    public static class FilterAlert {
        private final String filterId;
        private final String alertType;
        private final String message;
        private final double value;
    }
}
