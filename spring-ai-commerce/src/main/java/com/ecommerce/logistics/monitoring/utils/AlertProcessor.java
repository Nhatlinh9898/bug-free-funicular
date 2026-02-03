package com.ecommerce.logistics.monitoring.utils;

import java.util.*;
import java.util.stream.Collectors;

public class AlertProcessor {
    
    public static Map<String, Object> processAlerts(Map<String, Object> metrics) {
        Map<String, Object> alerts = new HashMap<>();
        
        // Process delivery alerts
        Map<String, Object> deliveryAlerts = processDeliveryAlerts(metrics);
        alerts.putAll(deliveryAlerts);
        
        // Process route alerts
        Map<String, Object> routeAlerts = processRouteAlerts(metrics);
        alerts.putAll(routeAlerts);
        
        // Process demand alerts
        Map<String, Object> demandAlerts = processDemandAlerts(metrics);
        alerts.putAll(demandAlerts);
        
        return alerts;
    }
    
    private static Map<String, Object> processDeliveryAlerts(Map<String, Object> metrics) {
        Map<String, Object> alerts = new HashMap<>();
        
        // Check delivery delay
        double avgDeliveryTime = (double) metrics.getOrDefault("avg_delivery_time", 0.0);
        if (avgDeliveryTime > 30) {
            alerts.put("DELIVERY_DELAY", createAlert("Delivery delay detected", "HIGH"));
        }
        
        // Check battery level
        double batteryLevel = (double) metrics.getOrDefault("battery_level", 0.0);
        if (batteryLevel < 20) {
            alerts.put("LOW_BATTERY", createAlert("Low battery level detected", "CRITICAL"));
        }
        
        // Check success rate
        double successRate = (double) metrics.getOrDefault("success_rate", 0.0);
        if (successRate < 95) {
            alerts.put("LOW_SUCCESS_RATE", createAlert("Low delivery success rate", "MEDIUM"));
        }
        
        return alerts;
    }
    
    private static Map<String, Object> processRouteAlerts(Map<String, Object> metrics) {
        Map<String, Object> alerts = new HashMap<>();
        
        // Check traffic congestion
        double avgTraffic = (double) metrics.getOrDefault("avg_traffic", 0.0);
        if (avgTraffic > 70) {
            alerts.put("TRAFFIC_CONGESTION", createAlert("High traffic congestion", "HIGH"));
        }
        
        // Check optimization score
        double optimizationScore = (double) metrics.getOrDefault("avg_optimization", 0.0);
        if (optimizationScore < 80) {
            alerts.put("ROUTE_OPTIMIZATION", createAlert("Low route optimization", "MEDIUM"));
        }
        
        // Check maintenance requirements
        double maintenanceRequired = (double) metrics.getOrDefault("maintenance_required", 0.0);
        if (maintenanceRequired > 10) {
            alerts.put("VEHICLE_MAINTENANCE", createAlert("Vehicle maintenance required", "HIGH"));
        }
        
        return alerts;
    }
    
    private static Map<String, Object> processDemandAlerts(Map<String, Object> metrics) {
        Map<String, Object> alerts = new HashMap<>();
        
        // Check forecast error
        double forecastError = (double) metrics.getOrDefault("avg_forecast_error", 0.0);
        if (forecastError > 10) {
            alerts.put("FORECAST_ERROR", createAlert("High demand forecast error", "HIGH"));
        }
        
        // Check inventory levels
        double inventoryLevel = (double) metrics.getOrDefault("avg_inventory", 0.0);
        if (inventoryLevel < 30) {
            alerts.put("LOW_INVENTORY", createAlert("Low inventory level", "MEDIUM"));
        }
        
        // Check market risk
        double marketRisk = (double) metrics.getOrDefault("market_risk", 0.0);
        if (marketRisk > 5) {
            alerts.put("MARKET_RISK", createAlert("High market risk", "HIGH"));
        }
        
        return alerts;
    }
    
    private static Map<String, Object> createAlert(String message, String severity) {
        Map<String, Object> alert = new HashMap<>();
        alert.put("message", message);
        alert.put("severity", severity);
        alert.put("timestamp", System.currentTimeMillis());
        alert.put("status", "ACTIVE");
        return alert;
    }
    
    public static Map<String, Object> analyzeAlerts(Map<String, Object> alerts) {
        Map<String, Object> analysis = new HashMap<>();
        
        // Count alerts by severity
        Map<String, Integer> severityCounts = alerts.values().stream()
                .map(alert -> (Map<String, Object>) alert)
                .collect(Collectors.groupingBy(
                        alert -> (String) alert.get("severity"),
                        Collectors.summingInt(alert -> 1)
                ));
        
        analysis.put("severity_distribution", severityCounts);
        
        // Active alerts count
        int activeAlerts = (int) alerts.values().stream()
                .map(alert -> (Map<String, Object>) alert)
                .filter(alert -> "ACTIVE".equals(alert.get("status")))
                .count();
        
        analysis.put("active_alerts", activeAlerts);
        
        // Alert trends
        Map<String, Object> alertTrends = calculateAlertTrends(alerts);
        analysis.put("alert_trends", alertTrends);
        
        return analysis;
    }
    
    private static Map<String, Object> calculateAlertTrends(Map<String, Object> alerts) {
        Map<String, Object> trends = new HashMap<>();
        
        // Group alerts by type
        Map<String, List<Map<String, Object>>> alertsByType = alerts.values().stream()
                .map(alert -> (Map<String, Object>) alert)
                .collect(Collectors.groupingBy(
                        alert -> ((String) alert.get("message")).split(" ")[0]
                ));
        
        // Calculate trend for each type
        for (Map.Entry<String, List<Map<String, Object>>> entry : alertsByType.entrySet()) {
            List<Long> timestamps = entry.getValue().stream()
                    .map(alert -> (long) alert.get("timestamp"))
                    .sorted()
                    .collect(Collectors.toList());
            
            double trend = calculateTrend(timestamps);
            trends.put(entry.getKey(), trend);
        }
        
        return trends;
    }
    
    private static double calculateTrend(List<Long> timestamps) {
        if (timestamps.size() < 2) return 0;
        
        double sum = 0;
        for (int i = 0; i < timestamps.size() - 1; i++) {
            sum += timestamps.get(i + 1) - timestamps.get(i);
        }
        
        return sum / (timestamps.size() - 1);
    }
    
    public static void acknowledgeAlert(Map<String, Object> alerts, String alertCode) {
        Map<String, Object> alert = (Map<String, Object>) alerts.get(alertCode);
        if (alert != null) {
            alert.put("status", "ACKNOWLEDGED");
            alert.put("acknowledged_at", System.currentTimeMillis());
        }
    }
    
    public static void resolveAlert(Map<String, Object> alerts, String alertCode) {
        Map<String, Object> alert = (Map<String, Object>) alerts.get(alertCode);
        if (alert != null) {
            alert.put("status", "RESOLVED");
            alert.put("resolved_at", System.currentTimeMillis());
        }
    }
}
