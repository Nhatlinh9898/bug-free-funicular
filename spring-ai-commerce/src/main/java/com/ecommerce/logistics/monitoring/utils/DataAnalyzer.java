package com.ecommerce.logistics.monitoring.utils;

import java.util.*;
import java.util.stream.Collectors;

public class DataAnalyzer {
    
    public static Map<String, Object> analyzeDeliveryData(Map<String, Object> deliveryData) {
        Map<String, Object> analysis = new HashMap<>();
        
        // Delivery success rate
        int totalDeliveries = (int) deliveryData.getOrDefault("total_deliveries", 0);
        int successfulDeliveries = (int) deliveryData.getOrDefault("successful_deliveries", 0);
        double successRate = (double) successfulDeliveries / totalDeliveries * 100;
        analysis.put("success_rate", successRate);
        
        // Average delivery time
        List<Double> deliveryTimes = (List<Double>) deliveryData.getOrDefault("delivery_times", new ArrayList<>());
        double avgDeliveryTime = calculateAverage(deliveryTimes);
        analysis.put("avg_delivery_time", avgDeliveryTime);
        
        // Delivery time distribution
        Map<String, Integer> timeDistribution = calculateTimeDistribution(deliveryTimes);
        analysis.put("time_distribution", timeDistribution);
        
        // Delivery failures by type
        Map<String, Integer> failureTypes = (Map<String, Integer>) deliveryData.getOrDefault("failure_types", new HashMap<>());
        analysis.put("failure_distribution", calculateFailureDistribution(failureTypes));
        
        return analysis;
    }
    
    public static Map<String, Object> analyzeRouteData(Map<String, Object> routeData) {
        Map<String, Object> analysis = new HashMap<>();
        
        // Route efficiency
        List<Double> distances = (List<Double>) routeData.getOrDefault("distances", new ArrayList<>());
        List<Double> times = (List<Double>) routeData.getOrDefault("times", new ArrayList<>());
        double avgSpeed = calculateAverageSpeed(distances, times);
        analysis.put("avg_speed", avgSpeed);
        
        // Traffic impact
        List<Double> trafficScores = (List<Double>) routeData.getOrDefault("traffic_scores", new ArrayList<>());
        double avgTraffic = calculateAverage(trafficScores);
        analysis.put("avg_traffic", avgTraffic);
        
        // Route optimization
        List<Double> optimizationScores = (List<Double>) routeData.getOrDefault("optimization_scores", new ArrayList<>());
        double avgOptimization = calculateAverage(optimizationScores);
        analysis.put("avg_optimization", avgOptimization);
        
        // Alternative routes
        List<Map<String, Object>> alternatives = (List<Map<String, Object>>) routeData.getOrDefault("alternative_routes", new ArrayList<>());
        analysis.put("alternative_analysis", analyzeAlternativeRoutes(alternatives));
        
        return analysis;
    }
    
    public static Map<String, Object> analyzeDemandData(Map<String, Object> demandData) {
        Map<String, Object> analysis = new HashMap<>();
        
        // Forecast accuracy
        List<Double> forecastErrors = (List<Double>) demandData.getOrDefault("forecast_errors", new ArrayList<>());
        double avgError = calculateAverage(forecastErrors);
        analysis.put("avg_forecast_error", avgError);
        
        // Inventory levels
        List<Double> inventoryLevels = (List<Double>) demandData.getOrDefault("inventory_levels", new ArrayList<>());
        double avgInventory = calculateAverage(inventoryLevels);
        analysis.put("avg_inventory", avgInventory);
        
        // Seasonal trends
        Map<String, List<Double>> seasonalData = (Map<String, List<Double>>) demandData.getOrDefault("seasonal_data", new HashMap<>());
        analysis.put("seasonal_trends", calculateSeasonalTrends(seasonalData));
        
        // Market conditions
        Map<String, Double> marketMetrics = (Map<String, Double>) demandData.getOrDefault("market_metrics", new HashMap<>());
        analysis.put("market_analysis", analyzeMarketConditions(marketMetrics));
        
        return analysis;
    }
    
    private static double calculateAverage(List<Double> values) {
        if (values.isEmpty()) return 0;
        return values.stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }
    
    private static double calculateAverageSpeed(List<Double> distances, List<Double> times) {
        if (distances.isEmpty() || times.isEmpty()) return 0;
        double totalDistance = distances.stream().mapToDouble(Double::doubleValue).sum();
        double totalTime = times.stream().mapToDouble(Double::doubleValue).sum();
        return totalDistance / totalTime;
    }
    
    private static Map<String, Integer> calculateTimeDistribution(List<Double> times) {
        Map<String, Integer> distribution = new HashMap<>();
        
        for (double time : times) {
            if (time <= 30) {
                distribution.put("<30min", distribution.getOrDefault("<30min", 0) + 1);
            } else if (time <= 60) {
                distribution.put("30-60min", distribution.getOrDefault("30-60min", 0) + 1);
            } else if (time <= 90) {
                distribution.put("60-90min", distribution.getOrDefault("60-90min", 0) + 1);
            } else {
                distribution.put(">90min", distribution.getOrDefault(">90min", 0) + 1);
            }
        }
        
        return distribution;
    }
    
    private static Map<String, Double> calculateFailureDistribution(Map<String, Integer> failureTypes) {
        int totalFailures = failureTypes.values().stream().mapToInt(Integer::intValue).sum();
        Map<String, Double> distribution = new HashMap<>();
        
        for (Map.Entry<String, Integer> entry : failureTypes.entrySet()) {
            double percentage = (double) entry.getValue() / totalFailures * 100;
            distribution.put(entry.getKey(), percentage);
        }
        
        return distribution;
    }
    
    private static Map<String, Object> analyzeAlternativeRoutes(List<Map<String, Object>> alternatives) {
        Map<String, Object> analysis = new HashMap<>();
        
        // Calculate average metrics
        double avgDistance = calculateAverage(alternatives.stream()
                .map(route -> (Double) route.get("distance"))
                .collect(Collectors.toList()));
        
        double avgTime = calculateAverage(alternatives.stream()
                .map(route -> (Double) route.get("estimated_time"))
                .collect(Collectors.toList()));
        
        analysis.put("avg_distance", avgDistance);
        analysis.put("avg_time", avgTime);
        
        // Calculate best route
        Map<String, Object> bestRoute = alternatives.stream()
                .min(Comparator.comparingDouble(route -> (Double) route.get("score")))
                .orElse(null);
        
        analysis.put("best_route", bestRoute);
        
        return analysis;
    }
    
    private static Map<String, Object> calculateSeasonalTrends(Map<String, List<Double>> seasonalData) {
        Map<String, Object> trends = new HashMap<>();
        
        for (Map.Entry<String, List<Double>> entry : seasonalData.entrySet()) {
            List<Double> values = entry.getValue();
            double avg = calculateAverage(values);
            double trend = calculateTrend(values);
            
            Map<String, Double> seasonTrend = new HashMap<>();
            seasonTrend.put("average", avg);
            seasonTrend.put("trend", trend);
            
            trends.put(entry.getKey(), seasonTrend);
        }
        
        return trends;
    }
    
    private static Map<String, Object> analyzeMarketConditions(Map<String, Double> marketMetrics) {
        Map<String, Object> analysis = new HashMap<>();
        
        // Calculate market health
        double competition = marketMetrics.getOrDefault("competition", 0.0);
        double growth = marketMetrics.getOrDefault("growth", 0.0);
        double stability = marketMetrics.getOrDefault("stability", 0.0);
        
        double marketHealth = (competition + growth + stability) / 3;
        analysis.put("market_health", marketHealth);
        
        // Calculate risk factors
        Map<String, Double> riskFactors = new HashMap<>();
        riskFactors.put("competition_risk", competition);
        riskFactors.put("growth_risk", 100 - growth);
        riskFactors.put("stability_risk", 100 - stability);
        
        analysis.put("risk_factors", riskFactors);
        
        return analysis;
    }
    
    private static double calculateTrend(List<Double> values) {
        if (values.size() < 2) return 0;
        
        double sum = 0;
        for (int i = 0; i < values.size() - 1; i++) {
            sum += values.get(i + 1) - values.get(i);
        }
        
        return sum / (values.size() - 1);
    }
}
