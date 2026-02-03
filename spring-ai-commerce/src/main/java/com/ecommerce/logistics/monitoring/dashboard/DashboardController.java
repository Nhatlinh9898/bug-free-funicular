package com.ecommerce.logistics.monitoring.dashboard;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    
    @Autowired
    private DashboardService dashboardService;
    
    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        Map<String, Object> dashboard = dashboardService.getDashboardData();
        return ResponseEntity.ok(dashboard);
    }
    
    @GetMapping("/historical")
    public ResponseEntity<Map<String, Object>> getHistoricalDashboard(
            @RequestParam long startTime,
            @RequestParam long endTime) {
        Map<String, Object> dashboard = dashboardService.getHistoricalDashboard(startTime, endTime);
        return ResponseEntity.ok(dashboard);
    }
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> getHealth() {
        Map<String, Object> dashboard = dashboardService.getDashboardData();
        Map<String, Object> health = (Map<String, Object>) dashboard.get("dashboard_summary");
        return ResponseEntity.ok(health);
    }
    
    @GetMapping("/alerts")
    public ResponseEntity<Map<String, Object>> getAlerts() {
        Map<String, Object> dashboard = dashboardService.getDashboardData();
        Map<String, Object> alerts = (Map<String, Object>) dashboard.get("alerts");
        return ResponseEntity.ok(alerts);
    }
    
    @GetMapping("/trends")
    public ResponseEntity<Map<String, Object>> getTrends() {
        Map<String, Object> dashboard = dashboardService.getDashboardData();
        Map<String, Object> trends = (Map<String, Object>) dashboard.get("trends");
        return ResponseEntity.ok(trends);
    }
    
    @GetMapping("/visualizations")
    public ResponseEntity<Map<String, Object>> getVisualizations() {
        Map<String, Object> dashboard = dashboardService.getDashboardData();
        Map<String, Object> visualizations = (Map<String, Object>) dashboard.get("visualizations");
        return ResponseEntity.ok(visualizations);
    }
    
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getSummary() {
        Map<String, Object> dashboard = dashboardService.getDashboardData();
        Map<String, Object> summary = (Map<String, Object>) dashboard.get("dashboard_summary");
        return ResponseEntity.ok(summary);
    }
    
    @GetMapping("/delivery")
    public ResponseEntity<Map<String, Object>> getDeliveryMetrics() {
        Map<String, Object> dashboard = dashboardService.getDashboardData();
        Map<String, Object> delivery = (Map<String, Object>) dashboard.get("delivery_analysis");
        return ResponseEntity.ok(delivery);
    }
    
    @GetMapping("/route")
    public ResponseEntity<Map<String, Object>> getRouteMetrics() {
        Map<String, Object> dashboard = dashboardService.getDashboardData();
        Map<String, Object> route = (Map<String, Object>) dashboard.get("route_analysis");
        return ResponseEntity.ok(route);
    }
    
    @GetMapping("/demand")
    public ResponseEntity<Map<String, Object>> getDemandMetrics() {
        Map<String, Object> dashboard = dashboardService.getDashboardData();
        Map<String, Object> demand = (Map<String, Object>) dashboard.get("demand_analysis");
        return ResponseEntity.ok(demand);
    }
    
    @GetMapping("/historical/{metricType}")
    public ResponseEntity<Map<String, Object>> getHistoricalMetric(
            @PathVariable String metricType,
            @RequestParam long startTime,
            @RequestParam long endTime) {
        Map<String, Object> dashboard = dashboardService.getHistoricalDashboard(startTime, endTime);
        Map<String, Object> analysis = (Map<String, Object>) dashboard.get("analysis");
        
        switch (metricType.toLowerCase()) {
            case "delivery":
                return ResponseEntity.ok(analysis.get("delivery_analysis"));
            case "route":
                return ResponseEntity.ok(analysis.get("route_analysis"));
            case "demand":
                return ResponseEntity.ok(analysis.get("demand_analysis"));
            default:
                return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Invalid metric type"));
        }
    }
    
    @GetMapping("/trends/{metricType}")
    public ResponseEntity<Map<String, Object>> getMetricTrends(@PathVariable String metricType) {
        Map<String, Object> dashboard = dashboardService.getDashboardData();
        Map<String, Object> trends = (Map<String, Object>) dashboard.get("trends");
        
        switch (metricType.toLowerCase()) {
            case "delivery":
                return ResponseEntity.ok(trends.get("delivery_trends"));
            case "route":
                return ResponseEntity.ok(trends.get("route_trends"));
            case "demand":
                return ResponseEntity.ok(trends.get("demand_trends"));
            default:
                return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Invalid metric type"));
        }
    }
}
