package com.ecommerce.controller.monitoring;

import com.ecommerce.logistics.monitoring.LogisticsMonitor;
import com.ecommerce.logistics.monitoring.MetricsCollector;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/monitoring")
public class MonitoringController {
    
    @Autowired
    private LogisticsMonitor logisticsMonitor;
    
    @Autowired
    private MetricsCollector metricsCollector;
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> getSystemHealth() {
        Map<String, Object> health = metricsCollector.getSystemHealth();
        return ResponseEntity.ok(health);
    }
    
    @GetMapping("/metrics")
    public ResponseEntity<Map<String, Object>> getCurrentMetrics() {
        Map<String, Object> metrics = metricsCollector.getCurrentMetrics();
        return ResponseEntity.ok(metrics);
    }
    
    @GetMapping("/metrics/history")
    public ResponseEntity<Map<String, Object>> getMetricsHistory() {
        Map<String, Object> history = metricsCollector.getMetricsHistory();
        return ResponseEntity.ok(history);
    }
    
    @GetMapping("/metrics/period")
    public ResponseEntity<Map<String, Object>> getMetricsForPeriod(
            @RequestParam long startTime,
            @RequestParam long endTime) {
        Map<String, Object> periodMetrics = metricsCollector.getMetricsForPeriod(startTime, endTime);
        return ResponseEntity.ok(periodMetrics);
    }
    
    @GetMapping("/metrics/trends")
    public ResponseEntity<Map<String, Object>> getMetricTrends(
            @RequestParam String metricName,
            @RequestParam int period) {
        Map<String, Object> trends = metricsCollector.getMetricTrends(metricName, period);
        return ResponseEntity.ok(trends);
    }
    
    @GetMapping("/alerts")
    public ResponseEntity<Map<String, Object>> getAlerts() {
        Map<String, Object> alerts = metricsCollector.getAlerts();
        return ResponseEntity.ok(alerts);
    }
    
    @GetMapping("/alerts/period")
    public ResponseEntity<Map<String, Object>> getAlertsForPeriod(
            @RequestParam long startTime,
            @RequestParam long endTime) {
        Map<String, Object> periodAlerts = metricsCollector.getAlertsForPeriod(startTime, endTime);
        return ResponseEntity.ok(periodAlerts);
    }
    
    @GetMapping("/alerts/stats")
    public ResponseEntity<Map<String, Object>> getAlertStatistics() {
        Map<String, Object> stats = metricsCollector.getAlertStatistics();
        return ResponseEntity.ok(stats);
    }
    
    @PostMapping("/alerts/acknowledge")
    public ResponseEntity<Void> acknowledgeAlert(@RequestParam String alertCode) {
        try {
            metricsCollector.acknowledgeAlert(alertCode);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/delivery/status")
    public ResponseEntity<Map<String, Object>> getDeliveryStatus(
            @RequestParam String deliveryId) {
        Map<String, Object> status = logisticsMonitor.getDeliveryStatus(deliveryId);
        return ResponseEntity.ok(status);
    }
    
    @GetMapping("/route/status")
    public ResponseEntity<Map<String, Object>> getRouteStatus(
            @RequestParam String routeId) {
        Map<String, Object> status = logisticsMonitor.getRouteStatus(routeId);
        return ResponseEntity.ok(status);
    }
    
    @GetMapping("/demand/forecast")
    public ResponseEntity<Map<String, Object>> getDemandForecast(
            @RequestParam String productId) {
        Map<String, Object> forecast = logisticsMonitor.getDemandForecast(productId);
        return ResponseEntity.ok(forecast);
    }
    
    @GetMapping("/performance")
    public ResponseEntity<Map<String, Object>> getPerformanceMetrics() {
        Map<String, Object> metrics = metricsCollector.getPerformanceMetrics();
        return ResponseEntity.ok(metrics);
    }
    
    @GetMapping("/resource/usage")
    public ResponseEntity<Map<String, Object>> getResourceUsage() {
        Map<String, Object> usage = metricsCollector.getResourceUsage();
        return ResponseEntity.ok(usage);
    }
    
    @GetMapping("/system/status")
    public ResponseEntity<Map<String, Object>> getSystemStatus() {
        Map<String, Object> status = metricsCollector.getSystemStatus();
        return ResponseEntity.ok(status);
    }
    
    @GetMapping("/maintenance/required")
    public ResponseEntity<Map<String, Object>> getMaintenanceRequired() {
        Map<String, Object> maintenance = metricsCollector.getMaintenanceRequired();
        return ResponseEntity.ok(maintenance);
    }
}
