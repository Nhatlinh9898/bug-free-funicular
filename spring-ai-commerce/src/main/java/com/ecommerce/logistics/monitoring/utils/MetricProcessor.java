package com.ecommerce.logistics.monitoring.utils;

import java.util.*;
import java.util.stream.Collectors;

public class MetricProcessor {
    
    public static Map<String, Object> processDeliveryMetrics(Map<String, Object> metrics) {
        Map<String, Object> processed = new HashMap<>();
        
        // Calculate delivery success rate
        int totalDeliveries = (int) metrics.getOrDefault("total_deliveries", 0);
        int successfulDeliveries = (int) metrics.getOrDefault("successful_deliveries", 0);
        double successRate = (double) successfulDeliveries / totalDeliveries * 100;
        processed.put("success_rate", successRate);
        
        // Calculate average delivery time
        List<Double> deliveryTimes = (List<Double>) metrics.getOrDefault("delivery_times", new ArrayList<>());
        double avgDeliveryTime = calculateAverage(deliveryTimes);
        processed.put("avg_delivery_time", avgDeliveryTime);
        
        // Calculate time distribution
        Map<String, Integer> timeDistribution = calculateTimeDistribution(deliveryTimes);
        processed.put("time_distribution", timeDistribution);
        
        // Calculate failure distribution
        Map<String, Integer> failureTypes = (Map<String, Integer>) metrics.getOrDefault("failure_types", new HashMap<>());
        Map<String, Double> failureDistribution = calculateDistribution(failureTypes);
        processed.put("failure_distribution", failureDistribution);
        
        return processed;
    }
    
    public static Map<String, Object> processRouteMetrics(Map<String, Object> metrics) {
        Map<String, Object> processed = new HashMap<>();
        
        // Calculate average speed
        List<Double> distances = (List<Double>) metrics.getOrDefault("distances", new ArrayList<>());
        List<Double> times = (List<Double>) metrics.getOrDefault("times", new ArrayList<>());
        double avgSpeed = calculateAverageSpeed(distances, times);
        processed.put("avg_speed", avgSpeed);
        
        // Calculate traffic impact
        List<Double> trafficScores = (List<Double>) metrics.getOrDefault("traffic_scores", new ArrayList<>());
        double avgTraffic = calculateAverage(trafficScores);
        processed.put("avg_traffic", avgTraffic);
        
        // Calculate optimization score
        List<Double> optimizationScores = (List<Double>) metrics.getOrDefault("optimization_scores", new ArrayList<>());
        double avgOptimization = calculateAverage(optimizationScores);
        processed.put("avg_optimization", avgOptimization);
        
        return processed;
    }
    
    public static Map<String, Object> processDemandMetrics(Map<String, Object> metrics) {
        Map<String, Object> processed = new HashMap<>();
        
        // Calculate forecast accuracy
        List<Double> forecastErrors = (List<Double>) metrics.getOrDefault("forecast_errors", new ArrayList<>());
        double avgError = calculateAverage(forecastErrors);
        processed.put("avg_forecast_error", avgError);
        
        // Calculate inventory levels
        List<Double> inventoryLevels = (List<Double>) metrics.getOrDefault("inventory_levels", new ArrayList<>());
        double avgInventory = calculateAverage(inventoryLevels);
        processed.put("avg_inventory", avgInventory);
        
        // Calculate seasonal trends
        Map<String, List<Double>> seasonalData = (Map<String, List<Double>>) metrics.getOrDefault("seasonal_data", new HashMap<>());
        Map<String, Object> seasonalTrends = calculateSeasonalTrends(seasonalData);
        processed.put("seasonal_trends", seasonalTrends);
        
        return processed;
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
    
    private static Map<String, Double> calculateDistribution(Map<String, Integer> counts) {
        int total = counts.values().stream().mapToInt(Integer::intValue).sum();
        Map<String, Double> distribution = new HashMap<>();
        
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            double percentage = (double) entry.getValue() / total * 100;
            distribution.put(entry.getKey(), percentage);
        }
        
        return distribution;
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
    
    private static double calculateTrend(List<Double> values) {
        if (values.size() < 2) return 0;
        
        double sum = 0;
        for (int i = 0; i < values.size() - 1; i++) {
            sum += values.get(i + 1) - values.get(i);
        }
        
        return sum / (values.size() - 1);
    }
}
