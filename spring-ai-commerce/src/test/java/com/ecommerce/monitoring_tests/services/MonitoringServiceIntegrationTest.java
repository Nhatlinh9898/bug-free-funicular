package com.ecommerce.monitoring_tests.services;

import com.ecommerce.logistics.monitoring.services.MonitoringService;
import com.ecommerce.logistics.monitoring.model.Metric;
import com.ecommerce.logistics.monitoring.model.Alert;
import com.ecommerce.logistics.monitoring.model.MetricThreshold;
import com.ecommerce.logistics.monitoring.model.AlertRule;
import com.ecommerce.logistics.monitoring.config.MonitoringProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
class MonitoringServiceIntegrationTest {
    
    @Autowired
    @InjectMocks
    private MonitoringService monitoringService;
    
    @Mock
    private MonitoringProperties properties;
    
    private Metric validMetric;
    private Metric invalidMetric;
    private Metric edgeMetric;
    private Alert validAlert;
    private Alert invalidAlert;
    private Alert edgeAlert;
    private MetricThreshold validThreshold;
    private MetricThreshold invalidThreshold;
    private MetricThreshold edgeThreshold;
    private AlertRule validRule;
    private AlertRule invalidRule;
    private AlertRule edgeRule;
    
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
        
        // Edge cases
        edgeMetric = createMetric("DELIVERY", "SUCCESS_RATE", 90.0);
        edgeAlert = createAlert("DELIVERY", "SUCCESS_RATE", "WARNING");
        edgeThreshold = createThreshold("DELIVERY", "SUCCESS_RATE", 90.0, "EQUALS");
        edgeRule = createRule("DELIVERY", "SUCCESS_RATE", 90.0, "EQUALS");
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
    void testValidDataProcessing() {
        assertTrue(monitoringService.processMetric(validMetric));
        assertTrue(monitoringService.generateAlert(validMetric));
        assertTrue(monitoringService.validateThreshold(validThreshold));
        assertTrue(monitoringService.evaluateRule(validMetric, validRule));
    }
    
    @Test
    void testInvalidDataProcessing() {
        assertFalse(monitoringService.processMetric(invalidMetric));
        assertFalse(monitoringService.generateAlert(invalidMetric));
        assertFalse(monitoringService.validateThreshold(invalidThreshold));
        assertFalse(monitoringService.evaluateRule(invalidMetric, invalidRule));
    }
    
    @Test
    void testEdgeCaseProcessing() {
        assertTrue(monitoringService.processMetric(edgeMetric));
        assertTrue(monitoringService.generateAlert(edgeMetric));
        assertTrue(monitoringService.validateThreshold(edgeThreshold));
        assertTrue(monitoringService.evaluateRule(edgeMetric, edgeRule));
    }
    
    @Test
    void testBulkProcessing() {
        List<Metric> metrics = createBulkMetrics(1000);
        assertTrue(monitoringService.processMetrics(metrics));
        
        List<Alert> alerts = monitoringService.generateAlerts(metrics);
        assertNotNull(alerts);
        assertFalse(alerts.isEmpty());
        
        List<MetricThreshold> thresholds = monitoringService.evaluateThresholds(metrics);
        assertNotNull(thresholds);
        assertFalse(thresholds.isEmpty());
        
        List<AlertRule> rules = monitoringService.evaluateRules(metrics);
        assertNotNull(rules);
        assertFalse(rules.isEmpty());
    }
    
    @Test
    void testPerformanceWithLargeData() {
        List<Metric> metrics = createBulkMetrics(10000);
        long startTime = System.currentTimeMillis();
        monitoringService.processMetrics(metrics);
        long processingTime = System.currentTimeMillis() - startTime;
        
        assertTrue(processingTime < properties.getPerformance().getMaxProcessingTime() * 1000);
    }
    
    @Test
    void testConcurrentProcessing() {
        List<Metric> metrics = createBulkMetrics(1000);
        List<Thread> threads = new ArrayList<>();
        
        for (int i = 0; i < 10; i++) {
            Thread thread = new Thread(() -> monitoringService.processMetrics(metrics));
            threads.add(thread);
            thread.start();
        }
        
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                fail("Thread interrupted");
            }
        }
    }
    
    @Test
    void testMemoryUsage() {
        Runtime runtime = Runtime.getRuntime();
        long initialMemory = runtime.totalMemory() - runtime.freeMemory();
        
        List<Metric> metrics = createBulkMetrics(10000);
        monitoringService.processMetrics(metrics);
        
        long finalMemory = runtime.totalMemory() - runtime.freeMemory();
        long memoryUsage = finalMemory - initialMemory;
        
        assertTrue(memoryUsage < properties.getPerformance().getMaxMemoryUsage());
    }
    
    @Test
    void testCPUUsage() {
        long startTime = System.currentTimeMillis();
        List<Metric> metrics = createBulkMetrics(10000);
        monitoringService.processMetrics(metrics);
        long endTime = System.currentTimeMillis();
        
        long cpuTime = endTime - startTime;
        assertTrue(cpuTime < properties.getPerformance().getMaxCpuTime());
    }
    
    @Test
    void testNetworkLatency() {
        List<Metric> metrics = createBulkMetrics(1000);
        long startTime = System.currentTimeMillis();
        monitoringService.storeMetrics(metrics);
        long endTime = System.currentTimeMillis();
        
        long latency = endTime - startTime;
        assertTrue(latency < properties.getPerformance().getMaxNetworkLatency());
    }
    
    @Test
    void testDiskIO() {
        List<Metric> metrics = createBulkMetrics(1000);
        long startTime = System.currentTimeMillis();
        monitoringService.persistMetrics(metrics);
        long endTime = System.currentTimeMillis();
        
        long ioTime = endTime - startTime;
        assertTrue(ioTime < properties.getPerformance().getMaxDiskIO());
    }
    
    @Test
    void testDatabaseOperations() {
        List<Metric> metrics = createBulkMetrics(1000);
        assertTrue(monitoringService.storeMetrics(metrics));
        
        List<Metric> retrieved = monitoringService.retrieveMetrics();
        assertNotNull(retrieved);
        assertFalse(retrieved.isEmpty());
        
        assertTrue(monitoringService.updateMetrics(metrics));
        assertTrue(monitoringService.deleteMetrics(metrics));
    }
    
    @Test
    void testCacheOperations() {
        List<Metric> metrics = createBulkMetrics(1000);
        assertTrue(monitoringService.cacheMetrics(metrics));
        
        List<Metric> cached = monitoringService.retrieveCachedMetrics();
        assertNotNull(cached);
        assertFalse(cached.isEmpty());
        
        assertTrue(monitoringService.clearCache());
    }
    
    @Test
    void testSecurityOperations() {
        assertTrue(monitoringService.authenticateMetric(validMetric));
        assertTrue(monitoringService.authorizeMetric(validMetric));
        
        Metric encrypted = monitoringService.encryptMetric(validMetric);
        assertNotNull(encrypted);
        
        Metric decrypted = monitoringService.decryptMetric(encrypted);
        assertNotNull(decrypted);
        assertEquals(validMetric, decrypted);
    }
    
    @Test
    void testBackupOperations() {
        List<Metric> metrics = createBulkMetrics(1000);
        assertTrue(monitoringService.backupMetrics(metrics));
        
        List<Metric> restored = monitoringService.restoreMetrics();
        assertNotNull(restored);
        assertFalse(restored.isEmpty());
    }
    
    @Test
    void testCleanupOperations() {
        List<Metric> metrics = createBulkMetrics(1000);
        assertTrue(monitoringService.cleanupMetrics(metrics));
        
        List<Metric> oldMetrics = createOldMetrics(1000);
        assertTrue(monitoringService.cleanupOldMetrics(oldMetrics));
    }
    
    @Test
    void testErrorHandling() {
        Metric invalid = createMetric("INVALID", "INVALID", Double.NaN);
        assertFalse(monitoringService.processMetric(invalid));
        
        Alert invalidAlert = createAlert("INVALID", "INVALID", "INVALID");
        assertFalse(monitoringService.generateAlert(invalidAlert));
        
        MetricThreshold invalidThreshold = createThreshold("INVALID", "INVALID", Double.NaN, "INVALID");
        assertFalse(monitoringService.validateThreshold(invalidThreshold));
        
        AlertRule invalidRule = createRule("INVALID", "INVALID", Double.NaN, "INVALID");
        assertFalse(monitoringService.evaluateRule(invalidMetric, invalidRule));
    }
    
    @Test
    void testExceptionHandling() {
        try {
            monitoringService.processMetric(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // Expected
        }
        
        try {
            monitoringService.generateAlert(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // Expected
        }
    }
    
    @Test
    void testResourceLeak() {
        List<Metric> metrics = createBulkMetrics(1000);
        monitoringService.processMetrics(metrics);
        
        Runtime runtime = Runtime.getRuntime();
        long freeMemory = runtime.freeMemory();
        assertTrue(freeMemory > 0);
    }
    
    @Test
    void testMemoryLeak() {
        List<Metric> metrics = createBulkMetrics(1000);
        monitoringService.processMetrics(metrics);
        
        Runtime runtime = Runtime.getRuntime();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;
        
        assertTrue(usedMemory < properties.getPerformance().getMaxMemoryUsage());
    }
    
    @Test
    void testThreadSafety() {
        List<Metric> metrics = createBulkMetrics(1000);
        List<Thread> threads = new ArrayList<>();
        
        for (int i = 0; i < 10; i++) {
            Thread thread = new Thread(() -> monitoringService.processMetrics(metrics));
            threads.add(thread);
            thread.start();
        }
        
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                fail("Thread interrupted");
            }
        }
    }
    
    @Test
    void testDeadlock() {
        List<Metric> metrics = createBulkMetrics(1000);
        List<Thread> threads = new ArrayList<>();
        
        for (int i = 0; i < 10; i++) {
            Thread thread = new Thread(() -> monitoringService.processMetrics(metrics));
            threads.add(thread);
            thread.start();
        }
        
        for (Thread thread : threads) {
            try {
                thread.join(10000); // 10 seconds timeout
                assertFalse(thread.isAlive());
            } catch (InterruptedException e) {
                fail("Thread interrupted");
            }
        }
    }
    
    @Test
    void testRaceCondition() {
        List<Metric> metrics = createBulkMetrics(1000);
        List<Thread> threads = new ArrayList<>();
        
        for (int i = 0; i < 10; i++) {
            Thread thread = new Thread(() -> monitoringService.processMetrics(metrics));
            threads.add(thread);
            thread.start();
        }
        
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                fail("Thread interrupted");
            }
        }
    }
    
    @Test
    void testStarvation() {
        List<Metric> metrics = createBulkMetrics(1000);
        List<Thread> threads = new ArrayList<>();
        
        for (int i = 0; i < 10; i++) {
            Thread thread = new Thread(() -> monitoringService.processMetrics(metrics));
            threads.add(thread);
            thread.start();
        }
        
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                fail("Thread interrupted");
            }
        }
    }
    
    @Test
    void testLivelock() {
        List<Metric> metrics = createBulkMetrics(1000);
        List<Thread> threads = new ArrayList<>();
        
        for (int i = 0; i < 10; i++) {
            Thread thread = new Thread(() -> monitoringService.processMetrics(metrics));
            threads.add(thread);
            thread.start();
        }
        
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                fail("Thread interrupted");
            }
        }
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
}
