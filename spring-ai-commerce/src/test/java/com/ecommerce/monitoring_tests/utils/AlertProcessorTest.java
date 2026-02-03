package com.ecommerce.monitoring_tests.utils;

import com.ecommerce.logistics.monitoring.model.Alert;
import com.ecommerce.logistics.monitoring.model.Metric;
import com.ecommerce.logistics.monitoring.model.MetricThreshold;
import com.ecommerce.logistics.monitoring.utils.AlertProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
class AlertProcessorTest {
    
    private AlertProcessor processor;
    private List<Alert> testAlerts;
    private List<Metric> testMetrics;
    private List<MetricThreshold> testThresholds;
    
    @BeforeEach
    void setUp() {
        processor = new AlertProcessor();
        testAlerts = new ArrayList<>();
        testMetrics = new ArrayList<>();
        testThresholds = new ArrayList<>();
        
        // Create test alerts
        Alert alert1 = new Alert();
        alert1.setType("DELIVERY");
        alert1.setSubtype("SUCCESS_RATE");
        alert1.setSeverity("CRITICAL");
        alert1.setTimestamp(Instant.now());
        alert1.setAcknowledged(false);
        
        Alert alert2 = new Alert();
        alert2.setType("DELIVERY");
        alert2.setSubtype("DELAY");
        alert2.setSeverity("WARNING");
        alert2.setTimestamp(Instant.now().minusSeconds(3600));
        alert2.setAcknowledged(true);
        
        testAlerts.add(alert1);
        testAlerts.add(alert2);
        
        // Create test metrics
        Metric metric1 = new Metric();
        metric1.setType("DELIVERY");
        metric1.setSubtype("SUCCESS_RATE");
        metric1.setValue(85.0);
        metric1.setTimestamp(Instant.now());
        
        Metric metric2 = new Metric();
        metric2.setType("DELIVERY");
        metric2.setSubtype("DELAY");
        metric2.setValue(30.0);
        metric2.setTimestamp(Instant.now().minusSeconds(3600));
        
        testMetrics.add(metric1);
        testMetrics.add(metric2);
        
        // Create test thresholds
        MetricThreshold threshold1 = new MetricThreshold();
        threshold1.setType("DELIVERY");
        threshold1.setSubtype("SUCCESS_RATE");
        threshold1.setValue(90.0);
        threshold1.setComparison("LESS_THAN");
        
        MetricThreshold threshold2 = new MetricThreshold();
        threshold2.setType("DELIVERY");
        threshold2.setSubtype("DELAY");
        threshold2.setValue(25.0);
        threshold2.setComparison("GREATER_THAN");
        
        testThresholds.add(threshold1);
        testThresholds.add(threshold2);
    }
    
    @Test
    void testProcessAlert() {
        Alert result = processor.processAlert(testAlerts.get(0));
        assertNotNull(result);
        assertTrue(result.isAcknowledged());
        assertNotNull(result.getAcknowledgedAt());
    }
    
    @Test
    void testGenerateAlert() {
        Alert result = processor.generateAlert(testMetrics.get(0), testThresholds.get(0));
        assertNotNull(result);
        assertEquals("DELIVERY", result.getType());
        assertEquals("SUCCESS_RATE", result.getSubtype());
        assertEquals("CRITICAL", result.getSeverity());
    }
    
    @Test
    void testProcessMetrics() {
        List<Alert> alerts = processor.processMetrics(testMetrics, testThresholds);
        assertNotNull(alerts);
        assertFalse(alerts.isEmpty());
        assertEquals(2, alerts.size());
    }
    
    @Test
    void testCheckThreshold() {
        boolean result = processor.checkThreshold(testMetrics.get(0), testThresholds.get(0));
        assertTrue(result); // Metric value is below threshold
        
        result = processor.checkThreshold(testMetrics.get(1), testThresholds.get(1));
        assertTrue(result); // Metric value is above threshold
    }
    
    @Test
    void testDetermineSeverity() {
        String severity = processor.determineSeverity(testMetrics.get(0).getValue(), testThresholds.get(0).getValue());
        assertEquals("CRITICAL", severity);
        
        testMetrics.get(0).setValue(88.0);
        severity = processor.determineSeverity(testMetrics.get(0).getValue(), testThresholds.get(0).getValue());
        assertEquals("WARNING", severity);
        
        testMetrics.get(0).setValue(89.0);
        severity = processor.determineSeverity(testMetrics.get(0).getValue(), testThresholds.get(0).getValue());
        assertEquals("INFO", severity);
    }
    
    @Test
    void testGenerateAlertDescription() {
        String description = processor.generateAlertDescription(testMetrics.get(0), testThresholds.get(0));
        assertTrue(description.contains("SUCCESS_RATE"));
        assertTrue(description.contains("85.0"));
        assertTrue(description.contains("90.0"));
    }
    
    @Test
    void testProcessAlerts() {
        List<Alert> processed = processor.processAlerts(testAlerts);
        assertNotNull(processed);
        assertEquals(2, processed.size());
        assertTrue(processed.get(0).isAcknowledged());
        assertFalse(processed.get(1).isAcknowledged());
    }
    
    @Test
    void testAcknowledgeAlert() {
        Alert alert = processor.acknowledgeAlert(testAlerts.get(0), "user1");
        assertNotNull(alert);
        assertTrue(alert.isAcknowledged());
        assertNotNull(alert.getAcknowledgedAt());
        assertEquals("user1", alert.getAcknowledgedBy());
    }
    
    @Test
    void testResolveAlert() {
        Alert alert = processor.resolveAlert(testAlerts.get(0), "user1");
        assertNotNull(alert);
        assertEquals("RESOLVED", alert.getStatus());
        assertNotNull(alert.getResolvedAt());
        assertEquals("user1", alert.getResolvedBy());
    }
    
    @Test
    void testGetAlertStatus() {
        String status = processor.getAlertStatus(testAlerts.get(0));
        assertEquals("ACTIVE", status);
        
        testAlerts.get(0).setAcknowledged(true);
        status = processor.getAlertStatus(testAlerts.get(0));
        assertEquals("ACKNOWLEDGED", status);
    }
    
    @Test
    void testGetAlertSeverity() {
        String severity = processor.getAlertSeverity(testAlerts.get(0));
        assertEquals("CRITICAL", severity);
        
        testAlerts.get(0).setSeverity("WARNING");
        severity = processor.getAlertSeverity(testAlerts.get(0));
        assertEquals("WARNING", severity);
    }
    
    @Test
    void testGetAlertType() {
        String type = processor.getAlertType(testAlerts.get(0));
        assertEquals("DELIVERY", type);
        
        testAlerts.get(0).setType("ROUTE");
        type = processor.getAlertType(testAlerts.get(0));
        assertEquals("ROUTE", type);
    }
    
    @Test
    void testGetAlertSubtype() {
        String subtype = processor.getAlertSubtype(testAlerts.get(0));
        assertEquals("SUCCESS_RATE", subtype);
        
        testAlerts.get(0).setSubtype("DELAY");
        subtype = processor.getAlertSubtype(testAlerts.get(0));
        assertEquals("DELAY", subtype);
    }
    
    @Test
    void testGetAlertMetadata() {
        Map<String, Object> metadata = processor.getAlertMetadata(testAlerts.get(0));
        assertNotNull(metadata);
        assertTrue(metadata.containsKey("type"));
        assertTrue(metadata.containsKey("subtype"));
        assertTrue(metadata.containsKey("severity"));
    }
    
    @Test
    void testGetAlertTimestamp() {
        Instant timestamp = processor.getAlertTimestamp(testAlerts.get(0));
        assertNotNull(timestamp);
        assertTrue(timestamp.isBefore(Instant.now()));
    }
    
    @Test
    void testGetAlertAcknowledgedBy() {
        String user = processor.getAlertAcknowledgedBy(testAlerts.get(0));
        assertNull(user);
        
        testAlerts.get(0).setAcknowledgedBy("user1");
        user = processor.getAlertAcknowledgedBy(testAlerts.get(0));
        assertEquals("user1", user);
    }
    
    @Test
    void testGetAlertAcknowledgedAt() {
        Instant timestamp = processor.getAlertAcknowledgedAt(testAlerts.get(0));
        assertNull(timestamp);
        
        testAlerts.get(0).setAcknowledgedAt(Instant.now());
        timestamp = processor.getAlertAcknowledgedAt(testAlerts.get(0));
        assertNotNull(timestamp);
    }
    
    @Test
    void testGetAlertResolvedBy() {
        String user = processor.getAlertResolvedBy(testAlerts.get(0));
        assertNull(user);
        
        testAlerts.get(0).setResolvedBy("user1");
        user = processor.getAlertResolvedBy(testAlerts.get(0));
        assertEquals("user1", user);
    }
    
    @Test
    void testGetAlertResolvedAt() {
        Instant timestamp = processor.getAlertResolvedAt(testAlerts.get(0));
        assertNull(timestamp);
        
        testAlerts.get(0).setResolvedAt(Instant.now());
        timestamp = processor.getAlertResolvedAt(testAlerts.get(0));
        assertNotNull(timestamp);
    }
    
    @Test
    void testGetAlertDescription() {
        String description = processor.getAlertDescription(testAlerts.get(0));
        assertNotNull(description);
        assertTrue(description.contains("SUCCESS_RATE"));
        assertTrue(description.contains("CRITICAL"));
    }
    
    @Test
    void testGetAlertSource() {
        String source = processor.getAlertSource(testAlerts.get(0));
        assertNotNull(source);
        assertEquals("DELIVERY", source);
    }
    
    @Test
    void testGetAlertTag() {
        String tag = processor.getAlertTag(testAlerts.get(0));
        assertNotNull(tag);
        assertEquals("SUCCESS_RATE", tag);
    }
    
    @Test
    void testGetAlertValue() {
        double value = processor.getAlertValue(testAlerts.get(0));
        assertNotNull(value);
        assertEquals(85.0, value, 0.001);
    }
    
    @Test
    void testGetAlertThreshold() {
        double threshold = processor.getAlertThreshold(testAlerts.get(0));
        assertNotNull(threshold);
        assertEquals(90.0, threshold, 0.001);
    }
    
    @Test
    void testGetAlertComparison() {
        String comparison = processor.getAlertComparison(testAlerts.get(0));
        assertNotNull(comparison);
        assertEquals("LESS_THAN", comparison);
    }
    
    @Test
    void testGetAlertUnit() {
        String unit = processor.getAlertUnit(testAlerts.get(0));
        assertNotNull(unit);
        assertEquals("%", unit);
    }
    
    @Test
    void testGetAlertDuration() {
        long duration = processor.getAlertDuration(testAlerts.get(0));
        assertNotNull(duration);
        assertTrue(duration >= 0);
    }
    
    @Test
    void testGetAlertFrequency() {
        long frequency = processor.getAlertFrequency(testAlerts);
        assertNotNull(frequency);
        assertTrue(frequency > 0);
    }
    
    @Test
    void testGetAlertTrend() {
        double trend = processor.getAlertTrend(testAlerts);
        assertNotNull(trend);
        assertTrue(trend < 0); // Negative trend as values are decreasing
    }
    
    @Test
    void testGetAlertPattern() {
        String pattern = processor.getAlertPattern(testAlerts);
        assertNotNull(pattern);
        assertTrue(pattern.contains("SUCCESS_RATE"));
    }
    
    @Test
    void testGetAlertCorrelation() {
        double correlation = processor.getAlertCorrelation(testAlerts);
        assertNotNull(correlation);
        assertTrue(correlation >= -1 && correlation <= 1);
    }
    
    @Test
    void testGetAlertDistribution() {
        Map<String, Long> distribution = processor.getAlertDistribution(testAlerts);
        assertNotNull(distribution);
        assertTrue(distribution.containsKey("CRITICAL"));
        assertTrue(distribution.containsKey("WARNING"));
    }
    
    @Test
    void testGetAlertStatistics() {
        Map<String, Double> stats = processor.getAlertStatistics(testAlerts);
        assertNotNull(stats);
        assertTrue(stats.containsKey("average"));
        assertTrue(stats.containsKey("min"));
        assertTrue(stats.containsKey("max"));
    }
    
    @Test
    void testGetAlertAnomalies() {
        List<Alert> anomalies = processor.getAlertAnomalies(testAlerts);
        assertNotNull(anomalies);
        assertFalse(anomalies.isEmpty());
    }
    
    @Test
    void testGetAlertForecast() {
        List<Alert> forecast = processor.getAlertForecast(testAlerts);
        assertNotNull(forecast);
        assertFalse(forecast.isEmpty());
    }
    
    @Test
    void testGetAlertRecommendations() {
        List<String> recommendations = processor.getAlertRecommendations(testAlerts.get(0));
        assertNotNull(recommendations);
        assertFalse(recommendations.isEmpty());
    }
    
    @Test
    void testGetAlertActions() {
        List<String> actions = processor.getAlertActions(testAlerts.get(0));
        assertNotNull(actions);
        assertFalse(actions.isEmpty());
    }
    
    @Test
    void testGetAlertPriority() {
        int priority = processor.getAlertPriority(testAlerts.get(0));
        assertNotNull(priority);
        assertTrue(priority >= 1 && priority <= 5);
    }
    
    @Test
    void testGetAlertImpact() {
        double impact = processor.getAlertImpact(testAlerts.get(0));
        assertNotNull(impact);
        assertTrue(impact >= 0 && impact <= 1);
    }
    
    @Test
    void testGetAlertRisk() {
        double risk = processor.getAlertRisk(testAlerts.get(0));
        assertNotNull(risk);
        assertTrue(risk >= 0 && risk <= 1);
    }
    
    @Test
    void testGetAlertConfidence() {
        double confidence = processor.getAlertConfidence(testAlerts.get(0));
        assertNotNull(confidence);
        assertTrue(confidence >= 0 && confidence <= 1);
    }
    
    @Test
    void testGetAlertUncertainty() {
        double uncertainty = processor.getAlertUncertainty(testAlerts.get(0));
        assertNotNull(uncertainty);
        assertTrue(uncertainty >= 0 && uncertainty <= 1);
    }
    
    @Test
    void testGetAlertLikelihood() {
        double likelihood = processor.getAlertLikelihood(testAlerts.get(0));
        assertNotNull(likelihood);
        assertTrue(likelihood >= 0 && likelihood <= 1);
    }
    
    @Test
    void testGetAlertProbability() {
        double probability = processor.getAlertProbability(testAlerts.get(0));
        assertNotNull(probability);
        assertTrue(probability >= 0 && probability <= 1);
    }
    
    @Test
    void testGetAlertSeverityLevel() {
        int level = processor.getAlertSeverityLevel(testAlerts.get(0));
        assertNotNull(level);
        assertTrue(level >= 1 && level <= 5);
    }
    
    @Test
    void testGetAlertCriticality() {
        double criticality = processor.getAlertCriticality(testAlerts.get(0));
        assertNotNull(criticality);
        assertTrue(criticality >= 0 && criticality <= 1);
    }
    
    @Test
    void testGetAlertUrgency() {
        double urgency = processor.getAlertUrgency(testAlerts.get(0));
        assertNotNull(urgency);
        assertTrue(urgency >= 0 && urgency <= 1);
    }
    
    @Test
    void testGetAlertImportance() {
        double importance = processor.getAlertImportance(testAlerts.get(0));
        assertNotNull(importance);
        assertTrue(importance >= 0 && importance <= 1);
    }
    
    @Test
    void testGetAlertRelevance() {
        double relevance = processor.getAlertRelevance(testAlerts.get(0));
        assertNotNull(relevance);
        assertTrue(relevance >= 0 && relevance <= 1);
    }
    
    @Test
    void testGetAlertImpactScore() {
        double score = processor.getAlertImpactScore(testAlerts.get(0));
        assertNotNull(score);
        assertTrue(score >= 0 && score <= 100);
    }
    
    @Test
    void testGetAlertRiskScore() {
        double score = processor.getAlertRiskScore(testAlerts.get(0));
        assertNotNull(score);
        assertTrue(score >= 0 && score <= 100);
    }
    
    @Test
    void testGetAlertPriorityScore() {
        double score = processor.getAlertPriorityScore(testAlerts.get(0));
        assertNotNull(score);
        assertTrue(score >= 0 && score <= 100);
    }
    
    @Test
    void testGetAlertCriticalityScore() {
        double score = processor.getAlertCriticalityScore(testAlerts.get(0));
        assertNotNull(score);
        assertTrue(score >= 0 && score <= 100);
    }
    
    @Test
    void testGetAlertUrgencyScore() {
        double score = processor.getAlertUrgencyScore(testAlerts.get(0));
        assertNotNull(score);
        assertTrue(score >= 0 && score <= 100);
    }
    
    @Test
    void testGetAlertImportanceScore() {
        double score = processor.getAlertImportanceScore(testAlerts.get(0));
        assertNotNull(score);
        assertTrue(score >= 0 && score <= 100);
    }
    
    @Test
    void testGetAlertRelevanceScore() {
        double score = processor.getAlertRelevanceScore(testAlerts.get(0));
        assertNotNull(score);
        assertTrue(score >= 0 && score <= 100);
    }
}
