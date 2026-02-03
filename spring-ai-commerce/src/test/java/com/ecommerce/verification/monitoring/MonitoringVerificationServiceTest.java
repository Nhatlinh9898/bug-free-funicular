package com.ecommerce.verification.monitoring;

import com.ecommerce.logistics.monitoring.model.Metric;
import com.ecommerce.logistics.monitoring.model.Alert;
import com.ecommerce.logistics.monitoring.model.MetricThreshold;
import com.ecommerce.logistics.monitoring.model.AlertRule;
import com.ecommerce.logistics.monitoring.config.MonitoringProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class MonitoringVerificationServiceTest {
    
    @Autowired
    private MonitoringVerificationService verificationService;
    
    @Autowired
    private MonitoringProperties properties;
    
    private Metric validMetric;
    private Metric invalidMetric;
    private Alert validAlert;
    private Alert invalidAlert;
    private MetricThreshold validThreshold;
    private MetricThreshold invalidThreshold;
    private AlertRule validRule;
    private AlertRule invalidRule;
    
    @BeforeEach
    void setUp() {
        // Valid data
        validMetric = createMetric("DELIVERY", "SUCCESS_RATE", 95.0);
        validAlert = createAlert("DELIVERY", "SUCCESS_RATE", "CRITICAL");
        validThreshold = createThreshold("DELIVERY", "SUCCESS_RATE", 90.0, "LESS_THAN");
        validRule = createRule("DELIVERY", "SUCCESS_RATE", 90.0, "LESS_THAN");
        
        // Invalid data
        invalidMetric = createMetric("INVALID", "INVALID", -1.0);
        invalidAlert = createAlert("INVALID", "INVALID", "INVALID");
        invalidThreshold = createThreshold("INVALID", "INVALID", -1.0, "INVALID");
        invalidRule = createRule("INVALID", "INVALID", -1.0, "INVALID");
    }
    
    private Metric createMetric(String type, String subtype, double value) {
        Metric metric = new Metric();
        metric.setType(type);
        metric.setSubtype(subtype);
        metric.setValue(value);
        metric.setTimestamp(Instant.now());
        metric.setTags(List.of("high_priority", "production"));
        return metric;
    }
    
    private Alert createAlert(String type, String subtype, String severity) {
        Alert alert = new Alert();
        alert.setType(type);
        alert.setSubtype(subtype);
        alert.setSeverity(severity);
        alert.setTimestamp(Instant.now());
        alert.setTags(List.of("high_priority", "production"));
        return alert;
    }
    
    private MetricThreshold createThreshold(String type, String subtype, double value, String comparison) {
        MetricThreshold threshold = new MetricThreshold();
        threshold.setType(type);
        threshold.setSubtype(subtype);
        threshold.setValue(value);
        threshold.setComparison(comparison);
        threshold.setTags(List.of("high_priority", "production"));
        return threshold;
    }
    
    private AlertRule createRule(String type, String subtype, double value, String comparison) {
        AlertRule rule = new AlertRule();
        rule.setType(type);
        rule.setSubtype(subtype);
        rule.setThreshold(value);
        rule.setComparison(comparison);
        rule.setTags(List.of("high_priority", "production"));
        return rule;
    }
    
    @Test
    void testValidMetricVerification() {
        assertTrue(verificationService.verifyMetric(validMetric));
        
        List<Metric> metrics = verificationService.getMetricsCache();
        assertNotNull(metrics);
        assertFalse(metrics.isEmpty());
        
        Map<String, Metric> cache = verificationService.getMetricsCacheMap();
        assertNotNull(cache);
        assertFalse(cache.isEmpty());
    }
    
    @Test
    void testInvalidMetricVerification() {
        assertFalse(verificationService.verifyMetric(invalidMetric));
        
        List<Metric> metrics = verificationService.getMetricsCache();
        assertNotNull(metrics);
        assertTrue(metrics.isEmpty());
        
        Map<String, Metric> cache = verificationService.getMetricsCacheMap();
        assertNotNull(cache);
        assertTrue(cache.isEmpty());
    }
    
    @Test
    void testValidAlertVerification() {
        assertTrue(verificationService.verifyAlert(validAlert));
        
        List<Alert> alerts = verificationService.getAlertsCache();
        assertNotNull(alerts);
        assertFalse(alerts.isEmpty());
        
        Map<String, Alert> cache = verificationService.getAlertsCacheMap();
        assertNotNull(cache);
        assertFalse(cache.isEmpty());
    }
    
    @Test
    void testInvalidAlertVerification() {
        assertFalse(verificationService.verifyAlert(invalidAlert));
        
        List<Alert> alerts = verificationService.getAlertsCache();
        assertNotNull(alerts);
        assertTrue(alerts.isEmpty());
        
        Map<String, Alert> cache = verificationService.getAlertsCacheMap();
        assertNotNull(cache);
        assertTrue(cache.isEmpty());
    }
    
    @Test
    void testValidThresholdVerification() {
        assertTrue(verificationService.verifyThreshold(validThreshold));
        
        List<MetricThreshold> thresholds = verificationService.getThresholdsCache();
        assertNotNull(thresholds);
        assertFalse(thresholds.isEmpty());
        
        Map<String, MetricThreshold> cache = verificationService.getThresholdsCacheMap();
        assertNotNull(cache);
        assertFalse(cache.isEmpty());
    }
    
    @Test
    void testInvalidThresholdVerification() {
        assertFalse(verificationService.verifyThreshold(invalidThreshold));
        
        List<MetricThreshold> thresholds = verificationService.getThresholdsCache();
        assertNotNull(thresholds);
        assertTrue(thresholds.isEmpty());
        
        Map<String, MetricThreshold> cache = verificationService.getThresholdsCacheMap();
        assertNotNull(cache);
        assertTrue(cache.isEmpty());
    }
    
    @Test
    void testValidRuleVerification() {
        assertTrue(verificationService.verifyRule(validRule));
        
        List<AlertRule> rules = verificationService.getRulesCache();
        assertNotNull(rules);
        assertFalse(rules.isEmpty());
        
        Map<String, AlertRule> cache = verificationService.getRulesCacheMap();
        assertNotNull(cache);
        assertFalse(cache.isEmpty());
    }
    
    @Test
    void testInvalidRuleVerification() {
        assertFalse(verificationService.verifyRule(invalidRule));
        
        List<AlertRule> rules = verificationService.getRulesCache();
        assertNotNull(rules);
        assertTrue(rules.isEmpty());
        
        Map<String, AlertRule> cache = verificationService.getRulesCacheMap();
        assertNotNull(cache);
        assertTrue(cache.isEmpty());
    }
    
    @Test
    void testBulkVerification() {
        List<Metric> metrics = createBulkMetrics(1000);
        assertTrue(verificationService.verifyMetrics(metrics));
        
        List<Alert> alerts = createBulkAlerts(1000);
        assertTrue(verificationService.verifyAlerts(alerts));
        
        List<MetricThreshold> thresholds = createBulkThresholds(1000);
        assertTrue(verificationService.verifyThresholds(thresholds));
        
        List<AlertRule> rules = createBulkRules(1000);
        assertTrue(verificationService.verifyRules(rules));
    }
    
    @Test
    void testCacheOperations() {
        List<Metric> metrics = createBulkMetrics(1000);
        verificationService.verifyMetrics(metrics);
        
        List<Alert> alerts = createBulkAlerts(1000);
        verificationService.verifyAlerts(alerts);
        
        List<MetricThreshold> thresholds = createBulkThresholds(1000);
        verificationService.verifyThresholds(thresholds);
        
        List<AlertRule> rules = createBulkRules(1000);
        verificationService.verifyRules(rules);
        
        verificationService.clearCache();
        
        assertTrue(verificationService.getMetricsCache().isEmpty());
        assertTrue(verificationService.getAlertsCache().isEmpty());
        assertTrue(verificationService.getThresholdsCache().isEmpty());
        assertTrue(verificationService.getRulesCache().isEmpty());
    }
    
    @Test
    void testOldDataCleanup() {
        List<Metric> oldMetrics = createOldMetrics(1000);
        verificationService.verifyMetrics(oldMetrics);
        
        List<Alert> oldAlerts = createOldAlerts(1000);
        verificationService.verifyAlerts(oldAlerts);
        
        List<MetricThreshold> oldThresholds = createOldThresholds(1000);
        verificationService.verifyThresholds(oldThresholds);
        
        List<AlertRule> oldRules = createOldRules(1000);
        verificationService.verifyRules(oldRules);
        
        verificationService.cleanupOldData();
        
        assertTrue(verificationService.getMetricsCache().isEmpty());
        assertTrue(verificationService.getAlertsCache().isEmpty());
        assertTrue(verificationService.getThresholdsCache().isEmpty());
        assertTrue(verificationService.getRulesCache().isEmpty());
    }
    
    private List<Metric> createBulkMetrics(int count) {
        List<Metric> metrics = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Metric metric = createMetric("DELIVERY", "SUCCESS_RATE", 95.0 + (i % 10) / 10.0);
            metrics.add(metric);
        }
        return metrics;
    }
    
    private List<Metric> createOldMetrics(int count) {
        List<Metric> metrics = new ArrayList<>();
        Instant now = Instant.now();
        for (int i = 0; i < count; i++) {
            Metric metric = createMetric("DELIVERY", "SUCCESS_RATE", 95.0 + (i % 10) / 10.0);
            metric.setTimestamp(now.minus(30, ChronoUnit.DAYS));
            metrics.add(metric);
        }
        return metrics;
    }
    
    // Similar bulk creation methods for alerts, thresholds, and rules
}
