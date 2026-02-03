package com.ecommerce.logistics.monitoring.utils;

import java.util.*;
import java.util.stream.Collectors;

public class DataVisualizer {
    
    public static String visualizeDeliveryMetrics(Map<String, Object> metrics) {
        StringBuilder sb = new StringBuilder("=== Delivery Metrics Visualization ===\n\n");
        
        // Delivery success rate
        double successRate = (double) metrics.get("success_rate");
        sb.append("Success Rate: ").append(formatPercentage(successRate)).append("\n");
        
        // Delivery time distribution
        Map<String, Integer> timeDistribution = (Map<String, Integer>) metrics.get("time_distribution");
        sb.append("\nDelivery Time Distribution:\n");
        timeDistribution.forEach((range, count) -> {
            sb.append(range).append(": ").append(count).append(" deliveries\n");
        });
        
        // Failure distribution
        Map<String, Double> failureDistribution = (Map<String, Double>) metrics.get("failure_distribution");
        sb.append("\nFailure Types:\n");
        failureDistribution.forEach((type, percentage) -> {
            sb.append(type).append(": ").append(formatPercentage(percentage)).append("\n");
        });
        
        return sb.toString();
    }
    
    public static String visualizeRouteMetrics(Map<String, Object> metrics) {
        StringBuilder sb = new StringBuilder("=== Route Metrics Visualization ===\n\n");
        
        // Route efficiency
        double avgSpeed = (double) metrics.get("avg_speed");
        sb.append("Average Speed: ").append(String.format("%.2f", avgSpeed)).append(" km/h\n");
        
        // Traffic impact
        double avgTraffic = (double) metrics.get("avg_traffic");
        sb.append("Average Traffic Score: ").append(formatScore(avgTraffic)).append("\n");
        
        // Route optimization
        double avgOptimization = (double) metrics.get("avg_optimization");
        sb.append("Average Optimization Score: ").append(formatScore(avgOptimization)).append("\n");
        
        // Alternative routes
        Map<String, Object> alternativeAnalysis = (Map<String, Object>) metrics.get("alternative_analysis");
        sb.append("\nAlternative Routes:\n");
        sb.append("Best Route Score: ").append(alternativeAnalysis.get("best_route")).append("\n");
        
        return sb.toString();
    }
    
    public static String visualizeDemandMetrics(Map<String, Object> metrics) {
        StringBuilder sb = new StringBuilder("=== Demand Metrics Visualization ===\n\n");
        
        // Forecast accuracy
        double avgError = (double) metrics.get("avg_forecast_error");
        sb.append("Average Forecast Error: ").append(formatPercentage(avgError)).append("\n");
        
        // Inventory levels
        double avgInventory = (double) metrics.get("avg_inventory");
        sb.append("Average Inventory Level: ").append(formatPercentage(avgInventory)).append("\n");
        
        // Seasonal trends
        Map<String, Object> seasonalTrends = (Map<String, Object>) metrics.get("seasonal_trends");
        sb.append("\nSeasonal Trends:\n");
        seasonalTrends.forEach((season, trend) -> {
            Map<String, Double> trendData = (Map<String, Double>) trend;
            sb.append(season).append(":\n");
            sb.append("  Average: ").append(formatPercentage(trendData.get("average")).append("\n");
            sb.append("  Trend: ").append(formatTrend(trendData.get("trend")).append("\n");
        });
        
        // Market conditions
        Map<String, Object> marketAnalysis = (Map<String, Object>) metrics.get("market_analysis");
        sb.append("\nMarket Conditions:\n");
        sb.append("Market Health: ").append(formatScore((double) marketAnalysis.get("market_health")).append("\n");
        
        return sb.toString();
    }
    
    private static String formatPercentage(double value) {
        return String.format("%.2f%%", value);
    }
    
    private static String formatScore(double value) {
        return String.format("%.2f/100", value);
    }
    
    private static String formatTrend(double value) {
        if (value > 0) {
            return String.format("↑ %.2f", value);
        } else if (value < 0) {
            return String.format("↓ %.2f", Math.abs(value));
        }
        return "→ Stable";
    }
    
    public static String createDashboard(Map<String, Object> metrics) {
        StringBuilder sb = new StringBuilder("=== Logistics Dashboard ===\n\n");
        
        // Overall health
        double deliveryHealth = (double) metrics.getOrDefault("delivery_health", 0.0);
        double routeHealth = (double) metrics.getOrDefault("route_health", 0.0);
        double demandHealth = (double) metrics.getOrDefault("demand_health", 0.0);
        
        sb.append("Overall Health:\n");
        sb.append("  Delivery: ").append(formatScore(deliveryHealth)).append("\n");
        sb.append("  Routes: ").append(formatScore(routeHealth)).append("\n");
        sb.append("  Demand: ").append(formatScore(demandHealth)).append("\n\n");
        
        // Alerts
        Map<String, Object> alerts = (Map<String, Object>) metrics.getOrDefault("alerts", new HashMap<>());
        if (!alerts.isEmpty()) {
            sb.append("Active Alerts:\n");
            alerts.forEach((code, alert) -> {
                Map<String, Object> alertData = (Map<String, Object>) alert;
                sb.append("  ").append(code).append(": ").append(alertData.get("message")).append("\n");
            });
            sb.append("\n");
        }
        
        // Performance metrics
        Map<String, Double> performance = (Map<String, Double>) metrics.getOrDefault("performance", new HashMap<>());
        sb.append("Performance Metrics:\n");
        performance.forEach((metric, value) -> {
            sb.append("  ").append(metric).append(": ").append(formatScore(value)).append("\n");
        });
        
        return sb.toString();
    }
    
    public static String createAlertSummary(Map<String, Object> alerts) {
        StringBuilder sb = new StringBuilder("=== Alert Summary ===\n\n");
        
        // Alert statistics
        int totalAlerts = alerts.size();
        sb.append("Total Alerts: ").append(totalAlerts).append("\n\n");
        
        // Group alerts by type
        Map<String, Integer> alertTypes = new HashMap<>();
        alerts.forEach((code, alert) -> {
            String type = code.split("_")[0];
            alertTypes.put(type, alertTypes.getOrDefault(type, 0) + 1);
        });
        
        // Display alert distribution
        sb.append("Alert Distribution:\n");
        alertTypes.forEach((type, count) -> {
            double percentage = (double) count / totalAlerts * 100;
            sb.append("  ").append(type).append(": ").append(formatPercentage(percentage)).append("\n");
        });
        
        return sb.toString();
    }
    
    public static String createTrendAnalysis(Map<String, Object> metrics) {
        StringBuilder sb = new StringBuilder("=== Trend Analysis ===\n\n");
        
        // Delivery trends
        Map<String, Object> deliveryTrends = (Map<String, Object>) metrics.getOrDefault("delivery_trends", new HashMap<>());
        sb.append("Delivery Trends:\n");
        deliveryTrends.forEach((metric, value) -> {
            sb.append("  ").append(metric).append(": ").append(formatTrend((double) value)).append("\n");
        });
        
        // Route trends
        Map<String, Object> routeTrends = (Map<String, Object>) metrics.getOrDefault("route_trends", new HashMap<>());
        sb.append("\nRoute Trends:\n");
        routeTrends.forEach((metric, value) -> {
            sb.append("  ").append(metric).append(": ").append(formatTrend((double) value)).append("\n");
        });
        
        // Demand trends
        Map<String, Object> demandTrends = (Map<String, Object>) metrics.getOrDefault("demand_trends", new HashMap<>());
        sb.append("\nDemand Trends:\n");
        demandTrends.forEach((metric, value) -> {
            sb.append("  ").append(metric).append(": ").append(formatTrend((double) value)).append("\n");
        });
        
        return sb.toString();
    }
}
