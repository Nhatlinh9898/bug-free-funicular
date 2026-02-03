package com.ecommerce.logistics.monitoring.dashboard;

import com.ecommerce.logistics.monitoring.MetricsCollector;
import com.ecommerce.logistics.monitoring.utils.DataAnalyzer;
import com.ecommerce.logistics.monitoring.utils.DataVisualizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {
    
    @Autowired
    private MetricsCollector metricsCollector;
    
    public Map<String, Object> getDashboardData() {
        Map<String, Object> dashboard = new HashMap<>();
        
        // Get current metrics
        Map<String, Object> metrics = metricsCollector.getCurrentMetrics();
        
        // Analyze delivery data
        Map<String, Object> deliveryAnalysis = DataAnalyzer.analyzeDeliveryData(metrics);
        dashboard.put("delivery_analysis", deliveryAnalysis);
        
        // Analyze route data
        Map<String, Object> routeAnalysis = DataAnalyzer.analyzeRouteData(metrics);
        dashboard.put("route_analysis", routeAnalysis);
        
        // Analyze demand data
        Map<String, Object> demandAnalysis = DataAnalyzer.analyzeDemandData(metrics);
        dashboard.put("demand_analysis", demandAnalysis);
        
        // Get alerts
        Map<String, Object> alerts = metricsCollector.getAlerts();
        dashboard.put("alerts", alerts);
        
        // Create visualizations
        dashboard.put("delivery_visualization", DataVisualizer.visualizeDeliveryMetrics(deliveryAnalysis));
        dashboard.put("route_visualization", DataVisualizer.visualizeRouteMetrics(routeAnalysis));
        dashboard.put("demand_visualization", DataVisualizer.visualizeDemandMetrics(demandAnalysis));
        
        // Create dashboard summary
        dashboard.put("dashboard_summary", createDashboardSummary(dashboard));
        
        return dashboard;
    }
    
    public Map<String, Object> getHistoricalDashboard(long startTime, long endTime) {
        Map<String, Object> dashboard = new HashMap<>();
        
        // Get metrics for period
        Map<String, Object> periodMetrics = metricsCollector.getMetricsForPeriod(startTime, endTime);
        
        // Analyze historical data
        Map<String, Object> analysis = analyzeHistoricalData(periodMetrics);
        
        // Create trend analysis
        Map<String, Object> trends = createTrendAnalysis(analysis);
        
        // Combine results
        dashboard.put("analysis", analysis);
        dashboard.put("trends", trends);
        dashboard.put("visualizations", createHistoricalVisualizations(analysis));
        
        return dashboard;
    }
    
    private Map<String, Object> analyzeHistoricalData(Map<String, Object> periodMetrics) {
        Map<String, Object> analysis = new HashMap<>();
        
        // Delivery analysis
        List<Map<String, Object>> deliveryMetrics = (List<Map<String, Object>>) periodMetrics.getOrDefault("delivery_metrics", new ArrayList<>());
        analysis.put("delivery_analysis", analyzeDeliveryTrends(deliveryMetrics));
        
        // Route analysis
        List<Map<String, Object>> routeMetrics = (List<Map<String, Object>>) periodMetrics.getOrDefault("route_metrics", new ArrayList<>());
        analysis.put("route_analysis", analyzeRouteTrends(routeMetrics));
        
        // Demand analysis
        List<Map<String, Object>> demandMetrics = (List<Map<String, Object>>) periodMetrics.getOrDefault("demand_metrics", new ArrayList<>());
        analysis.put("demand_analysis", analyzeDemandTrends(demandMetrics));
        
        return analysis;
    }
    
    private Map<String, Object> analyzeDeliveryTrends(List<Map<String, Object>> metrics) {
        Map<String, Object> analysis = new HashMap<>();
        
        // Calculate metrics over time
        List<Double> successRates = metrics.stream()
                .map(m -> (double) m.getOrDefault("success_rate", 0.0))
                .collect(Collectors.toList());
        
        List<Double> deliveryTimes = metrics.stream()
                .map(m -> (double) m.getOrDefault("avg_delivery_time", 0.0))
                .collect(Collectors.toList());
        
        // Calculate trends
        analysis.put("success_rate_trend", DataAnalyzer.calculateTrend(successRates));
        analysis.put("delivery_time_trend", DataAnalyzer.calculateTrend(deliveryTimes));
        
        return analysis;
    }
    
    private Map<String, Object> analyzeRouteTrends(List<Map<String, Object>> metrics) {
        Map<String, Object> analysis = new HashMap<>();
        
        // Calculate metrics over time
        List<Double> speeds = metrics.stream()
                .map(m -> (double) m.getOrDefault("avg_speed", 0.0))
                .collect(Collectors.toList());
        
        List<Double> trafficScores = metrics.stream()
                .map(m -> (double) m.getOrDefault("avg_traffic", 0.0))
                .collect(Collectors.toList());
        
        // Calculate trends
        analysis.put("speed_trend", DataAnalyzer.calculateTrend(speeds));
        analysis.put("traffic_trend", DataAnalyzer.calculateTrend(trafficScores));
        
        return analysis;
    }
    
    private Map<String, Object> analyzeDemandTrends(List<Map<String, Object>> metrics) {
        Map<String, Object> analysis = new HashMap<>();
        
        // Calculate metrics over time
        List<Double> forecastErrors = metrics.stream()
                .map(m -> (double) m.getOrDefault("avg_forecast_error", 0.0))
                .collect(Collectors.toList());
        
        List<Double> inventoryLevels = metrics.stream()
                .map(m -> (double) m.getOrDefault("avg_inventory", 0.0))
                .collect(Collectors.toList());
        
        // Calculate trends
        analysis.put("forecast_error_trend", DataAnalyzer.calculateTrend(forecastErrors));
        analysis.put("inventory_trend", DataAnalyzer.calculateTrend(inventoryLevels));
        
        return analysis;
    }
    
    private Map<String, Object> createTrendAnalysis(Map<String, Object> analysis) {
        Map<String, Object> trends = new HashMap<>();
        
        // Delivery trends
        Map<String, Double> deliveryTrends = (Map<String, Double>) analysis.get("delivery_analysis");
        trends.put("delivery_trends", deliveryTrends);
        
        // Route trends
        Map<String, Double> routeTrends = (Map<String, Double>) analysis.get("route_analysis");
        trends.put("route_trends", routeTrends);
        
        // Demand trends
        Map<String, Double> demandTrends = (Map<String, Double>) analysis.get("demand_analysis");
        trends.put("demand_trends", demandTrends);
        
        return trends;
    }
    
    private Map<String, Object> createHistoricalVisualizations(Map<String, Object> analysis) {
        Map<String, Object> visualizations = new HashMap<>();
        
        // Delivery visualization
        visualizations.put("delivery", DataVisualizer.createTrendAnalysis(analysis.get("delivery_analysis")));
        
        // Route visualization
        visualizations.put("route", DataVisualizer.createTrendAnalysis(analysis.get("route_analysis")));
        
        // Demand visualization
        visualizations.put("demand", DataVisualizer.createTrendAnalysis(analysis.get("demand_analysis")));
        
        return visualizations;
    }
    
    private Map<String, Object> createDashboardSummary(Map<String, Object> dashboard) {
        Map<String, Object> summary = new HashMap<>();
        
        // Overall health
        Map<String, Double> health = calculateHealthScores(dashboard);
        summary.put("health", health);
        
        // Active alerts
        Map<String, Object> alerts = (Map<String, Object>) dashboard.get("alerts");
        summary.put("alerts", alerts.size());
        
        // Performance metrics
        Map<String, Double> performance = calculatePerformanceMetrics(dashboard);
        summary.put("performance", performance);
        
        return summary;
    }
    
    private Map<String, Double> calculateHealthScores(Map<String, Object> dashboard) {
        Map<String, Double> health = new HashMap<>();
        
        // Delivery health
        Map<String, Object> deliveryAnalysis = (Map<String, Object>) dashboard.get("delivery_analysis");
        double deliveryHealth = (double) deliveryAnalysis.getOrDefault("success_rate", 0.0);
        health.put("delivery", deliveryHealth);
        
        // Route health
        Map<String, Object> routeAnalysis = (Map<String, Object>) dashboard.get("route_analysis");
        double routeHealth = (double) routeAnalysis.getOrDefault("avg_optimization", 0.0);
        health.put("route", routeHealth);
        
        // Demand health
        Map<String, Object> demandAnalysis = (Map<String, Object>) dashboard.get("demand_analysis");
        double demandHealth = 100 - (double) demandAnalysis.getOrDefault("avg_forecast_error", 0.0);
        health.put("demand", demandHealth);
        
        return health;
    }
    
    private Map<String, Double> calculatePerformanceMetrics(Map<String, Object> dashboard) {
        Map<String, Double> performance = new HashMap<>();
        
        // Delivery performance
        Map<String, Object> deliveryAnalysis = (Map<String, Object>) dashboard.get("delivery_analysis");
        double deliveryPerformance = (double) deliveryAnalysis.getOrDefault("avg_delivery_time", 0.0);
        performance.put("delivery", deliveryPerformance);
        
        // Route performance
        Map<String, Object> routeAnalysis = (Map<String, Object>) dashboard.get("route_analysis");
        double routePerformance = (double) routeAnalysis.getOrDefault("avg_speed", 0.0);
        performance.put("route", routePerformance);
        
        // Demand performance
        Map<String, Object> demandAnalysis = (Map<String, Object>) dashboard.get("demand_analysis");
        double demandPerformance = (double) demandAnalysis.getOrDefault("avg_inventory", 0.0);
        performance.put("demand", demandPerformance);
        
        return performance;
    }
}
