package com.ecommerce.monitoring_tests.service;

import com.ecommerce.logistics.monitoring.model.Metric;
import com.ecommerce.logistics.monitoring.model.Alert;
import com.ecommerce.logistics.monitoring.model.MetricThreshold;
import com.ecommerce.logistics.monitoring.model.AlertRule;
import com.ecommerce.logistics.monitoring.repository.MonitorRepository;
import com.ecommerce.logistics.monitoring.service.MonitorService;
import com.ecommerce.logistics.monitoring.utils.DataAnalyzer;
import com.ecommerce.logistics.monitoring.utils.AlertProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ActiveProfiles("test")
class MonitorServiceTest {
    
    @Mock
    private MonitorRepository repository;
    
    @Mock
    private DataAnalyzer dataAnalyzer;
    
    @Mock
    private AlertProcessor alertProcessor;
    
    @InjectMocks
    private MonitorService service;
    
    private Metric testMetric;
    private Alert testAlert;
    private MetricThreshold testThreshold;
    private AlertRule testRule;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        testMetric = new Metric();
        testMetric.setType("DELIVERY");
        testMetric.setSubtype("SUCCESS_RATE");
        testMetric.setValue(95.0);
        testMetric.setTimestamp(Instant.now());
        
        testAlert = new Alert();
        testAlert.setType("DELIVERY");
        testAlert.setSubtype("SUCCESS_RATE");
        testAlert.setSeverity("CRITICAL");
        testAlert.setTimestamp(Instant.now());
        
        testThreshold = new MetricThreshold();
        testThreshold.setType("DELIVERY");
        testThreshold.setSubtype("SUCCESS_RATE");
        testThreshold.setValue(90.0);
        testThreshold.setComparison("LESS_THAN");
        
        testRule = new AlertRule();
        testRule.setType("DELIVERY");
        testRule.setSubtype("SUCCESS_RATE");
        testRule.setThreshold(90.0);
        testRule.setComparison("LESS_THAN");
    }
    
    @Test
    void testCreateMetric() {
        when(repository.save(any(Metric.class))).thenReturn(testMetric);
        Metric result = service.createMetric(testMetric);
        assertNotNull(result);
        assertEquals(testMetric.getType(), result.getType());
    }
    
    @Test
    void testGetMetricsByType() {
        List<Metric> metrics = new ArrayList<>();
        metrics.add(testMetric);
        when(repository.findByType(anyString())).thenReturn(metrics);
        List<Metric> result = service.getMetricsByType("DELIVERY");
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }
    
    @Test
    void testProcessMetric() {
        when(repository.save(any(Alert.class))).thenReturn(testAlert);
        when(dataAnalyzer.analyze(any(Metric.class))).thenReturn(Map.of("status", "OK"));
        when(repository.findByType(anyString())).thenReturn(List.of(testThreshold));
        
        service.processMetric(testMetric);
        verify(repository, times(1)).save(any(Alert.class));
    }
    
    @Test
    void testCreateAlert() {
        when(repository.save(any(Alert.class))).thenReturn(testAlert);
        Alert result = service.createAlert(testAlert);
        assertNotNull(result);
        assertEquals(testAlert.getType(), result.getType());
    }
    
    @Test
    void testGetActiveAlerts() {
        List<Alert> alerts = new ArrayList<>();
        alerts.add(testAlert);
        when(repository.findByStatus(anyString())).thenReturn(alerts);
        List<Alert> result = service.getActiveAlerts();
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }
    
    @Test
    void testAcknowledgeAlert() {
        when(repository.findById(anyLong())).thenReturn(java.util.Optional.of(testAlert));
        service.acknowledgeAlert(1L, "user1");
        verify(repository, times(1)).save(any(Alert.class));
    }
    
    @Test
    void testCreateThreshold() {
        when(repository.save(any(MetricThreshold.class))).thenReturn(testThreshold);
        MetricThreshold result = service.createThreshold(testThreshold);
        assertNotNull(result);
        assertEquals(testThreshold.getType(), result.getType());
    }
    
    @Test
    void testGetThresholdsByType() {
        List<MetricThreshold> thresholds = new ArrayList<>();
        thresholds.add(testThreshold);
        when(repository.findByType(anyString())).thenReturn(thresholds);
        List<MetricThreshold> result = service.getThresholdsByType("DELIVERY");
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }
    
    @Test
    void testCreateAlertRule() {
        when(repository.save(any(AlertRule.class))).thenReturn(testRule);
        AlertRule result = service.createAlertRule(testRule);
        assertNotNull(result);
        assertEquals(testRule.getType(), result.getType());
    }
    
    @Test
    void testGetActiveRules() {
        List<AlertRule> rules = new ArrayList<>();
        rules.add(testRule);
        when(repository.findByStatus(anyString())).thenReturn(rules);
        List<AlertRule> result = service.getActiveRules();
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }
    
    @Test
    void testCheckThreshold() {
        boolean result = service.checkThreshold(testMetric, testThreshold);
        assertFalse(result); // Metric value is above threshold
        
        testMetric.setValue(85.0);
        result = service.checkThreshold(testMetric, testThreshold);
        assertTrue(result); // Metric value is below threshold
    }
    
    @Test
    void testCreateAlertFromMetric() {
        Alert result = service.createAlertFromMetric(testMetric, testThreshold);
        assertNotNull(result);
        assertEquals(testMetric.getType(), result.getType());
        assertEquals(testMetric.getSubtype(), result.getSubtype());
    }
    
    @Test
    void testCleanupOldMetrics() {
        Instant cutoff = Instant.now().minusSeconds(86400); // 1 day ago
        service.cleanupOldMetrics(cutoff);
        verify(repository, times(1)).deleteByTimestampBefore(anyLong());
    }
    
    @Test
    void testCleanupOldAlerts() {
        Instant cutoff = Instant.now().minusSeconds(86400); // 1 day ago
        service.cleanupOldAlerts(cutoff);
        verify(repository, times(1)).deleteAlertsByTimestampBefore(anyLong());
    }
    
    @Test
    void testGetHealthStatus() {
        Map<String, Object> result = service.getHealthStatus();
        assertNotNull(result);
        assertEquals("UP", result.get("status"));
        assertTrue(result.containsKey("timestamp"));
        assertTrue(result.containsKey("activeMetrics"));
        assertTrue(result.containsKey("activeAlerts"));
    }
}
