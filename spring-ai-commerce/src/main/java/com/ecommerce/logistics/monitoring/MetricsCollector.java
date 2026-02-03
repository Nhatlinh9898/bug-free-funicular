package com.ecommerce.logistics.monitoring;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MetricsCollector {
    
    @Autowired
    private LogisticsMonitor logisticsMonitor;
    
    @Value("${logistics.metrics.collection.interval:30000}")
    private long collectionInterval;
    
    @Value("${logistics.metrics.history.size:100}")
    private int historySize;
    
    private final Map<String, Object> currentMetrics = new ConcurrentHashMap<>();
    private final Map<String, Object> metricsHistory = new ConcurrentHashMap<>();
    
    public void collectMetrics() {
        try {
            // Get current metrics
            Map<String, Object> metrics = logisticsMonitor.getMetrics();
            currentMetrics.putAll(metrics);
            
            // Store in history
            storeInHistory(metrics);
            
        } catch (Exception e) {
            handleCollectionError(e);
        }
    }
    
    private void storeInHistory(Map<String, Object> metrics) {
        long timestamp = System.currentTimeMillis();
        metricsHistory.put(String.valueOf(timestamp), metrics);
        
        // Keep only the last N entries
        if (metricsHistory.size() > historySize) {
            metricsHistory.keySet().stream()
                .sorted()
                .limit(metricsHistory.size() - historySize)
                .forEach(key -> metricsHistory.remove(key));
        }
    }
    
    private void handleCollectionError(Exception e) {
        // Log the error
        System.err.println("Metrics collection error: " + e.getMessage());
        
        // Add error to metrics
        Map<String, Object> errorMetrics = new HashMap<>();
        errorMetrics.put("error", e.getMessage());
        errorMetrics.put("timestamp", System.currentTimeMillis());
        storeInHistory(errorMetrics);
    }
    
    public Map<String, Object> getCurrentMetrics() {
        return new HashMap<>(currentMetrics);
    }
    
    public Map<String, Object> getMetricsHistory() {
        return new HashMap<>(metricsHistory);
    }
    
    public Map<String, Object> getMetricsForPeriod(long startTime, long endTime) {
        Map<String, Object> periodMetrics = new HashMap<>();
        
        metricsHistory.forEach((timestamp, metrics) -> {
            long ts = Long.parseLong(timestamp);
            if (ts >= startTime && ts <= endTime) {
                periodMetrics.put(timestamp, metrics);
            }
        });
        
        return periodMetrics;
    }
    
    public Map<String, Object> getMetricTrends(String metricName, int period) {
        Map<String, Object> trends = new HashMap<>();
        
        long currentTime = System.currentTimeMillis();
        long startTime = currentTime - (period * 60 * 1000); // Convert minutes to milliseconds
        
        Map<String, Object> periodMetrics = getMetricsForPeriod(startTime, currentTime);
        
        // Calculate trends
        double[] values = new double[periodMetrics.size()];
        int i = 0;
        
        for (Map.Entry<String, Object> entry : periodMetrics.entrySet()) {
            Map<String, Object> metrics = (Map<String, Object>) entry.getValue();
            if (metrics.containsKey(metricName)) {
                values[i++] = Double.parseDouble(metrics.get(metricName).toString());
            }
        }
        
        // Calculate trend metrics
        double average = calculateAverage(values);
        double trend = calculateTrend(values);
        double deviation = calculateStandardDeviation(values);
        
        trends.put("average", average);
        trends.put("trend", trend);
        trends.put("deviation", deviation);
        
        return trends;
    }
    
    private double calculateAverage(double[] values) {
        double sum = 0;
        for (double value : values) {
            sum += value;
        }
        return sum / values.length;
    }
    
    private double calculateTrend(double[] values) {
        if (values.length < 2) return 0;
        
        double sum = 0;
        for (int i = 0; i < values.length - 1; i++) {
            sum += values[i + 1] - values[i];
        }
        return sum / (values.length - 1);
    }
    
    private double calculateStandardDeviation(double[] values) {
        double mean = calculateAverage(values);
        double sum = 0;
        
        for (double value : values) {
            sum += Math.pow(value - mean, 2);
        }
        
        return Math.sqrt(sum / values.length);
    }
    
    public Map<String, Object> getAlerts() {
        return logisticsMonitor.getAlerts();
    }
    
    public Map<String, Object> getAlertsForPeriod(long startTime, long endTime) {
        Map<String, Object> periodAlerts = new HashMap<>();
        
        Map<String, Object> allAlerts = logisticsMonitor.getAlerts();
        
        allAlerts.forEach((code, alert) -> {
            long alertTime = Long.parseLong(alert.get("timestamp").toString());
            if (alertTime >= startTime && alertTime <= endTime) {
                periodAlerts.put(code, alert);
            }
        });
        
        return periodAlerts;
    }
    
    public Map<String, Object> getAlertStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        Map<String, Object> alerts = logisticsMonitor.getAlerts();
        
        // Count alerts by type
        Map<String, Integer> alertCounts = new HashMap<>();
        alerts.forEach((code, alert) -> {
            String type = code.split("_")[0];
            alertCounts.put(type, alertCounts.getOrDefault(type, 0) + 1);
        });
        
        // Calculate alert rates
        double totalAlerts = alerts.size();
        Map<String, Double> alertRates = new HashMap<>();
        alertCounts.forEach((type, count) -> {
            alertRates.put(type, count / totalAlerts);
        });
        
        stats.put("alert_counts", alertCounts);
        stats.put("alert_rates", alertRates);
        stats.put("total_alerts", totalAlerts);
        
        return stats;
    }
    
    public Map<String, Object> getSystemHealth() {
        Map<String, Object> health = new HashMap<>();
        
        // Get current metrics
        Map<String, Object> metrics = getCurrentMetrics();
        
        // Check health indicators
        health.put("delivery_health", checkDeliveryHealth(metrics));
        health.put("route_health", checkRouteHealth(metrics));
        health.put("demand_health", checkDemandHealth(metrics));
        
        // Get alert statistics
        health.put("alert_stats", getAlertStatistics());
        
        return health;
    }
    
    private double checkDeliveryHealth(Map<String, Object> metrics) {
        // Implement delivery health check
        return 1.0; // Placeholder
    }
    
    private double checkRouteHealth(Map<String, Object> metrics) {
        // Implement route health check
        return 1.0; // Placeholder
    }
    
    private double checkDemandHealth(Map<String, Object> metrics) {
        // Implement demand health check
        return 1.0; // Placeholder
    }
}
