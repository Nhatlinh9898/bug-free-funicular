package com.embc.blockchain.core.monitoring;

import com.embc.blockchain.core.event.filter.SmartContractEventFilter;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/monitoring/filters")
public class EventFilterMonitoringController {
    
    @Autowired
    private EventFilterMonitoringService monitoringService;
    
    @Autowired
    private EventFilterMonitoringConfig monitoringConfig;
    
    @GetMapping("/")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, EventFilterMetrics>> getAllMetrics() {
        return ResponseEntity.ok(monitoringService.getAllMetrics());
    }
    
    @GetMapping("/{filterId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EventFilterMetrics> getFilterMetrics(@PathVariable String filterId) {
        EventFilterMetrics metrics = monitoringService.getMetrics(filterId);
        if (metrics == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(metrics);
    }
    
    @GetMapping("/types")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> getFilterTypes() {
        return ResponseEntity.ok(monitoringConfig.getFilterDescriptions());
    }
    
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getSystemStats() {
        Map<String, Object> stats = Map.of(
            "overallFilterRate", monitoringService.getOverallFilterRate(),
            "overallPassRate", monitoringService.getOverallPassRate(),
            "totalEventsProcessed", monitoringService.getAllMetrics()
                .values()
                .stream()
                .mapToLong(EventFilterMetrics::getEventsProcessed)
                .sum(),
            "averageProcessingTimeNs", monitoringService.getOverallAverageProcessingTime()
        );
        return ResponseEntity.ok(stats);
    }
    
    @PostMapping("/reset/{filterId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> resetFilterMetrics(@PathVariable String filterId) {
        monitoringService.resetMetrics(filterId);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/reset-all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> resetAllMetrics() {
        monitoringService.resetAllMetrics();
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getSummary() {
        Map<String, Object> summary = Map.of(
            "totalFilters", monitoringService.getAllMetrics().size(),
            "activeFilters", monitoringService.getAllMetrics()
                .values()
                .stream()
                .filter(m -> m.getEventsProcessed() > 0)
                .count(),
            "highestFilterRate", monitoringService.getAllMetrics()
                .values()
                .stream()
                .max((m1, m2) -> Double.compare(m1.getFilterRate(), m2.getFilterRate()))
                .map(m -> Map.of(
                    "filterId", m.getFilterId(),
                    "filterRate", m.getFilterRate()
                ))
                .orElse(null)
        );
        return ResponseEntity.ok(summary);
    }
    
    @GetMapping("/history")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getFilterHistory() {
        return ResponseEntity.ok(monitoringService.getAllMetrics()
            .entrySet()
            .stream()
            .map(entry -> Map.of(
                "filterId", entry.getKey(),
                "filterType", entry.getValue().getFilterType(),
                "eventsProcessed", entry.getValue().getEventsProcessed(),
                "eventsFiltered", entry.getValue().getEventsFiltered(),
                "filterRate", entry.getValue().getFilterRate(),
                "averageProcessingTimeNs", entry.getValue().getAverageProcessingTimeNs()
            ))
            .collect(Collectors.toList()));
    }
}
