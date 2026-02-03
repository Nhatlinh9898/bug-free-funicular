package com.ecommerce.logistics.monitoring.utils;

import java.util.*;
import java.util.stream.Collectors;

public class VisualizationUtils {
    
    public static Map<String, Object> createDeliveryVisualization(Map<String, Object> metrics) {
        Map<String, Object> visualization = new HashMap<>();
        
        // Success rate chart data
        visualization.put("success_rate_chart", createSuccessRateChart(metrics));
        
        // Delivery time distribution
        visualization.put("time_distribution_chart", createTimeDistributionChart(metrics));
        
        // Failure type distribution
        visualization.put("failure_distribution_chart", createFailureDistributionChart(metrics));
        
        return visualization;
    }
    
    public static Map<String, Object> createRouteVisualization(Map<String, Object> metrics) {
        Map<String, Object> visualization = new HashMap<>();
        
        // Speed distribution
        visualization.put("speed_distribution_chart", createSpeedDistributionChart(metrics));
        
        // Traffic impact
        visualization.put("traffic_impact_chart", createTrafficImpactChart(metrics));
        
        // Optimization score
        visualization.put("optimization_score_chart", createOptimizationScoreChart(metrics));
        
        return visualization;
    }
    
    public static Map<String, Object> createDemandVisualization(Map<String, Object> metrics) {
        Map<String, Object> visualization = new HashMap<>();
        
        // Forecast accuracy
        visualization.put("forecast_accuracy_chart", createForecastAccuracyChart(metrics));
        
        // Inventory levels
        visualization.put("inventory_levels_chart", createInventoryLevelsChart(metrics));
        
        // Seasonal trends
        visualization.put("seasonal_trends_chart", createSeasonalTrendsChart(metrics));
        
        return visualization;
    }
    
    private static Map<String, Object> createSuccessRateChart(Map<String, Object> metrics) {
        Map<String, Object> chart = new HashMap<>();
        
        // Get success rate data
        double successRate = (double) metrics.getOrDefault("success_rate", 0.0);
        
        // Create chart data
        chart.put("type", "gauge");
        chart.put("title", "Delivery Success Rate");
        chart.put("value", successRate);
        chart.put("min", 0);
        chart.put("max", 100);
        chart.put("thresholds", Arrays.asList(90, 95));
        
        return chart;
    }
    
    private static Map<String, Object> createTimeDistributionChart(Map<String, Object> metrics) {
        Map<String, Object> chart = new HashMap<>();
        
        // Get time distribution data
        Map<String, Integer> distribution = (Map<String, Integer>) metrics.getOrDefault("time_distribution", new HashMap<>());
        
        // Create chart data
        chart.put("type", "pie");
        chart.put("title", "Delivery Time Distribution");
        chart.put("data", distribution.entrySet().stream()
                .map(entry -> Map.of(
                        "label", entry.getKey(),
                        "value", entry.getValue()
                ))
                .collect(Collectors.toList()));
        
        return chart;
    }
    
    private static Map<String, Object> createFailureDistributionChart(Map<String, Object> metrics) {
        Map<String, Object> chart = new HashMap<>();
        
        // Get failure distribution data
        Map<String, Double> distribution = (Map<String, Double>) metrics.getOrDefault("failure_distribution", new HashMap<>());
        
        // Create chart data
        chart.put("type", "bar");
        chart.put("title", "Failure Type Distribution");
        chart.put("data", distribution.entrySet().stream()
                .map(entry -> Map.of(
                        "label", entry.getKey(),
                        "value", entry.getValue()
                ))
                .collect(Collectors.toList()));
        
        return chart;
    }
    
    private static Map<String, Object> createSpeedDistributionChart(Map<String, Object> metrics) {
        Map<String, Object> chart = new HashMap<>();
        
        // Get speed data
        List<Double> speeds = (List<Double>) metrics.getOrDefault("speeds", new ArrayList<>());
        
        // Create chart data
        chart.put("type", "histogram");
        chart.put("title", "Route Speed Distribution");
        chart.put("data", speeds);
        chart.put("bins", 10);
        
        return chart;
    }
    
    private static Map<String, Object> createTrafficImpactChart(Map<String, Object> metrics) {
        Map<String, Object> chart = new HashMap<>();
        
        // Get traffic data
        List<Double> trafficScores = (List<Double>) metrics.getOrDefault("traffic_scores", new ArrayList<>());
        
        // Create chart data
        chart.put("type", "line");
        chart.put("title", "Traffic Impact Over Time");
        chart.put("data", trafficScores);
        chart.put("thresholds", Arrays.asList(60, 70));
        
        return chart;
    }
    
    private static Map<String, Object> createOptimizationScoreChart(Map<String, Object> metrics) {
        Map<String, Object> chart = new HashMap<>();
        
        // Get optimization data
        List<Double> scores = (List<Double>) metrics.getOrDefault("optimization_scores", new ArrayList<>());
        
        // Create chart data
        chart.put("type", "gauge");
        chart.put("title", "Route Optimization Score");
        chart.put("value", calculateAverage(scores));
        chart.put("min", 0);
        chart.put("max", 100);
        chart.put("thresholds", Arrays.asList(70, 80));
        
        return chart;
    }
    
    private static Map<String, Object> createForecastAccuracyChart(Map<String, Object> metrics) {
        Map<String, Object> chart = new HashMap<>();
        
        // Get forecast data
        List<Double> errors = (List<Double>) metrics.getOrDefault("forecast_errors", new ArrayList<>());
        
        // Create chart data
        chart.put("type", "line");
        chart.put("title", "Forecast Accuracy Over Time");
        chart.put("data", errors);
        chart.put("thresholds", Arrays.asList(5, 10));
        
        return chart;
    }
    
    private static Map<String, Object> createInventoryLevelsChart(Map<String, Object> metrics) {
        Map<String, Object> chart = new HashMap<>();
        
        // Get inventory data
        List<Double> levels = (List<Double>) metrics.getOrDefault("inventory_levels", new ArrayList<>());
        
        // Create chart data
        chart.put("type", "line");
        chart.put("title", "Inventory Levels");
        chart.put("data", levels);
        chart.put("thresholds", Arrays.asList(30, 40));
        
        return chart;
    }
    
    private static Map<String, Object> createSeasonalTrendsChart(Map<String, Object> metrics) {
        Map<String, Object> chart = new HashMap<>();
        
        // Get seasonal data
        Map<String, Object> trends = (Map<String, Object>) metrics.getOrDefault("seasonal_trends", new HashMap<>());
        
        // Create chart data
        chart.put("type", "line");
        chart.put("title", "Seasonal Demand Trends");
        chart.put("data", trends.entrySet().stream()
                .map(entry -> Map.of(
                        "label", entry.getKey(),
                        "values", entry.getValue()
                ))
                .collect(Collectors.toList()));
        
        return chart;
    }
    
    private static double calculateAverage(List<Double> values) {
        if (values.isEmpty()) return 0;
        return values.stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }
}
