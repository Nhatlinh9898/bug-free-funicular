package com.ecommerce.verification.monitoring.data;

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
public class MonitoringDataQualityService {
    
    @Autowired
    private MonitoringProperties properties;
    
    private final Map<String, Metric> metricsCache = new ConcurrentHashMap<>();
    private final Map<String, Alert> alertsCache = new ConcurrentHashMap<>();
    private final Map<String, MetricThreshold> thresholdsCache = new ConcurrentHashMap<>();
    private final Map<String, AlertRule> rulesCache = new ConcurrentHashMap<>();
    
    public boolean verifyMetricDataQuality(Metric metric) {
        if (metric == null) {
            throw new IllegalArgumentException("Metric cannot be null");
        }
        
        // Basic validation
        validateMetricType(metric.getType());
        validateMetricSubtype(metric.getSubtype());
        validateMetricValue(metric.getValue());
        validateMetricTimestamp(metric.getTimestamp());
        validateMetricTags(metric.getTags());
        
        // Data quality checks
        if (!checkMetricCompleteness(metric)) {
            return false;
        }
        
        if (!checkMetricAccuracy(metric)) {
            return false;
        }
        
        if (!checkMetricConsistency(metric)) {
            return false;
        }
        
        if (!checkMetricValidity(metric)) {
            return false;
        }
        
        // Store in cache
        String metricKey = generateMetricKey(metric);
        metricsCache.put(metricKey, metric);
        
        return true;
    }
    
    public boolean verifyAlertDataQuality(Alert alert) {
        if (alert == null) {
            throw new IllegalArgumentException("Alert cannot be null");
        }
        
        // Basic validation
        validateAlertType(alert.getType());
        validateAlertSubtype(alert.getSubtype());
        validateAlertSeverity(alert.getSeverity());
        validateAlertTimestamp(alert.getTimestamp());
        validateAlertTags(alert.getTags());
        
        // Data quality checks
        if (!checkAlertCompleteness(alert)) {
            return false;
        }
        
        if (!checkAlertAccuracy(alert)) {
            return false;
        }
        
        if (!checkAlertConsistency(alert)) {
            return false;
        }
        
        if (!checkAlertValidity(alert)) {
            return false;
        }
        
        // Store in cache
        String alertKey = generateAlertKey(alert);
        alertsCache.put(alertKey, alert);
        
        return true;
    }
    
    public boolean verifyThresholdDataQuality(MetricThreshold threshold) {
        if (threshold == null) {
            throw new IllegalArgumentException("Threshold cannot be null");
        }
        
        // Basic validation
        validateThresholdType(threshold.getType());
        validateThresholdSubtype(threshold.getSubtype());
        validateThresholdValue(threshold.getValue());
        validateThresholdComparison(threshold.getComparison());
        validateThresholdTags(threshold.getTags());
        
        // Data quality checks
        if (!checkThresholdCompleteness(threshold)) {
            return false;
        }
        
        if (!checkThresholdAccuracy(threshold)) {
            return false;
        }
        
        if (!checkThresholdConsistency(threshold)) {
            return false;
        }
        
        if (!checkThresholdValidity(threshold)) {
            return false;
        }
        
        // Store in cache
        String thresholdKey = generateThresholdKey(threshold);
        thresholdsCache.put(thresholdKey, threshold);
        
        return true;
    }
    
    public boolean verifyRuleDataQuality(AlertRule rule) {
        if (rule == null) {
            throw new IllegalArgumentException("Rule cannot be null");
        }
        
        // Basic validation
        validateRuleType(rule.getType());
        validateRuleSubtype(rule.getSubtype());
        validateRuleThreshold(rule.getThreshold());
        validateRuleComparison(rule.getComparison());
        validateRuleTags(rule.getTags());
        
        // Data quality checks
        if (!checkRuleCompleteness(rule)) {
            return false;
        }
        
        if (!checkRuleAccuracy(rule)) {
            return false;
        }
        
        if (!checkRuleConsistency(rule)) {
            return false;
        }
        
        if (!checkRuleValidity(rule)) {
            return false;
        }
        
        // Store in cache
        String ruleKey = generateRuleKey(rule);
        rulesCache.put(ruleKey, rule);
        
        return true;
    }
    
    private boolean checkMetricCompleteness(Metric metric) {
        // Check for required fields
        if (metric.getType() == null || metric.getSubtype() == null || 
            metric.getValue() == Double.NaN || metric.getTimestamp() == null || 
            metric.getTags() == null) {
            return false;
        }
        
        // Check for required tags
        Set<String> requiredTags = properties.getRequiredTags();
        if (requiredTags != null && !requiredTags.isEmpty()) {
            if (!metric.getTags().containsAll(requiredTags)) {
                return false;
            }
        }
        
        return true;
    }
    
    private boolean checkMetricAccuracy(Metric metric) {
        // Check against historical data
        List<Metric> historicalMetrics = metricsCache.values()
            .stream()
            .filter(m -> m.getType().equals(metric.getType()) && 
                      m.getSubtype().equals(metric.getSubtype()) &&
                      m.getTimestamp().isBefore(metric.getTimestamp()))
            .sorted(Comparator.comparing(Metric::getTimestamp).reversed())
            .limit(properties.getHistoricalSamples())
            .collect(Collectors.toList());
        
        if (!historicalMetrics.isEmpty()) {
            double avgValue = historicalMetrics.stream()
                .mapToDouble(Metric::getValue)
                .average()
                .orElse(0.0);
            
            if (Math.abs(metric.getValue() - avgValue) > properties.getMaxDeviation()) {
                return false;
            }
        }
        
        return true;
    }
    
    private boolean checkMetricConsistency(Metric metric) {
        // Check consistency with thresholds
        List<MetricThreshold> relatedThresholds = thresholdsCache.values()
            .stream()
            .filter(t -> t.getType().equals(metric.getType()) && 
                      t.getSubtype().equals(metric.getSubtype()))
            .collect(Collectors.toList());
        
        for (MetricThreshold threshold : relatedThresholds) {
            if (!evaluateThreshold(metric, threshold)) {
                return false;
            }
        }
        
        return true;
    }
    
    private boolean checkMetricValidity(Metric metric) {
        // Check value range
        if (metric.getValue() < properties.getMinValue() || metric.getValue() > properties.getMaxValue()) {
            return false;
        }
        
        // Check timestamp validity
        Instant now = Instant.now();
        if (metric.getTimestamp().isBefore(now.minusSeconds(properties.getMaxPastTime())) ||
            metric.getTimestamp().isAfter(now.plusSeconds(properties.getMaxFutureTime()))) {
            return false;
        }
        
        return true;
    }
    
    private String generateMetricKey(Metric metric) {
        return String.format("%s:%s:%s", metric.getType(), metric.getSubtype(), metric.getTimestamp());
    }
    
    private boolean evaluateThreshold(Metric metric, MetricThreshold threshold) {
        double value = metric.getValue();
        double thresholdValue = threshold.getValue();
        String comparison = threshold.getComparison();
        
        switch (comparison) {
            case "LESS_THAN":
                return value < thresholdValue;
            case "LESS_THAN_OR_EQUAL":
                return value <= thresholdValue;
            case "GREATER_THAN":
                return value > thresholdValue;
            case "GREATER_THAN_OR_EQUAL":
                return value >= thresholdValue;
            case "EQUALS":
                return value == thresholdValue;
            case "NOT_EQUALS":
                return value != thresholdValue;
            default:
                return false;
        }
    }
    
    // Similar validation and verification methods for Alert, Threshold, and Rule
    
    public void clearCache() {
        metricsCache.clear();
        alertsCache.clear();
        thresholdsCache.clear();
        rulesCache.clear();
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
    }
}
