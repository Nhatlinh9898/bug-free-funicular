package com.ecommerce.verification.monitoring.security;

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
import java.util.regex.Pattern;

@Service
@Validated
public class MonitoringSecurityService {
    
    @Autowired
    private MonitoringProperties properties;
    
    private final Map<String, Metric> metricsCache = new ConcurrentHashMap<>();
    private final Map<String, Alert> alertsCache = new ConcurrentHashMap<>();
    private final Map<String, MetricThreshold> thresholdsCache = new ConcurrentHashMap<>();
    private final Map<String, AlertRule> rulesCache = new ConcurrentHashMap<>();
    
    private final Pattern sensitiveDataPattern = Pattern.compile(properties.getSecurity().getSensitiveDataPattern());
    private final Pattern invalidCharsPattern = Pattern.compile(properties.getSecurity().getInvalidCharsPattern());
    
    public boolean verifyMetricSecurity(Metric metric) {
        if (metric == null) {
            throw new IllegalArgumentException("Metric cannot be null");
        }
        
        // Security validation
        validateMetricType(metric.getType());
        validateMetricSubtype(metric.getSubtype());
        validateMetricValue(metric.getValue());
        validateMetricTimestamp(metric.getTimestamp());
        validateMetricTags(metric.getTags());
        
        // Security checks
        if (!checkMetricDataIntegrity(metric)) {
            return false;
        }
        
        if (!checkMetricAccessControl(metric)) {
            return false;
        }
        
        if (!checkMetricDataEncryption(metric)) {
            return false;
        }
        
        if (!checkMetricAuditTrail(metric)) {
            return false;
        }
        
        if (!checkMetricThreatDetection(metric)) {
            return false;
        }
        
        // Store in cache
        String metricKey = generateMetricKey(metric);
        metricsCache.put(metricKey, metric);
        
        return true;
    }
    
    public boolean verifyAlertSecurity(Alert alert) {
        if (alert == null) {
            throw new IllegalArgumentException("Alert cannot be null");
        }
        
        // Security validation
        validateAlertType(alert.getType());
        validateAlertSubtype(alert.getSubtype());
        validateAlertSeverity(alert.getSeverity());
        validateAlertTimestamp(alert.getTimestamp());
        validateAlertTags(alert.getTags());
        
        // Security checks
        if (!checkAlertDataIntegrity(alert)) {
            return false;
        }
        
        if (!checkAlertAccessControl(alert)) {
            return false;
        }
        
        if (!checkAlertDataEncryption(alert)) {
            return false;
        }
        
        if (!checkAlertAuditTrail(alert)) {
            return false;
        }
        
        if (!checkAlertThreatDetection(alert)) {
            return false;
        }
        
        // Store in cache
        String alertKey = generateAlertKey(alert);
        alertsCache.put(alertKey, alert);
        
        return true;
    }
    
    public boolean verifyThresholdSecurity(MetricThreshold threshold) {
        if (threshold == null) {
            throw new IllegalArgumentException("Threshold cannot be null");
        }
        
        // Security validation
        validateThresholdType(threshold.getType());
        validateThresholdSubtype(threshold.getSubtype());
        validateThresholdValue(threshold.getValue());
        validateThresholdComparison(threshold.getComparison());
        validateThresholdTags(threshold.getTags());
        
        // Security checks
        if (!checkThresholdDataIntegrity(threshold)) {
            return false;
        }
        
        if (!checkThresholdAccessControl(threshold)) {
            return false;
        }
        
        if (!checkThresholdDataEncryption(threshold)) {
            return false;
        }
        
        if (!checkThresholdAuditTrail(threshold)) {
            return false;
        }
        
        if (!checkThresholdThreatDetection(threshold)) {
            return false;
        }
        
        // Store in cache
        String thresholdKey = generateThresholdKey(threshold);
        thresholdsCache.put(thresholdKey, threshold);
        
        return true;
    }
    
    public boolean verifyRuleSecurity(AlertRule rule) {
        if (rule == null) {
            throw new IllegalArgumentException("Rule cannot be null");
        }
        
        // Security validation
        validateRuleType(rule.getType());
        validateRuleSubtype(rule.getSubtype());
        validateRuleThreshold(rule.getThreshold());
        validateRuleComparison(rule.getComparison());
        validateRuleTags(rule.getTags());
        
        // Security checks
        if (!checkRuleDataIntegrity(rule)) {
            return false;
        }
        
        if (!checkRuleAccessControl(rule)) {
            return false;
        }
        
        if (!checkRuleDataEncryption(rule)) {
            return false;
        }
        
        if (!checkRuleAuditTrail(rule)) {
            return false;
        }
        
        if (!checkRuleThreatDetection(rule)) {
            return false;
        }
        
        // Store in cache
        String ruleKey = generateRuleKey(rule);
        rulesCache.put(ruleKey, rule);
        
        return true;
    }
    
    private boolean checkMetricDataIntegrity(Metric metric) {
        // Check for sensitive data
        if (metric.getTags() != null) {
            for (String tag : metric.getTags()) {
                if (sensitiveDataPattern.matcher(tag).find()) {
                    return false;
                }
            }
        }
        
        // Check for invalid characters
        if (invalidCharsPattern.matcher(metric.getType()).find() ||
            invalidCharsPattern.matcher(metric.getSubtype()).find()) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkAlertDataIntegrity(Alert alert) {
        // Check for sensitive data
        if (alert.getTags() != null) {
            for (String tag : alert.getTags()) {
                if (sensitiveDataPattern.matcher(tag).find()) {
                    return false;
                }
            }
        }
        
        // Check for invalid characters
        if (invalidCharsPattern.matcher(alert.getType()).find() ||
            invalidCharsPattern.matcher(alert.getSubtype()).find()) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkMetricAccessControl(Metric metric) {
        // Check access permissions
        if (!properties.getSecurity().getAllowedTypes().contains(metric.getType())) {
            return false;
        }
        
        // Check access time restrictions
        Instant now = Instant.now();
        if (metric.getTimestamp().isAfter(now.plusSeconds(properties.getSecurity().getMaxFutureAccessTime())) ||
            metric.getTimestamp().isBefore(now.minusSeconds(properties.getSecurity().getMaxPastAccessTime()))) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkAlertAccessControl(Alert alert) {
        // Check access permissions
        if (!properties.getSecurity().getAllowedTypes().contains(alert.getType())) {
            return false;
        }
        
        // Check access time restrictions
        Instant now = Instant.now();
        if (alert.getTimestamp().isAfter(now.plusSeconds(properties.getSecurity().getMaxFutureAccessTime())) ||
            alert.getTimestamp().isBefore(now.minusSeconds(properties.getSecurity().getMaxPastAccessTime()))) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkMetricDataEncryption(Metric metric) {
        // Check encryption status
        if (metric.getTags() != null && metric.getTags().contains("encrypted") &&
            !metric.getTags().contains("decrypted")) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkAlertDataEncryption(Alert alert) {
        // Check encryption status
        if (alert.getTags() != null && alert.getTags().contains("encrypted") &&
            !alert.getTags().contains("decrypted")) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkMetricAuditTrail(Metric metric) {
        // Check audit trail
        if (metric.getTags() == null || !metric.getTags().contains("audited")) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkAlertAuditTrail(Alert alert) {
        // Check audit trail
        if (alert.getTags() == null || !alert.getTags().contains("audited")) {
            return false;
        }
        
        return true;
    }
    
    private boolean checkMetricThreatDetection(Metric metric) {
        // Check for suspicious patterns
        if (metric.getTags() != null) {
            for (String tag : metric.getTags()) {
                if (properties.getSecurity().getThreatPatterns().stream()
                    .anyMatch(pattern -> pattern.matcher(tag).find())) {
                    return false;
                }
            }
        }
        
        return true;
    }
    
    private boolean checkAlertThreatDetection(Alert alert) {
        // Check for suspicious patterns
        if (alert.getTags() != null) {
            for (String tag : alert.getTags()) {
                if (properties.getSecurity().getThreatPatterns().stream()
                    .anyMatch(pattern -> pattern.matcher(tag).find())) {
                    return false;
                }
            }
        }
        
        return true;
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
