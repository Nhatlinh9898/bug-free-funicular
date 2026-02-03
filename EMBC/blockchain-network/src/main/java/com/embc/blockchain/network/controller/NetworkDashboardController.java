package com.embc.blockchain.network.controller;

import com.embc.blockchain.network.monitoring.NetworkHealthMonitor;
import com.embc.blockchain.network.monitoring.NetworkVisualizationService;
import com.embc.blockchain.network.analytics.NetworkAnalyticsService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/network/dashboard")
public class NetworkDashboardController {
    
    private final NetworkHealthMonitor healthMonitor;
    private final NetworkVisualizationService visualizationService;
    private final NetworkAnalyticsService analyticsService;
    
    public NetworkDashboardController(
        NetworkHealthMonitor healthMonitor,
        NetworkVisualizationService visualizationService,
        NetworkAnalyticsService analyticsService) {
        this.healthMonitor = healthMonitor;
        this.visualizationService = visualizationService;
        this.analyticsService = analyticsService;
    }
    
    @GetMapping("/")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getDashboardData() {
        return ResponseEntity.ok(Map.of(
            "visualization", visualizationService.getNetworkVisualization(),
            "metrics", healthMonitor.getNetworkHealthReport(),
            "analytics", analyticsService.getAnalyticsMetrics()
        ));
    }
    
    @GetMapping("/visualization")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getNetworkVisualization() {
        NetworkVisualization visualization = visualizationService.getNetworkVisualization();
        return ResponseEntity.ok(Map.of(
            "nodes", visualization.getGraph().getNodes().values(),
            "connections", visualization.getGraph().getConnections().values(),
            "metrics", visualization.getMetrics()
        ));
    }
    
    @GetMapping("/metrics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getNetworkMetrics() {
        NetworkHealthReport report = healthMonitor.getNetworkHealthReport();
        return ResponseEntity.ok(Map.of(
            "totalNodes", report.getTotalNodes(),
            "connectedNodes", report.getConnectedNodes(),
            "failedConnections", report.getTotalFailedConnections(),
            "nodeStatuses", report.getNodeStatuses()
        ));
    }
    
    @GetMapping("/analytics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAnalyticsData() {
        return ResponseEntity.ok(Map.of(
            "behavior", analyticsService.getBehaviorPatterns(),
            "anomalies", analyticsService.getDetectedAnomalies(),
            "patterns", analyticsService.getDetectedPatterns(),
            "stats", analyticsService.getAnalyticsMetrics()
        ));
    }
    
    @GetMapping("/node/{nodeId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getNodeData(@PathVariable String nodeId) {
        return ResponseEntity.ok(Map.of(
            "status", healthMonitor.getNodeStatus(nodeId),
            "behavior", analyticsService.getNodeBehavior(nodeId),
            "connections", visualizationService.getNodeConnections(nodeId)
        ));
    }
    
    @GetMapping("/alerts")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getAlerts() {
        return ResponseEntity.ok(analyticsService.getNetworkAlerts());
    }
    
    @GetMapping("/alerts/history")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getAlertHistory() {
        return ResponseEntity.ok(analyticsService.getAlertHistory());
    }
    
    @GetMapping("/patterns")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getNetworkPatterns() {
        return ResponseEntity.ok(analyticsService.getNetworkPatterns());
    }
    
    @GetMapping("/patterns/types")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Long>> getPatternTypes() {
        return ResponseEntity.ok(analyticsService.getPatternTypes());
    }
    
    @GetMapping("/anomalies/types")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Long>> getAnomalyTypes() {
        return ResponseEntity.ok(analyticsService.getAnomalyTypes());
    }
    
    @GetMapping("/health")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getNetworkHealth() {
        return ResponseEntity.ok(Map.of(
            "overallHealth", analyticsService.calculateNetworkHealth(),
            "behaviorHealth", analyticsService.calculateBehaviorHealth(),
            "anomalyHealth", analyticsService.calculateAnomalyHealth(),
            "patternHealth", analyticsService.calculatePatternHealth()
        ));
    }
    
    @GetMapping("/trends/{metric}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getMetricTrend(
            @PathVariable String metric,
            @RequestParam(defaultValue = "24h") String timeRange) {
        return ResponseEntity.ok(analyticsService.getMetricTrend(metric, timeRange));
    }
    
    @GetMapping("/predictions/{metric}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getMetricPrediction(
            @PathVariable String metric,
            @RequestParam(defaultValue = "24h") String timeRange) {
        return ResponseEntity.ok(analyticsService.getMetricPrediction(metric, timeRange));
    }
    
    @PostMapping("/alerts/config")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateAlertConfig(
            @RequestBody Map<String, Object> config) {
        analyticsService.updateAlertConfig(config);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/alerts/config")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAlertConfig() {
        return ResponseEntity.ok(analyticsService.getAlertConfig());
    }
    
    @PostMapping("/analytics/config")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateAnalyticsConfig(
            @RequestBody Map<String, Object> config) {
        analyticsService.updateAnalyticsConfig(config);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/analytics/config")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAnalyticsConfig() {
        return ResponseEntity.ok(analyticsService.getAnalyticsConfig());
    }
    
    @PostMapping("/visualization/config")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateVisualizationConfig(
            @RequestBody Map<String, Object> config) {
        visualizationService.updateConfig(config);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/visualization/config")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getVisualizationConfig() {
        return ResponseEntity.ok(visualizationService.getConfig());
    }
}
