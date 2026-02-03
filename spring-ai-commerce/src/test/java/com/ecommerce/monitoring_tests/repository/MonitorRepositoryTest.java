package com.ecommerce.monitoring_tests.repository;

import com.ecommerce.logistics.monitoring.model.Metric;
import com.ecommerce.logistics.monitoring.model.Alert;
import com.ecommerce.logistics.monitoring.model.MetricThreshold;
import com.ecommerce.logistics.monitoring.model.AlertRule;
import com.ecommerce.logistics.monitoring.repository.MonitorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@DataJpaTest
public class MonitorRepositoryTest {
    
    @Autowired
    private MonitorRepository repository;
    
    private Metric testMetric;
    private Alert testAlert;
    private MetricThreshold testThreshold;
    private AlertRule testRule;
    
    @BeforeEach
    void setUp() {
        // Create test metric
        testMetric = new Metric();
        testMetric.setType("DELIVERY");
        testMetric.setSubtype("SUCCESS_RATE");
        testMetric.setValue(95.0);
        testMetric.setTimestamp(Instant.now());
        
        // Create test alert
        testAlert = new Alert();
        testAlert.setType("DELIVERY");
        testAlert.setSubtype("SUCCESS_RATE");
        testAlert.setSeverity("CRITICAL");
        testAlert.setTimestamp(Instant.now());
        
        // Create test threshold
        testThreshold = new MetricThreshold();
        testThreshold.setType("DELIVERY");
        testThreshold.setSubtype("SUCCESS_RATE");
        testThreshold.setValue(90.0);
        testThreshold.setComparison("LESS_THAN");
        
        // Create test rule
        testRule = new AlertRule();
        testRule.setType("DELIVERY");
        testRule.setSubtype("SUCCESS_RATE");
        testRule.setThreshold(90.0);
        testRule.setComparison("LESS_THAN");
    }
    
    @Test
    void testBasicOperations() {
        // Test metric operations
        Metric savedMetric = repository.saveMetric(testMetric);
        assertNotNull(savedMetric);
        assertNotNull(savedMetric.getId());
        
        Optional<Metric> foundMetric = repository.findMetricById(savedMetric.getId());
        assertTrue(foundMetric.isPresent());
        assertEquals(savedMetric, foundMetric.get());
        
        repository.deleteMetric(savedMetric.getId());
        assertFalse(repository.findMetricById(savedMetric.getId()).isPresent());
        
        // Test alert operations
        Alert savedAlert = repository.saveAlert(testAlert);
        assertNotNull(savedAlert);
        assertNotNull(savedAlert.getId());
        
        Optional<Alert> foundAlert = repository.findAlertById(savedAlert.getId());
        assertTrue(foundAlert.isPresent());
        assertEquals(savedAlert, foundAlert.get());
        
        repository.deleteAlert(savedAlert.getId());
        assertFalse(repository.findAlertById(savedAlert.getId()).isPresent());
        
        // Test threshold operations
        MetricThreshold savedThreshold = repository.saveThreshold(testThreshold);
        assertNotNull(savedThreshold);
        assertNotNull(savedThreshold.getId());
        
        Optional<MetricThreshold> foundThreshold = repository.findThresholdById(savedThreshold.getId());
        assertTrue(foundThreshold.isPresent());
        assertEquals(savedThreshold, foundThreshold.get());
        
        repository.deleteThreshold(savedThreshold.getId());
        assertFalse(repository.findThresholdById(savedThreshold.getId()).isPresent());
        
        // Test rule operations
        AlertRule savedRule = repository.saveRule(testRule);
        assertNotNull(savedRule);
        assertNotNull(savedRule.getId());
        
        Optional<AlertRule> foundRule = repository.findRuleById(savedRule.getId());
        assertTrue(foundRule.isPresent());
        assertEquals(savedRule, foundRule.get());
        
        repository.deleteRule(savedRule.getId());
        assertFalse(repository.findRuleById(savedRule.getId()).isPresent());
    }
    
    @Test
    void testFindByTypeAndSubtype() {
        repository.saveMetric(testMetric);
        repository.saveAlert(testAlert);
        repository.saveThreshold(testThreshold);
        repository.saveRule(testRule);
        
        List<Metric> metrics = repository.findMetricsByTypeAndSubtype("DELIVERY", "SUCCESS_RATE");
        assertNotNull(metrics);
        assertFalse(metrics.isEmpty());
        
        List<Alert> alerts = repository.findAlertsByTypeAndSubtype("DELIVERY", "SUCCESS_RATE");
        assertNotNull(alerts);
        assertFalse(alerts.isEmpty());
        
        List<MetricThreshold> thresholds = repository.findThresholdsByTypeAndSubtype("DELIVERY", "SUCCESS_RATE");
        assertNotNull(thresholds);
        assertFalse(thresholds.isEmpty());
        
        List<AlertRule> rules = repository.findRulesByTypeAndSubtype("DELIVERY", "SUCCESS_RATE");
        assertNotNull(rules);
        assertFalse(rules.isEmpty());
    }
    
    @Test
    void testFindByTimestampRange() {
        Instant start = Instant.now().minusSeconds(3600);
        Instant end = Instant.now();
        
        repository.saveMetric(testMetric);
        repository.saveAlert(testAlert);
        
        List<Metric> metrics = repository.findMetricsByTimestampBetween(start, end);
        assertNotNull(metrics);
        assertFalse(metrics.isEmpty());
        
        List<Alert> alerts = repository.findAlertsByTimestampBetween(start, end);
        assertNotNull(alerts);
        assertFalse(alerts.isEmpty());
    }
    
    @Test
    void testFindByValueRange() {
        repository.saveMetric(testMetric);
        List<Metric> metrics = repository.findMetricsByValueBetween(90.0, 100.0);
        assertNotNull(metrics);
        assertFalse(metrics.isEmpty());
    }
    
    @Test
    void testFindBySeverity() {
        repository.saveAlert(testAlert);
        List<Alert> alerts = repository.findAlertsBySeverity("CRITICAL");
        assertNotNull(alerts);
        assertFalse(alerts.isEmpty());
    }
    
    @Test
    void testFindByStatus() {
        repository.saveMetric(testMetric);
        repository.saveAlert(testAlert);
        repository.saveThreshold(testThreshold);
        repository.saveRule(testRule);
        
        List<Metric> metrics = repository.findMetricsByStatus("ACTIVE");
        assertNotNull(metrics);
        assertFalse(metrics.isEmpty());
        
        List<Alert> alerts = repository.findAlertsByStatus("ACTIVE");
        assertNotNull(alerts);
        assertFalse(alerts.isEmpty());
    }
    
    @Test
    void testFindByTag() {
        testMetric.setTag("high_priority");
        testAlert.setTag("high_priority");
        testThreshold.setTag("high_priority");
        testRule.setTag("high_priority");
        
        repository.saveMetric(testMetric);
        repository.saveAlert(testAlert);
        repository.saveThreshold(testThreshold);
        repository.saveRule(testRule);
        
        List<Metric> metrics = repository.findMetricsByTag("high_priority");
        assertNotNull(metrics);
        assertFalse(metrics.isEmpty());
        
        List<Alert> alerts = repository.findAlertsByTag("high_priority");
        assertNotNull(alerts);
        assertFalse(alerts.isEmpty());
    }
    
    @Test
    void testGetStatistics() {
        repository.saveMetric(testMetric);
        repository.saveAlert(testAlert);
        repository.saveThreshold(testThreshold);
        repository.saveRule(testRule);
        
        Map<String, Object> metricStats = repository.getMetricStatistics("DELIVERY");
        assertNotNull(metricStats);
        assertTrue(metricStats.containsKey("count"));
        assertTrue(metricStats.containsKey("average"));
        
        Map<String, Object> alertStats = repository.getAlertStatistics("DELIVERY");
        assertNotNull(alertStats);
        assertTrue(alertStats.containsKey("count"));
        assertTrue(alertStats.containsKey("severity_distribution"));
    }
    
    @Test
    void testGetTrend() {
        repository.saveMetric(testMetric);
        repository.saveAlert(testAlert);
        
        List<Map<String, Object>> metricTrend = repository.getMetricTrend("DELIVERY", "SUCCESS_RATE");
        assertNotNull(metricTrend);
        assertFalse(metricTrend.isEmpty());
        
        List<Map<String, Object>> alertTrend = repository.getAlertTrend("DELIVERY", "SUCCESS_RATE");
        assertNotNull(alertTrend);
        assertFalse(alertTrend.isEmpty());
    }
    
    @Test
    void testGetDistribution() {
        repository.saveMetric(testMetric);
        repository.saveAlert(testAlert);
        
        List<Map<String, Object>> metricDist = repository.getMetricDistribution("DELIVERY");
        assertNotNull(metricDist);
        assertFalse(metricDist.isEmpty());
        
        List<Map<String, Object>> alertDist = repository.getAlertDistribution("DELIVERY");
        assertNotNull(alertDist);
        assertFalse(alertDist.isEmpty());
    }
    
    @Test
    void testGetCorrelation() {
        repository.saveMetric(testMetric);
        repository.saveAlert(testAlert);
        
        Map<String, Double> metricCorr = repository.getMetricCorrelation("DELIVERY");
        assertNotNull(metricCorr);
        assertFalse(metricCorr.isEmpty());
        
        Map<String, Double> alertCorr = repository.getAlertCorrelation("DELIVERY");
        assertNotNull(alertCorr);
        assertFalse(alertCorr.isEmpty());
    }
    
    @Test
    void testGetAnomalies() {
        repository.saveMetric(testMetric);
        repository.saveAlert(testAlert);
        
        List<Metric> metricAnomalies = repository.getMetricAnomalies("DELIVERY");
        assertNotNull(metricAnomalies);
        assertFalse(metricAnomalies.isEmpty());
        
        List<Alert> alertAnomalies = repository.getAlertAnomalies("DELIVERY");
        assertNotNull(alertAnomalies);
        assertFalse(alertAnomalies.isEmpty());
    }
    
    @Test
    void testGetForecast() {
        repository.saveMetric(testMetric);
        repository.saveAlert(testAlert);
        
        List<Map<String, Object>> metricForecast = repository.getMetricForecast("DELIVERY", "SUCCESS_RATE");
        assertNotNull(metricForecast);
        assertFalse(metricForecast.isEmpty());
        
        List<Map<String, Object>> alertForecast = repository.getAlertForecast("DELIVERY", "SUCCESS_RATE");
        assertNotNull(alertForecast);
        assertFalse(alertForecast.isEmpty());
    }
    
    @Test
    void testGetPatterns() {
        repository.saveMetric(testMetric);
        repository.saveAlert(testAlert);
        
        List<Map<String, Object>> metricPatterns = repository.getMetricPatterns("DELIVERY");
        assertNotNull(metricPatterns);
        assertFalse(metricPatterns.isEmpty());
        
        List<Map<String, Object>> alertPatterns = repository.getAlertPatterns("DELIVERY");
        assertNotNull(alertPatterns);
        assertFalse(alertPatterns.isEmpty());
    }
    
    @Test
    void testGetClusters() {
        repository.saveMetric(testMetric);
        repository.saveAlert(testAlert);
        
        List<Map<String, Object>> metricClusters = repository.getMetricClusters("DELIVERY");
        assertNotNull(metricClusters);
        assertFalse(metricClusters.isEmpty());
        
        List<Map<String, Object>> alertClusters = repository.getAlertClusters("DELIVERY");
        assertNotNull(alertClusters);
        assertFalse(alertClusters.isEmpty());
    }
    
    @Test
    void testGetTimeSeries() {
        repository.saveMetric(testMetric);
        repository.saveAlert(testAlert);
        
        List<Map<String, Object>> metricTimeSeries = repository.getMetricTimeSeries("DELIVERY");
        assertNotNull(metricTimeSeries);
        assertFalse(metricTimeSeries.isEmpty());
        
        List<Map<String, Object>> alertTimeSeries = repository.getAlertTimeSeries("DELIVERY");
        assertNotNull(alertTimeSeries);
        assertFalse(alertTimeSeries.isEmpty());
    }
    
    @Test
    void testGetSeasonality() {
        repository.saveMetric(testMetric);
        repository.saveAlert(testAlert);
        
        List<Map<String, Object>> metricSeasonality = repository.getMetricSeasonality("DELIVERY");
        assertNotNull(metricSeasonality);
        assertFalse(metricSeasonality.isEmpty());
        
        List<Map<String, Object>> alertSeasonality = repository.getAlertSeasonality("DELIVERY");
        assertNotNull(alertSeasonality);
        assertFalse(alertSeasonality.isEmpty());
    }
    
    @Test
    void testGetTrendAnalysis() {
        repository.saveMetric(testMetric);
        repository.saveAlert(testAlert);
        
        List<Map<String, Object>> metricTrendAnalysis = repository.getMetricTrendAnalysis("DELIVERY");
        assertNotNull(metricTrendAnalysis);
        assertFalse(metricTrendAnalysis.isEmpty());
        
        List<Map<String, Object>> alertTrendAnalysis = repository.getAlertTrendAnalysis("DELIVERY");
        assertNotNull(alertTrendAnalysis);
        assertFalse(alertTrendAnalysis.isEmpty());
    }
    
    @Test
    void testGetCorrelationAnalysis() {
        repository.saveMetric(testMetric);
        repository.saveAlert(testAlert);
        
        List<Map<String, Object>> metricCorrAnalysis = repository.getMetricCorrelationAnalysis("DELIVERY");
        assertNotNull(metricCorrAnalysis);
        assertFalse(metricCorrAnalysis.isEmpty());
        
        List<Map<String, Object>> alertCorrAnalysis = repository.getAlertCorrelationAnalysis("DELIVERY");
        assertNotNull(alertCorrAnalysis);
        assertFalse(alertCorrAnalysis.isEmpty());
    }
    
    @Test
    void testGetAnomalyDetection() {
        repository.saveMetric(testMetric);
        repository.saveAlert(testAlert);
        
        List<Map<String, Object>> metricAnomalyDetection = repository.getMetricAnomalyDetection("DELIVERY");
        assertNotNull(metricAnomalyDetection);
        assertFalse(metricAnomalyDetection.isEmpty());
        
        List<Map<String, Object>> alertAnomalyDetection = repository.getAlertAnomalyDetection("DELIVERY");
        assertNotNull(alertAnomalyDetection);
        assertFalse(alertAnomalyDetection.isEmpty());
    }
    
    @Test
    void testGetForecasting() {
        repository.saveMetric(testMetric);
        repository.saveAlert(testAlert);
        
        List<Map<String, Object>> metricForecasting = repository.getMetricForecasting("DELIVERY");
        assertNotNull(metricForecasting);
        assertFalse(metricForecasting.isEmpty());
        
        List<Map<String, Object>> alertForecasting = repository.getAlertForecasting("DELIVERY");
        assertNotNull(alertForecasting);
        assertFalse(alertForecasting.isEmpty());
    }
    
    @Test
    void testGetPatternRecognition() {
        repository.saveMetric(testMetric);
        repository.saveAlert(testAlert);
        
        List<Map<String, Object>> metricPatternRecognition = repository.getMetricPatternRecognition("DELIVERY");
        assertNotNull(metricPatternRecognition);
        assertFalse(metricPatternRecognition.isEmpty());
        
        List<Map<String, Object>> alertPatternRecognition = repository.getAlertPatternRecognition("DELIVERY");
        assertNotNull(alertPatternRecognition);
        assertFalse(alertPatternRecognition.isEmpty());
    }
    
    @Test
    void testGetClusterAnalysis() {
        repository.saveMetric(testMetric);
        repository.saveAlert(testAlert);
        
        List<Map<String, Object>> metricClusterAnalysis = repository.getMetricClusterAnalysis("DELIVERY");
        assertNotNull(metricClusterAnalysis);
        assertFalse(metricClusterAnalysis.isEmpty());
        
        List<Map<String, Object>> alertClusterAnalysis = repository.getAlertClusterAnalysis("DELIVERY");
        assertNotNull(alertClusterAnalysis);
        assertFalse(alertClusterAnalysis.isEmpty());
    }
}
