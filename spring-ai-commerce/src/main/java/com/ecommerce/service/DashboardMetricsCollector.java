package com.ecommerce.service;

import com.ecommerce.model.Node;
import com.ecommerce.model.Alert;
import com.ecommerce.model.Recommendation;
import com.ecommerce.model.Metric;
import com.ecommerce.service.NodeService;
import com.ecommerce.service.AlertService;
import com.ecommerce.service.RecommendationService;
import com.ecommerce.service.MetricService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DashboardMetricsCollector {
    
    private final NodeService nodeService;
    private final AlertService alertService;
    private final RecommendationService recommendationService;
    private final MetricService metricService;
    private final TaskScheduler scheduler;
    
    private final Map<String, Object> dashboardMetrics = new ConcurrentHashMap<>();
    
    @Autowired
    public DashboardMetricsCollector(NodeService nodeService, 
                                   AlertService alertService, 
                                   RecommendationService recommendationService, 
                                   MetricService metricService,
                                   TaskScheduler scheduler) {
        this.nodeService = nodeService;
        this.alertService = alertService;
        this.recommendationService = recommendationService;
        this.metricService = metricService;
        this.scheduler = scheduler;
        
        // Schedule metrics collection
        scheduler.schedule(this::collectMetrics, new CronTrigger("0 * * * * ?"));
    }
    
    public void collectMetrics() {
        // Collect node metrics
        dashboardMetrics.put("totalNodes", nodeService.countAllNodes());
        dashboardMetrics.put("activeNodes", nodeService.countActiveNodes());
        dashboardMetrics.put("offlineNodes", nodeService.countOfflineNodes());
        
        // Collect alert metrics
        dashboardMetrics.put("totalAlerts", alertService.countAllAlerts());
        dashboardMetrics.put("activeAlerts", alertService.countActiveAlerts());
        dashboardMetrics.put("resolvedAlerts", alertService.countResolvedAlerts());
        
        // Collect recommendation metrics
        dashboardMetrics.put("totalRecommendations", recommendationService.countAllRecommendations());
        dashboardMetrics.put("pendingRecommendations", recommendationService.countPendingRecommendations());
        dashboardMetrics.put("completedRecommendations", recommendationService.countCompletedRecommendations());
        
        // Collect metric statistics
        dashboardMetrics.put("averageNodeMetrics", metricService.calculateAverageMetrics());
        dashboardMetrics.put("metricAnomalies", metricService.findAnomalies());
        
        // Update last update time
        dashboardMetrics.put("lastUpdated", OffsetDateTime.now());
    }
    
    public Map<String, Object> getDashboardMetrics() {
        return new ConcurrentHashMap<>(dashboardMetrics);
    }
    
    public List<Node> getTopOfflineNodes() {
        return nodeService.findTopOfflineNodes(5);
    }
    
    public List<Alert> getRecentAlerts() {
        return alertService.findRecentAlerts(10);
    }
    
    public List<Recommendation> getPendingRecommendations() {
        return recommendationService.findPendingRecommendations(10);
    }
    
    public Map<String, Double> getNodeMetricsByRegion() {
        return metricService.calculateMetricsByRegion(Duration.ofHours(24));
    }
    
    public Map<String, Double> getAlertSeverityDistribution() {
        return alertService.calculateSeverityDistribution(Duration.ofHours(24));
    }
    
    public Map<String, Double> getRecommendationPriorityDistribution() {
        return recommendationService.calculatePriorityDistribution(Duration.ofHours(24));
    }
}
