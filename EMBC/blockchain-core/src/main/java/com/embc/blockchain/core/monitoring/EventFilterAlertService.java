package com.embc.blockchain.core.monitoring;

import com.embc.blockchain.core.event.filter.SmartContractEventFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

@Service
@RequiredArgsConstructor
public class EventFilterAlertService {
    
    private final EventFilterMonitoringService monitoringService;
    private final EventFilterDashboardService dashboardService;
    
    private final ConcurrentLinkedQueue<Alert> alerts = new ConcurrentLinkedQueue<>();
    
    // Alert thresholds
    private final double HIGH_FILTER_RATE_THRESHOLD = 90.0;
    private final long SLOW_PROCESSING_THRESHOLD_NS = 1000000; // 1ms
    private final double HIGH_EVENT_RATE_THRESHOLD = 10000.0; // 10000 events/second
    
    @Scheduled(fixedRate = 60000) // Check every minute
    public void checkAlerts() {
        checkFilterRateAlerts();
        checkProcessingTimeAlerts();
        checkEventRateAlerts();
    }
    
    private void checkFilterRateAlerts() {
        monitoringService.getAllMetrics()
            .values()
            .stream()
            .filter(metrics -> metrics.getFilterRate() > HIGH_FILTER_RATE_THRESHOLD)
            .forEach(metrics -> addAlert(
                AlertType.HIGH_FILTER_RATE,
                "High Filter Rate Detected",
                "Filter rate is above " + HIGH_FILTER_RATE_THRESHOLD + "%",
                metrics.getFilterId(),
                metrics.getFilterRate()
            ));
    }
    
    private void checkProcessingTimeAlerts() {
        monitoringService.getAllMetrics()
            .values()
            .stream()
            .filter(metrics -> metrics.getAverageProcessingTimeNs() > SLOW_PROCESSING_THRESHOLD_NS)
            .forEach(metrics -> addAlert(
                AlertType.SLOW_PROCESSING,
                "Slow Processing Detected",
                "Average processing time above 1ms",
                metrics.getFilterId(),
                metrics.getAverageProcessingTimeNs()
            ));
    }
    
    private void checkEventRateAlerts() {
        long totalEvents = monitoringService.getAllMetrics()
            .values()
            .stream()
            .mapToLong(EventFilterMetrics::getEventsProcessed)
            .sum();
        
        double eventRate = totalEvents / 60.0; // Events per minute
        
        if (eventRate > HIGH_EVENT_RATE_THRESHOLD) {
            addAlert(
                AlertType.HIGH_EVENT_RATE,
                "High Event Rate Detected",
                "Event rate is above " + HIGH_EVENT_RATE_THRESHOLD + " events/minute",
                "system",
                eventRate
            );
        }
    }
    
    private void addAlert(AlertType type, String title, String message, String filterId, double value) {
        Alert alert = new Alert(
            UUID.randomUUID().toString(),
            type,
            title,
            message,
            filterId,
            value,
            Instant.now()
        );
        alerts.add(alert);
    }
    
    @Transactional(readOnly = true)
    public List<Alert> getAlerts() {
        return new ArrayList<>(alerts);
    }
    
    @Transactional
    public void clearAlerts() {
        alerts.clear();
    }
    
    @Transactional
    public void acknowledgeAlert(String alertId) {
        alerts.removeIf(alert -> alert.getId().equals(alertId));
    }
    
    @Data
    public static class Alert {
        private final String id;
        private final AlertType type;
        private final String title;
        private final String message;
        private final String filterId;
        private final double value;
        private final Instant timestamp;
    }
    
    public enum AlertType {
        HIGH_FILTER_RATE("High Filter Rate", "Filter rate is above threshold"),
        SLOW_PROCESSING("Slow Processing", "Filter processing time is too high"),
        HIGH_EVENT_RATE("High Event Rate", "System is processing too many events"),
        CONFIGURATION_ERROR("Configuration Error", "Filter configuration is invalid"),
        SYSTEM_ERROR("System Error", "System error detected");
        
        private final String description;
        private final String defaultMessage;
        
        AlertType(String description, String defaultMessage) {
            this.description = description;
            this.defaultMessage = defaultMessage;
        }
        
        public String getDescription() {
            return description;
        }
        
        public String getDefaultMessage() {
            return defaultMessage;
        }
    }
}
