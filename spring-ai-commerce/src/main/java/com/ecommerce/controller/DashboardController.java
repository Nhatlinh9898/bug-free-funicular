package com.ecommerce.controller;

import com.ecommerce.service.DashboardMetricsCollector;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    
    @Autowired
    private DashboardMetricsCollector metricsCollector;
    
    @GetMapping
    public Map<String, Object> getDashboardMetrics() {
        return metricsCollector.getDashboardMetrics();
    }
    
    @GetMapping("/nodes/offline")
    public List<Node> getTopOfflineNodes() {
        return metricsCollector.getTopOfflineNodes();
    }
    
    @GetMapping("/alerts/recent")
    public List<Alert> getRecentAlerts() {
        return metricsCollector.getRecentAlerts();
    }
    
    @GetMapping("/recommendations/pending")
    public List<Recommendation> getPendingRecommendations() {
        return metricsCollector.getPendingRecommendations();
    }
    
    @GetMapping("/metrics/region")
    public Map<String, Double> getNodeMetricsByRegion() {
        return metricsCollector.getNodeMetricsByRegion();
    }
    
    @GetMapping("/alerts/severity")
    public Map<String, Double> getAlertSeverityDistribution() {
        return metricsCollector.getAlertSeverityDistribution();
    }
    
    @GetMapping("/recommendations/priority")
    public Map<String, Double> getRecommendationPriorityDistribution() {
        return metricsCollector.getRecommendationPriorityDistribution();
    }
    
    @GetMapping("/metrics/refresh")
    public void refreshMetrics() {
        metricsCollector.collectMetrics();
    }
}
