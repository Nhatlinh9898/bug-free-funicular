package com.ecommerce.verification.monitoring;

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
public class MonitoringVerificationService {
    
    @Autowired
    private MonitoringProperties properties;
    
    private final Map<String, Metric> metricsCache = new ConcurrentHashMap<>();
    private final Map<String, Alert> alertsCache = new ConcurrentHashMap<>();
    private final Map<String, MetricThreshold> thresholdsCache = new ConcurrentHashMap<>();
    private final Map<String, AlertRule> rulesCache = new ConcurrentHashMap<>();
    
    public boolean verifyMetric(Metric metric) {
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
        if (!checkMetricDataQuality(metric)) {
            return false;
        }
        
        // Data integrity checks
        if (!checkMetricIntegrity(metric)) {
            return false;
        }
        
        // Data consistency checks
        if (!checkMetricConsistency(metric)) {
            return false;
        }
        
        // Data accuracy checks
        if (!checkMetricAccuracy(metric)) {
            return false;
        }
        
        // Data completeness checks
        if (!checkMetricCompleteness(metric)) {
            return false;
        }
        
        // Data freshness checks
        if (!checkMetricFreshness(metric)) {
            return false;
        }
        
        // Data timeliness checks
        if (!checkMetricTimeliness(metric)) {
            return false;
        }
        
        // Store in cache
        String metricKey = generateMetricKey(metric);
        metricsCache.put(metricKey, metric);
        
        return true;
    }
    
    public boolean verifyAlert(Alert alert) {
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
        if (!checkAlertDataQuality(alert)) {
            return false;
        }
        
        // Data integrity checks
        if (!checkAlertIntegrity(alert)) {
            return false;
        }
        
        // Data consistency checks
        if (!checkAlertConsistency(alert)) {
            return false;
        }
        
        // Data accuracy checks
        if (!checkAlertAccuracy(alert)) {
            return false;
        }
        
        // Data completeness checks
        if (!checkAlertCompleteness(alert)) {
            return false;
        }
        
        // Data freshness checks
        if (!checkAlertFreshness(alert)) {
            return false;
        }
        
        // Data timeliness checks
        if (!checkAlertTimeliness(alert)) {
            return false;
        }
        
        // Store in cache
        String alertKey = generateAlertKey(alert);
        alertsCache.put(alertKey, alert);
        
        return true;
    }
    
    public boolean verifyThreshold(MetricThreshold threshold) {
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
        if (!checkThresholdDataQuality(threshold)) {
            return false;
        }
        
        // Data integrity checks
        if (!checkThresholdIntegrity(threshold)) {
            return false;
        }
        
        // Data consistency checks
        if (!checkThresholdConsistency(threshold)) {
            return false;
        }
        
        // Data accuracy checks
        if (!checkThresholdAccuracy(threshold)) {
            return false;
        }
        
        // Data completeness checks
        if (!checkThresholdCompleteness(threshold)) {
            return false;
        }
        
        // Data freshness checks
        if (!checkThresholdFreshness(threshold)) {
            return false;
        }
        
        // Data timeliness checks
        if (!checkThresholdTimeliness(threshold)) {
            return false;
        }
        
        // Store in cache
        String thresholdKey = generateThresholdKey(threshold);
        thresholdsCache.put(thresholdKey, threshold);
        
        return true;
    }
    
    public boolean verifyRule(AlertRule rule) {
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
        if (!checkRuleDataQuality(rule)) {
            return false;
        }
        
        // Data integrity checks
        if (!checkRuleIntegrity(rule)) {
            return false;
        }
        
        // Data consistency checks
        if (!checkRuleConsistency(rule)) {
            return false;
        }
        
        // Data accuracy checks
        if (!checkRuleAccuracy(rule)) {
            return false;
        }
        
        // Data completeness checks
        if (!checkRuleCompleteness(rule)) {
            return false;
        }
        
        // Data freshness checks
        if (!checkRuleFreshness(rule)) {
            return false;
        }
        
        // Data timeliness checks
        if (!checkRuleTimeliness(rule)) {
            return false;
        }
        
        // Store in cache
        String ruleKey = generateRuleKey(rule);
        rulesCache.put(ruleKey, rule);
        
        return true;
    }
    
    private void validateMetricType(String type) {
        if (type == null || type.isEmpty()) {
            throw new IllegalArgumentException("Metric type cannot be null or empty");
        }
        if (!properties.getValidTypes().contains(type)) {
            throw new IllegalArgumentException("Invalid metric type: " + type);
        }
    }
    
    private void validateMetricSubtype(String subtype) {
        if (subtype == null || subtype.isEmpty()) {
            throw new IllegalArgumentException("Metric subtype cannot be null or empty");
        }
        if (!properties.getValidSubtypes().contains(subtype)) {
            throw new IllegalArgumentException("Invalid metric subtype: " + subtype);
        }
    }
    
    private void validateMetricValue(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException("Invalid metric value");
        }
        if (value < properties.getMinValue() || value > properties.getMaxValue()) {
            throw new IllegalArgumentException("Metric value out of range");
        }
    }
    
    private void validateMetricTimestamp(Instant timestamp) {
        if (timestamp == null) {
            throw new IllegalArgumentException("Metric timestamp cannot be null");
        }
        if (timestamp.isAfter(Instant.now().plusSeconds(properties.getMaxFutureTime()))) {
            throw new IllegalArgumentException("Metric timestamp is too far in the future");
        }
        if (timestamp.isBefore(Instant.now().minusSeconds(properties.getMaxPastTime()))) {
            throw new IllegalArgumentException("Metric timestamp is too far in the past");
        }
    }
    
    private void validateMetricTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            throw new IllegalArgumentException("Metric tags cannot be null or empty");
        }
        if (tags.size() > properties.getMaxTags()) {
            throw new IllegalArgumentException("Too many metric tags");
        }
        for (String tag : tags) {
            if (tag == null || tag.isEmpty()) {
                throw new IllegalArgumentException("Metric tag cannot be null or empty");
            }
        }
    }
    
    private boolean checkMetricDataQuality(Metric metric) {
        // Check for null values
        if (metric.getType() == null || metric.getSubtype() == null || 
            metric.getValue() == Double.NaN || metric.getTimestamp() == null || 
            metric.getTags() == null) {
            return false;
        }
        
        // Check for valid values
        if (metric.getValue() < properties.getMinValue() || metric.getValue() > properties.getMaxValue()) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkMetricIntegrity(Metric metric) {
        // Check for duplicate metrics
        String metricKey = generateMetricKey(metric);
        if (metricsCache.containsKey(metricKey)) {
            return false;
        }
        
        // Check for consistency with existing metrics
        List<Metric> relatedMetrics = metricsCache.values()
            .stream()
            .filter(m -> m.getType().equals(metric.getType()) && 
                      m.getSubtype().equals(metric.getSubtype()))
            .collect(Collectors.toList());
        
        if (!relatedMetrics.isEmpty()) {
            double avgValue = relatedMetrics.stream()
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
    
    private boolean checkMetricCompleteness(Metric metric) {
        // Check for required tags
        Set<String> requiredTags = properties.getRequiredTags();
        if (requiredTags != null && !requiredTags.isEmpty()) {
            if (!metric.getTags().containsAll(requiredTags)) {
                return false;
            }
        }
        
        // Check for required fields
        if (metric.getType() == null || metric.getSubtype() == null || 
            metric.getValue() == Double.NaN || metric.getTimestamp() == null || 
            metric.getTags() == null) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkMetricFreshness(Metric metric) {
        Instant now = Instant.now();
        return !metric.getTimestamp().isBefore(now.minusSeconds(properties.getMaxStaleness()));
    }
    
    private boolean checkMetricTimeliness(Metric metric) {
        Instant now = Instant.now();
        return !metric.getTimestamp().isAfter(now.plusSeconds(properties.getMaxFutureTime()));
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
    // These methods follow the same pattern as the metric verification methods
    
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
