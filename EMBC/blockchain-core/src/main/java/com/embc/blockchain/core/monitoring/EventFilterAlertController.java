package com.embc.blockchain.core.monitoring;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/monitoring/alerts")
public class EventFilterAlertController {
    
    private final EventFilterAlertService alertService;
    
    public EventFilterAlertController(EventFilterAlertService alertService) {
        this.alertService = alertService;
    }
    
    @GetMapping("/")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Alert>> getAlerts() {
        return ResponseEntity.ok(alertService.getAlerts());
    }
    
    @GetMapping("/types")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> getAlertTypes() {
        return ResponseEntity.ok(Map.ofEntries(
            Map.entry("HIGH_FILTER_RATE", "High Filter Rate"),
            Map.entry("SLOW_PROCESSING", "Slow Processing"),
            Map.entry("HIGH_EVENT_RATE", "High Event Rate"),
            Map.entry("CONFIGURATION_ERROR", "Configuration Error"),
            Map.entry("SYSTEM_ERROR", "System Error")
        ));
    }
    
    @DeleteMapping("/{alertId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> acknowledgeAlert(@PathVariable String alertId) {
        alertService.acknowledgeAlert(alertId);
        return ResponseEntity.noContent().build();
    }
    
    @DeleteMapping("/clear")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> clearAlerts() {
        alertService.clearAlerts();
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAlertSummary() {
        List<Alert> alerts = alertService.getAlerts();
        return ResponseEntity.ok(Map.of(
            "totalAlerts", alerts.size(),
            "activeAlerts", alerts.stream()
                .filter(a -> !a.isAcknowledged())
                .count(),
            "alertTypes", alerts.stream()
                .collect(Collectors.groupingBy(
                    Alert::getType,
                    Collectors.counting()
                ))
        ));
    }
    
    @GetMapping("/history")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getAlertHistory() {
        return ResponseEntity.ok(alertService.getAlerts()
            .stream()
            .map(alert -> Map.of(
                "id", alert.getId(),
                "type", alert.getType().name(),
                "title", alert.getTitle(),
                "message", alert.getMessage(),
                "filterId", alert.getFilterId(),
                "value", alert.getValue(),
                "timestamp", alert.getTimestamp()
            ))
            .collect(Collectors.toList()));
    }
    
    @GetMapping("/active")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Alert>> getActiveAlerts() {
        return ResponseEntity.ok(alertService.getAlerts()
            .stream()
            .filter(a -> !a.isAcknowledged())
            .collect(Collectors.toList()));
    }
}
