package com.ecommerce.verification.monitoring.anomaly;

import com.ecommerce.logistics.monitoring.model.Metric;
import com.ecommerce.logistics.monitoring.model.Alert;
import com.ecommerce.logistics.monitoring.model.MetricThreshold;
import com.ecommerce.logistics.monitoring.model.AlertRule;
import com.ecommerce.logistics.monitoring.config.MonitoringProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@Validated
public class MonitoringAnomalyDetectionService {
    
    @Autowired
    private MonitoringProperties properties;
    
    private final Map<String, Metric> metricsCache = new ConcurrentHashMap<>();
    private final Map<String, Alert> alertsCache = new ConcurrentHashMap<>();
    private final Map<String, MetricThreshold> thresholdsCache = new ConcurrentHashMap<>();
    private final Map<String, AlertRule> rulesCache = new ConcurrentHashMap<>();
    
    private final Map<String, Double> baselineValues = new ConcurrentHashMap<>();
    private final Map<String, Double> standardDeviations = new ConcurrentHashMap<>();
    
    public boolean verifyMetricAnomaly(Metric metric) {
        if (metric == null) {
            throw new IllegalArgumentException("Metric cannot be null");
        }
        
        // Basic validation
        validateMetricType(metric.getType());
        validateMetricSubtype(metric.getSubtype());
        validateMetricValue(metric.getValue());
        validateMetricTimestamp(metric.getTimestamp());
        validateMetricTags(metric.getTags());
        
        // Anomaly detection
        if (!checkMetricAnomaly(metric)) {
            return false;
        }
        
        // Update baseline
        updateBaseline(metric);
        
        // Store in cache
        String metricKey = generateMetricKey(metric);
        metricsCache.put(metricKey, metric);
        
        return true;
    }
    
    public boolean verifyAlertAnomaly(Alert alert) {
        if (alert == null) {
            throw new IllegalArgumentException("Alert cannot be null");
        }
        
        // Basic validation
        validateAlertType(alert.getType());
        validateAlertSubtype(alert.getSubtype());
        validateAlertSeverity(alert.getSeverity());
        validateAlertTimestamp(alert.getTimestamp());
        validateAlertTags(alert.getTags());
        
        // Anomaly detection
        if (!checkAlertAnomaly(alert)) {
            return false;
        }
        
        // Store in cache
        String alertKey = generateAlertKey(alert);
        alertsCache.put(alertKey, alert);
        
        return true;
    }
    
    public boolean verifyThresholdAnomaly(MetricThreshold threshold) {
        if (threshold == null) {
            throw new IllegalArgumentException("Threshold cannot be null");
        }
        
        // Basic validation
        validateThresholdType(threshold.getType());
        validateThresholdSubtype(threshold.getSubtype());
        validateThresholdValue(threshold.getValue());
        validateThresholdComparison(threshold.getComparison());
        validateThresholdTags(threshold.getTags());
        
        // Anomaly detection
        if (!checkThresholdAnomaly(threshold)) {
            return false;
        }
        
        // Store in cache
        String thresholdKey = generateThresholdKey(threshold);
        thresholdsCache.put(thresholdKey, threshold);
        
        return true;
    }
    
    public boolean verifyRuleAnomaly(AlertRule rule) {
        if (rule == null) {
            throw new IllegalArgumentException("Rule cannot be null");
        }
        
        // Basic validation
        validateRuleType(rule.getType());
        validateRuleSubtype(rule.getSubtype());
        validateRuleThreshold(rule.getThreshold());
        validateRuleComparison(rule.getComparison());
        validateRuleTags(rule.getTags());
        
        // Anomaly detection
        if (!checkRuleAnomaly(rule)) {
            return false;
        }
        
        // Store in cache
        String ruleKey = generateRuleKey(rule);
        rulesCache.put(ruleKey, rule);
        
        return true;
    }
    
    private boolean checkMetricAnomaly(Metric metric) {
        // Get historical data
        List<Metric> historicalMetrics = metricsCache.values()
            .stream()
            .filter(m -> m.getType().equals(metric.getType()) && 
                      m.getSubtype().equals(metric.getSubtype()) &&
                      m.getTimestamp().isBefore(metric.getTimestamp()))
            .sorted(Comparator.comparing(Metric::getTimestamp).reversed())
            .limit(properties.getAnomaly().getHistoricalSamples())
            .collect(Collectors.toList());
        
        if (historicalMetrics.isEmpty()) {
            // Not enough data for anomaly detection
            return true;
        }
        
        // Calculate baseline and standard deviation
        double avgValue = historicalMetrics.stream()
            .mapToDouble(Metric::getValue)
            .average()
            .orElse(0.0);
        
        double stdDev = Math.sqrt(historicalMetrics.stream()
            .mapToDouble(m -> Math.pow(m.getValue() - avgValue, 2))
            .average()
            .orElse(0.0));
        
        // Update baseline values
        String baselineKey = generateBaselineKey(metric);
        baselineValues.put(baselineKey, avgValue);
        standardDeviations.put(baselineKey, stdDev);
        
        // Check for anomalies
        double threshold = properties.getAnomaly().getStandardDeviationThreshold();
        return Math.abs(metric.getValue() - avgValue) <= (threshold * stdDev);
    }
    
    private boolean checkAlertAnomaly(Alert alert) {
        // Get related metrics
        List<Metric> relatedMetrics = metricsCache.values()
            .stream()
            .filter(m -> m.getType().equals(alert.getType()) && 
                      m.getSubtype().equals(alert.getSubtype()))
            .collect(Collectors.toList());
        
        if (relatedMetrics.isEmpty()) {
            return true;
        }
        
        // Check for anomaly patterns
        double avgValue = relatedMetrics.stream()
            .mapToDouble(Metric::getValue)
            .average()
            .orElse(0.0);
        
        return Math.abs(avgValue - properties.getAnomaly().getAlertThreshold()) <= 
            properties.getAnomaly().getAlertThresholdTolerance();
    }
    
    private boolean checkThresholdAnomaly(MetricThreshold threshold) {
        // Get related metrics
        List<Metric> relatedMetrics = metricsCache.values()
            .stream()
            .filter(m -> m.getType().equals(threshold.getType()) && 
                      m.getSubtype().equals(threshold.getSubtype()))
            .collect(Collectors.toList());
        
        if (relatedMetrics.isEmpty()) {
            return true;
        }
        
        // Check threshold consistency
        double avgValue = relatedMetrics.stream()
            .mapToDouble(Metric::getValue)
            .average()
            .orElse(0.0);
        
        return Math.abs(threshold.getValue() - avgValue) <= 
            properties.getAnomaly().getThresholdTolerance();
    }
    
    private boolean checkRuleAnomaly(AlertRule rule) {
        // Get related metrics
        List<Metric> relatedMetrics = metricsCache.values()
            .stream()
            .filter(m -> m.getType().equals(rule.getType()) && 
                      m.getSubtype().equals(rule.getSubtype()))
            .collect(Collectors.toList());
        
        if (relatedMetrics.isEmpty()) {
            return true;
        }
        
        // Check rule consistency
        double avgValue = relatedMetrics.stream()
            .mapToDouble(Metric::getValue)
            .average()
            .orElse(0.0);
        
        return Math.abs(rule.getThreshold() - avgValue) <= 
            properties.getAnomaly().getRuleTolerance();
    }
    
    private void updateBaseline(Metric metric) {
        String baselineKey = generateBaselineKey(metric);
        double currentValue = metric.getValue();
        
        Double existingValue = baselineValues.get(baselineKey);
        if (existingValue == null) {
            baselineValues.put(baselineKey, currentValue);
        } else {
            // Exponential moving average
            double alpha = properties.getAnomaly().getSmoothingFactor();
            double newValue = alpha * currentValue + (1 - alpha) * existingValue;
            baselineValues.put(baselineKey, newValue);
        }
    }
    
    private String generateBaselineKey(Metric metric) {
        return String.format("%s:%s", metric.getType(), metric.getSubtype());
    }
    
    private String generateMetricKey(Metric metric) {
        return String.format("%s:%s:%s", metric.getType(), metric.getSubtype(), metric.getTimestamp());
    }
    
    private String generateAlertKey(Alert alert) {
        return String.format("%s:%s:%s", alert.getType(), alert.getSubtype(), alert.getTimestamp());
    }
    
    private String generateThresholdKey(MetricThreshold threshold) {
        return String.format("%s:%s:%s", threshold.getType(), threshold.getSubtype(), threshold.getTimestamp());
    }
    
    private String generateRuleKey(AlertRule rule) {
        return String.format("%s:%s:%s", rule.getType(), rule.getSubtype(), rule.getTimestamp());
    }
    
    public Map<String, Double> getAnomalyMetrics() {
        return Map.of(
            "baselineValues", new HashMap<>(baselineValues),
            "standardDeviations", new HashMap<>(standardDeviations)
        );
    }
    
    public void clearCache() {
        metricsCache.clear();
        alertsCache.clear();
        thresholdsCache.clear();
        rulesCache.clear();
        
        baselineValues.clear();
        standardDeviations.clear();
    }
    
    public void cleanupOldData() {
        Instant now = Instant.now();
        
        metricsCache.entrySet().removeIf(entry -> 
            entry.getValue().getTimestamp().isBefore(now.minusSeconds(properties.getMaxRetention())));
        
        alertsCache.entrySet().removeIf(entry -> 
            entry.getValue().getTimestamp().isBefore(now.minusSeconds(properties.getMaxRetention())));
        
        thresholdsCache.entrySet().removeIf(entry -> 
            entry.getValue().getTimestamp().isBefore(now.minusSeconds(properties.getMaxRetention())));
        
        rulesCache.entrySet().removeIf(entry -> 
            entry.getValue().getTimestamp().isBefore(now.minusSeconds(properties.getMaxRetention())));
        
        // Clean up baseline values older than max retention
        baselineValues.entrySet().removeIf(entry -> {
            String key = entry.getKey();
            String[] parts = key.split(":");
            String type = parts[0];
            String subtype = parts[1];
            
            List<Metric> relatedMetrics = metricsCache.values()
                .stream()
                .filter(m -> m.getType().equals(type) && 
                        m.getSubtype().equals(subtype))
                .collect(Collectors.toList());
            
            return relatedMetrics.isEmpty();
        });
        
        standardDeviations.entrySet().removeIf(entry -> {
            String key = entry.getKey();
            String[] parts = key.split(":");
            String type = parts[0];
            String subtype = parts[1];
            
            List<Metric> relatedMetrics = metricsCache.values()
                .stream()
                .filter(m -> m.getType().equals(type) && 
                        m.getSubtype().equals(subtype))
                .collect(Collectors.toList());
            
            return relatedMetrics.isEmpty();
        });
    }
}
