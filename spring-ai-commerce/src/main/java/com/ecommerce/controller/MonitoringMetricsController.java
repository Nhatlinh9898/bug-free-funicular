package com.ecommerce.controller;

import com.ecommerce.service.MonitoringMetricsService;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/monitoring/metrics")
public class MonitoringMetricsController {
    
    @Autowired
    private MonitoringMetricsService monitoringMetricsService;
    
    @Autowired
    private MeterRegistry meterRegistry;
    
    @GetMapping
    public ResponseEntity<?> getMetrics() {
        return ResponseEntity.ok(meterRegistry.getMeters());
    }
    
    @GetMapping("/types")
    public ResponseEntity<?> getMetricTypes() {
        return ResponseEntity.ok(meterRegistry.getMeters().stream()
            .map(meter -> meter.getId().getName())
            .distinct()
            .toArray());
    }
    
    @GetMapping("/statistics")
    public ResponseEntity<?> getStatistics(@RequestParam String type, @RequestParam int hours) {
        return ResponseEntity.ok(monitoringMetricsService.calculateMetricsStatistics(type, hours));
    }
    
    @GetMapping("/anomalies")
    public ResponseEntity<?> getAnomalies(@RequestParam String type, 
                                        @RequestParam double threshold, 
                                        @RequestParam int hours) {
        return ResponseEntity.ok(monitoringMetricsService.findAnomalies(type, threshold, hours));
    }
    
    @GetMapping("/trends")
    public ResponseEntity<?> getTrends(@RequestParam String type, @RequestParam int hours) {
        return ResponseEntity.ok(monitoringMetricsService.getMetricTrends(type, hours));
    }
    
    @PostMapping
    public ResponseEntity<?> recordMetric(@RequestBody Map<String, Object> metricData) {
        String metricName = (String) metricData.get("name");
        double value = ((Number) metricData.get("value")).doubleValue();
        Map<String, String> tags = (Map<String, String>) metricData.get("tags");
        
        monitoringMetricsService.recordMetric(metricName, value, tags);
        return ResponseEntity.ok("Metric recorded successfully");
    }
    
    @PostMapping("/operation")
    public ResponseEntity<?> recordOperationTime(@RequestParam String operationName, 
                                               @RequestParam Duration duration, 
                                               @RequestParam Map<String, String> tags) {
        monitoringMetricsService.recordOperationTime(operationName, duration, tags);
        return ResponseEntity.ok("Operation time recorded successfully");
    }
    
    @DeleteMapping("/cleanup")
    public ResponseEntity<?> cleanupOldMetrics(@RequestParam int days) {
        monitoringMetricsService.cleanupOldMetrics(Duration.ofDays(days));
        return ResponseEntity.ok("Old metrics cleaned up successfully");
    }
    
    @PutMapping("/{metricId}/status")
    public ResponseEntity<?> updateMetricStatus(@PathVariable String metricId, 
                                               @RequestParam String status) {
        monitoringMetricsService.updateMetricStatus(metricId, status);
        return ResponseEntity.ok("Metric status updated successfully");
    }
    
    @GetMapping("/health")
    public ResponseEntity<?> getSystemHealth() {
        Map<String, Object> health = new ConcurrentHashMap<>();
        health.put("cpu", meterRegistry.get("system.cpu.usage").gauge());
        health.put("memory", meterRegistry.get("system.memory.usage").gauge());
        health.put("disk", meterRegistry.get("system.disk.usage").gauge());
        return ResponseEntity.ok(health);
    }
}
