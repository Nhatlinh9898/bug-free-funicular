package com.ecommerce.monitoring_tests.services;

import com.ecommerce.logistics.monitoring.services.MonitoringService;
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
class MonitoringServiceTest {
    
    @Autowired
    private MonitoringService monitoringService;
    
    @Autowired
    private MonitoringProperties properties;
    
    private Metric testMetric;
    private Alert testAlert;
    private MetricThreshold testThreshold;
    private AlertRule testRule;
    
    @BeforeEach
    void setUp() {
        testMetric = new Metric();
        testMetric.setType("DELIVERY");
        testMetric.setSubtype("SUCCESS_RATE");
        testMetric.setValue(95.0);
        testMetric.setTimestamp(Instant.now());
        testMetric.setTags(List.of("high_priority", "production"));
        
        testAlert = new Alert();
        testAlert.setType("DELIVERY");
        testAlert.setSubtype("SUCCESS_RATE");
        testAlert.setSeverity("CRITICAL");
        testAlert.setTimestamp(Instant.now());
        testAlert.setTags(List.of("high_priority", "production"));
        
        testThreshold = new MetricThreshold();
        testThreshold.setType("DELIVERY");
        testThreshold.setSubtype("SUCCESS_RATE");
        testThreshold.setValue(90.0);
        testThreshold.setComparison("LESS_THAN");
        testThreshold.setTags(List.of("high_priority", "production"));
        
        testRule = new AlertRule();
        testRule.setType("DELIVERY");
        testRule.setSubtype("SUCCESS_RATE");
        testRule.setThreshold(90.0);
        testRule.setComparison("LESS_THAN");
        testRule.setTags(List.of("high_priority", "production"));
    }
    
    @Test
    void testMetricProcessing() {
        assertTrue(monitoringService.collectMetric(testMetric));
        assertTrue(monitoringService.validateMetric(testMetric));
        
        Map<String, Double> aggregated = monitoringService.aggregateMetrics(List.of(testMetric));
        assertNotNull(aggregated);
        assertTrue(aggregated.containsKey("DELIVERY.SUCCESS_RATE"));
        
        Map<String, Double> analyzed = monitoringService.analyzeMetrics(List.of(testMetric));
        assertNotNull(analyzed);
        assertTrue(analyzed.containsKey("DELIVERY.SUCCESS_RATE"));
        
        Map<String, Double> forecasted = monitoringService.forecastMetrics(List.of(testMetric));
        assertNotNull(forecasted);
        assertTrue(forecasted.containsKey("DELIVERY.SUCCESS_RATE"));
    }
    
    @Test
    void testAlertProcessing() {
        assertTrue(monitoringService.generateAlert(testMetric));
        assertTrue(monitoringService.validateAlert(testAlert));
        
        List<Alert> aggregated = monitoringService.aggregateAlerts(List.of(testAlert));
        assertNotNull(aggregated);
        assertFalse(aggregated.isEmpty());
        
        Map<String, Integer> analyzed = monitoringService.analyzeAlerts(List.of(testAlert));
        assertNotNull(analyzed);
        assertTrue(analyzed.containsKey("DELIVERY.SUCCESS_RATE"));
        
        assertTrue(monitoringService.notifyAlert(testAlert));
    }
    
    @Test
    void testThresholdProcessing() {
        assertTrue(monitoringService.validateThreshold(testThreshold));
        assertTrue(monitoringService.evaluateThreshold(testMetric, testThreshold));
        
        List<MetricThreshold> aggregated = monitoringService.aggregateThresholds(List.of(testThreshold));
        assertNotNull(aggregated);
        assertFalse(aggregated.isEmpty());
        
        Map<String, Double> analyzed = monitoringService.analyzeThresholds(List.of(testThreshold));
        assertNotNull(analyzed);
        assertTrue(analyzed.containsKey("DELIVERY.SUCCESS_RATE"));
    }
    
    @Test
    void testRuleProcessing() {
        assertTrue(monitoringService.validateRule(testRule));
        assertTrue(monitoringService.evaluateRule(testMetric, testRule));
        
        List<AlertRule> aggregated = monitoringService.aggregateRules(List.of(testRule));
        assertNotNull(aggregated);
        assertFalse(aggregated.isEmpty());
        
        Map<String, Integer> analyzed = monitoringService.analyzeRules(List.of(testRule));
        assertNotNull(analyzed);
        assertTrue(analyzed.containsKey("DELIVERY.SUCCESS_RATE"));
    }
    
    @Test
    void testMonitoringPipeline() {
        assertTrue(monitoringService.processMetric(testMetric));
        
        Metric invalidMetric = new Metric();
        invalidMetric.setType("INVALID");
        invalidMetric.setSubtype("INVALID");
        invalidMetric.setValue(-1.0);
        assertFalse(monitoringService.processMetric(invalidMetric));
    }
    
    @Test
    void testMonitoringIntegration() {
        assertTrue(monitoringService.storeMetric(testMetric));
        assertTrue(monitoringService.notifyMetric(testMetric));
        
        Map<String, Object> visualization = monitoringService.visualizeMetric(testMetric);
        assertNotNull(visualization);
        assertTrue(visualization.containsKey("chart_data"));
        
        Map<String, Double> analysis = monitoringService.analyzeMetric(testMetric);
        assertNotNull(analysis);
        assertTrue(analysis.containsKey("DELIVERY.SUCCESS_RATE"));
    }
    
    @Test
    void testMonitoringSecurity() {
        assertTrue(monitoringService.authenticateMetric(testMetric));
        assertTrue(monitoringService.authorizeMetric(testMetric));
        
        byte[] encrypted = monitoringService.encryptMetric(testMetric);
        assertNotNull(encrypted);
        
        Metric decrypted = monitoringService.decryptMetric(encrypted);
        assertNotNull(decrypted);
        assertEquals(testMetric, decrypted);
    }
    
    @Test
    void testMonitoringPerformance() {
        Map<String, Double> metrics = monitoringService.getPerformanceMetrics();
        assertNotNull(metrics);
        assertTrue(metrics.containsKey("CPU_USAGE"));
        assertTrue(metrics.containsKey("MEMORY_USAGE"));
        
        Map<String, Double> thresholds = monitoringService.getPerformanceThresholds();
        assertNotNull(thresholds);
        assertTrue(thresholds.containsKey("CPU_USAGE"));
        assertTrue(thresholds.containsKey("MEMORY_USAGE"));
        
        List<Alert> alerts = monitoringService.getPerformanceAlerts();
        assertNotNull(alerts);
        assertFalse(alerts.isEmpty());
    }
    
    @Test
    void testMonitoringMaintenance() {
        assertTrue(monitoringService.cleanupMetrics());
        assertTrue(monitoringService.cleanupAlerts());
        assertTrue(monitoringService.cleanupThresholds());
        assertTrue(monitoringService.cleanupRules());
    }
    
    @Test
    void testMonitoringBackup() {
        assertTrue(monitoringService.backupMetrics());
        assertTrue(monitoringService.backupAlerts());
        assertTrue(monitoringService.backupThresholds());
        assertTrue(monitoringService.backupRules());
    }
    
    @Test
    void testMonitoringRestore() {
        assertTrue(monitoringService.restoreMetrics());
        assertTrue(monitoringService.restoreAlerts());
        assertTrue(monitoringService.restoreThresholds());
        assertTrue(monitoringService.restoreRules());
    }
    
    @Test
    void testMonitoringValidation() {
        assertTrue(monitoringService.validateMetric(testMetric));
        assertTrue(monitoringService.validateAlert(testAlert));
        assertTrue(monitoringService.validateThreshold(testThreshold));
        assertTrue(monitoringService.validateRule(testRule));
    }
    
    @Test
    void testMonitoringTransformation() {
        Metric transformed = monitoringService.transformMetric(testMetric);
        assertNotNull(transformed);
        assertEquals(testMetric, transformed);
        
        Alert transformedAlert = monitoringService.transformAlert(testAlert);
        assertNotNull(transformedAlert);
        assertEquals(testAlert, transformedAlert);
        
        MetricThreshold transformedThreshold = monitoringService.transformThreshold(testThreshold);
        assertNotNull(transformedThreshold);
        assertEquals(testThreshold, transformedThreshold);
        
        AlertRule transformedRule = monitoringService.transformRule(testRule);
        assertNotNull(transformedRule);
        assertEquals(testRule, transformedRule);
    }
    
    @Test
    void testMonitoringNormalization() {
        Metric normalized = monitoringService.normalizeMetric(testMetric);
        assertNotNull(normalized);
        assertEquals(testMetric, normalized);
        
        Alert normalizedAlert = monitoringService.normalizeAlert(testAlert);
        assertNotNull(normalizedAlert);
        assertEquals(testAlert, normalizedAlert);
        
        MetricThreshold normalizedThreshold = monitoringService.normalizeThreshold(testThreshold);
        assertNotNull(normalizedThreshold);
        assertEquals(testThreshold, normalizedThreshold);
        
        AlertRule normalizedRule = monitoringService.normalizeRule(testRule);
        assertNotNull(normalizedRule);
        assertEquals(testRule, normalizedRule);
    }
    
    @Test
    void testMonitoringEncoding() {
        String encoded = monitoringService.encodeMetric(testMetric);
        assertNotNull(encoded);
        
        String encodedAlert = monitoringService.encodeAlert(testAlert);
        assertNotNull(encodedAlert);
        
        String encodedThreshold = monitoringService.encodeThreshold(testThreshold);
        assertNotNull(encodedThreshold);
        
        String encodedRule = monitoringService.encodeRule(testRule);
        assertNotNull(encodedRule);
    }
    
    @Test
    void testMonitoringDecoding() {
        String encoded = monitoringService.encodeMetric(testMetric);
        Metric decoded = monitoringService.decodeMetric(encoded);
        assertNotNull(decoded);
        assertEquals(testMetric, decoded);
        
        String encodedAlert = monitoringService.encodeAlert(testAlert);
        Alert decodedAlert = monitoringService.decodeAlert(encodedAlert);
        assertNotNull(decodedAlert);
        assertEquals(testAlert, decodedAlert);
        
        String encodedThreshold = monitoringService.encodeThreshold(testThreshold);
        MetricThreshold decodedThreshold = monitoringService.decodeThreshold(encodedThreshold);
        assertNotNull(decodedThreshold);
        assertEquals(testThreshold, decodedThreshold);
        
        String encodedRule = monitoringService.encodeRule(testRule);
        AlertRule decodedRule = monitoringService.decodeRule(encodedRule);
        assertNotNull(decodedRule);
        assertEquals(testRule, decodedRule);
    }
    
    @Test
    void testMonitoringSerialization() {
        String serialized = monitoringService.serializeMetric(testMetric);
        assertNotNull(serialized);
        
        String serializedAlert = monitoringService.serializeAlert(testAlert);
        assertNotNull(serializedAlert);
        
        String serializedThreshold = monitoringService.serializeThreshold(testThreshold);
        assertNotNull(serializedThreshold);
        
        String serializedRule = monitoringService.serializeRule(testRule);
        assertNotNull(serializedRule);
    }
    
    @Test
    void testMonitoringDeserialization() {
        String serialized = monitoringService.serializeMetric(testMetric);
        Metric deserialized = monitoringService.deserializeMetric(serialized);
        assertNotNull(deserialized);
        assertEquals(testMetric, deserialized);
        
        String serializedAlert = monitoringService.serializeAlert(testAlert);
        Alert deserializedAlert = monitoringService.deserializeAlert(serializedAlert);
        assertNotNull(deserializedAlert);
        assertEquals(testAlert, deserializedAlert);
        
        String serializedThreshold = monitoringService.serializeThreshold(testThreshold);
        MetricThreshold deserializedThreshold = monitoringService.deserializeThreshold(serializedThreshold);
        assertNotNull(deserializedThreshold);
        assertEquals(testThreshold, deserializedThreshold);
        
        String serializedRule = monitoringService.serializeRule(testRule);
        AlertRule deserializedRule = monitoringService.deserializeRule(serializedRule);
        assertNotNull(deserializedRule);
        assertEquals(testRule, deserializedRule);
    }
    
    @Test
    void testMonitoringCompression() {
        byte[] compressed = monitoringService.compressMetric(testMetric);
        assertNotNull(compressed);
        
        byte[] compressedAlert = monitoringService.compressAlert(testAlert);
        assertNotNull(compressedAlert);
        
        byte[] compressedThreshold = monitoringService.compressThreshold(testThreshold);
        assertNotNull(compressedThreshold);
        
        byte[] compressedRule = monitoringService.compressRule(testRule);
        assertNotNull(compressedRule);
    }
    
    @Test
    void testMonitoringDecompression() {
        byte[] compressed = monitoringService.compressMetric(testMetric);
        Metric decompressed = monitoringService.decompressMetric(compressed);
        assertNotNull(decompressed);
        assertEquals(testMetric, decompressed);
        
        byte[] compressedAlert = monitoringService.compressAlert(testAlert);
        Alert decompressedAlert = monitoringService.decompressAlert(compressedAlert);
        assertNotNull(decompressedAlert);
        assertEquals(testAlert, decompressedAlert);
        
        byte[] compressedThreshold = monitoringService.compressThreshold(testThreshold);
        MetricThreshold decompressedThreshold = monitoringService.decompressThreshold(compressedThreshold);
        assertNotNull(decompressedThreshold);
        assertEquals(testThreshold, decompressedThreshold);
        
        byte[] compressedRule = monitoringService.compressRule(testRule);
        AlertRule decompressedRule = monitoringService.decompressRule(compressedRule);
        assertNotNull(decompressedRule);
        assertEquals(testRule, decompressedRule);
    }
    
    @Test
    void testMonitoringEncryption() {
        byte[] encrypted = monitoringService.encryptMetric(testMetric);
        assertNotNull(encrypted);
        
        byte[] encryptedAlert = monitoringService.encryptAlert(testAlert);
        assertNotNull(encryptedAlert);
        
        byte[] encryptedThreshold = monitoringService.encryptThreshold(testThreshold);
        assertNotNull(encryptedThreshold);
        
        byte[] encryptedRule = monitoringService.encryptRule(testRule);
        assertNotNull(encryptedRule);
    }
    
    @Test
    void testMonitoringDecryption() {
        byte[] encrypted = monitoringService.encryptMetric(testMetric);
        Metric decrypted = monitoringService.decryptMetric(encrypted);
        assertNotNull(decrypted);
        assertEquals(testMetric, decrypted);
        
        byte[] encryptedAlert = monitoringService.encryptAlert(testAlert);
        Alert decryptedAlert = monitoringService.decryptAlert(encryptedAlert);
        assertNotNull(decryptedAlert);
        assertEquals(testAlert, decryptedAlert);
        
        byte[] encryptedThreshold = monitoringService.encryptThreshold(testThreshold);
        MetricThreshold decryptedThreshold = monitoringService.decryptThreshold(encryptedThreshold);
        assertNotNull(decryptedThreshold);
        assertEquals(testThreshold, decryptedThreshold);
        
        byte[] encryptedRule = monitoringService.encryptRule(testRule);
        AlertRule decryptedRule = monitoringService.decryptRule(encryptedRule);
        assertNotNull(decryptedRule);
        assertEquals(testRule, decryptedRule);
    }
    
    @Test
    void testMonitoringCaching() {
        assertTrue(monitoringService.cacheMetric(testMetric));
        assertTrue(monitoringService.cacheAlert(testAlert));
        assertTrue(monitoringService.cacheThreshold(testThreshold));
        assertTrue(monitoringService.cacheRule(testRule));
    }
    
    @Test
    void testMonitoringPersistence() {
        assertTrue(monitoringService.persistMetric(testMetric));
        assertTrue(monitoringService.persistAlert(testAlert));
        assertTrue(monitoringService.persistThreshold(testThreshold));
        assertTrue(monitoringService.persistRule(testRule));
    }
    
    @Test
    void testMonitoringExport() {
        assertTrue(monitoringService.exportMetric(testMetric));
        assertTrue(monitoringService.exportAlert(testAlert));
        assertTrue(monitoringService.exportThreshold(testThreshold));
        assertTrue(monitoringService.exportRule(testRule));
    }
    
    @Test
    void testMonitoringImport() {
        Metric imported = monitoringService.importMetric();
        assertNotNull(imported);
        
        Alert importedAlert = monitoringService.importAlert();
        assertNotNull(importedAlert);
        
        MetricThreshold importedThreshold = monitoringService.importThreshold();
        assertNotNull(importedThreshold);
        
        AlertRule importedRule = monitoringService.importRule();
        assertNotNull(importedRule);
    }
    
    @Test
    void testMonitoringBackupRestore() {
        assertTrue(monitoringService.backupMetrics());
        assertTrue(monitoringService.restoreMetrics());
        
        assertTrue(monitoringService.backupAlerts());
        assertTrue(monitoringService.restoreAlerts());
        
        assertTrue(monitoringService.backupThresholds());
        assertTrue(monitoringService.restoreThresholds());
        
        assertTrue(monitoringService.backupRules());
        assertTrue(monitoringService.restoreRules());
    }
    
    @Test
    void testMonitoringCleanup() {
        assertTrue(monitoringService.cleanupMetrics());
        assertTrue(monitoringService.cleanupAlerts());
        assertTrue(monitoringService.cleanupThresholds());
        assertTrue(monitoringService.cleanupRules());
    }
    
    @Test
    void testMonitoringValidationRules() {
        assertTrue(monitoringService.validateMetricType(testMetric.getType()));
        assertTrue(monitoringService.validateMetricSubtype(testMetric.getSubtype()));
        assertTrue(monitoringService.validateMetricValue(testMetric.getValue()));
        
        assertTrue(monitoringService.validateAlertType(testAlert.getType()));
        assertTrue(monitoringService.validateAlertSubtype(testAlert.getSubtype()));
        assertTrue(monitoringService.validateAlertSeverity(testAlert.getSeverity()));
        
        assertTrue(monitoringService.validateThresholdType(testThreshold.getType()));
        assertTrue(monitoringService.validateThresholdSubtype(testThreshold.getSubtype()));
        assertTrue(monitoringService.validateThresholdValue(testThreshold.getValue()));
        
        assertTrue(monitoringService.validateRuleType(testRule.getType()));
        assertTrue(monitoringService.validateRuleSubtype(testRule.getSubtype()));
        assertTrue(monitoringService.validateRuleThreshold(testRule.getThreshold()));
    }
    
    @Test
    void testMonitoringTransformationRules() {
        Metric transformed = monitoringService.transformMetric(testMetric);
        assertNotNull(transformed);
        assertEquals(testMetric, transformed);
        
        Alert transformedAlert = monitoringService.transformAlert(testAlert);
        assertNotNull(transformedAlert);
        assertEquals(testAlert, transformedAlert);
        
        MetricThreshold transformedThreshold = monitoringService.transformThreshold(testThreshold);
        assertNotNull(transformedThreshold);
        assertEquals(testThreshold, transformedThreshold);
        
        AlertRule transformedRule = monitoringService.transformRule(testRule);
        assertNotNull(transformedRule);
        assertEquals(testRule, transformedRule);
    }
    
    @Test
    void testMonitoringNormalizationRules() {
        Metric normalized = monitoringService.normalizeMetric(testMetric);
        assertNotNull(normalized);
        assertEquals(testMetric, normalized);
        
        Alert normalizedAlert = monitoringService.normalizeAlert(testAlert);
        assertNotNull(normalizedAlert);
        assertEquals(testAlert, normalizedAlert);
        
        MetricThreshold normalizedThreshold = monitoringService.normalizeThreshold(testThreshold);
        assertNotNull(normalizedThreshold);
        assertEquals(testThreshold, normalizedThreshold);
        
        AlertRule normalizedRule = monitoringService.normalizeRule(testRule);
        assertNotNull(normalizedRule);
        assertEquals(testRule, normalizedRule);
    }
    
    @Test
    void testMonitoringEncodingRules() {
        String encoded = monitoringService.encodeMetric(testMetric);
        assertNotNull(encoded);
        
        String encodedAlert = monitoringService.encodeAlert(testAlert);
        assertNotNull(encodedAlert);
        
        String encodedThreshold = monitoringService.encodeThreshold(testThreshold);
        assertNotNull(encodedThreshold);
        
        String encodedRule = monitoringService.encodeRule(testRule);
        assertNotNull(encodedRule);
    }
    
    @Test
    void testMonitoringDecodingRules() {
        String encoded = monitoringService.encodeMetric(testMetric);
        Metric decoded = monitoringService.decodeMetric(encoded);
        assertNotNull(decoded);
        assertEquals(testMetric, decoded);
        
        String encodedAlert = monitoringService.encodeAlert(testAlert);
        Alert decodedAlert = monitoringService.decodeAlert(encodedAlert);
        assertNotNull(decodedAlert);
        assertEquals(testAlert, decodedAlert);
        
        String encodedThreshold = monitoringService.encodeThreshold(testThreshold);
        MetricThreshold decodedThreshold = monitoringService.decodeThreshold(encodedThreshold);
        assertNotNull(decodedThreshold);
        assertEquals(testThreshold, decodedThreshold);
        
        String encodedRule = monitoringService.encodeRule(testRule);
        AlertRule decodedRule = monitoringService.decodeRule(encodedRule);
        assertNotNull(decodedRule);
        assertEquals(testRule, decodedRule);
    }
    
    @Test
    void testMonitoringSerializationRules() {
        String serialized = monitoringService.serializeMetric(testMetric);
        assertNotNull(serialized);
        
        String serializedAlert = monitoringService.serializeAlert(testAlert);
        assertNotNull(serializedAlert);
        
        String serializedThreshold = monitoringService.serializeThreshold(testThreshold);
        assertNotNull(serializedThreshold);
        
        String serializedRule = monitoringService.serializeRule(testRule);
        assertNotNull(serializedRule);
    }
    
    @Test
    void testMonitoringDeserializationRules() {
        String serialized = monitoringService.serializeMetric(testMetric);
        Metric deserialized = monitoringService.deserializeMetric(serialized);
        assertNotNull(deserialized);
        assertEquals(testMetric, deserialized);
        
        String serializedAlert = monitoringService.serializeAlert(testAlert);
        Alert deserializedAlert = monitoringService.deserializeAlert(serializedAlert);
        assertNotNull(deserializedAlert);
        assertEquals(testAlert, deserializedAlert);
        
        String serializedThreshold = monitoringService.serializeThreshold(testThreshold);
        MetricThreshold deserializedThreshold = monitoringService.deserializeThreshold(serializedThreshold);
        assertNotNull(deserializedThreshold);
        assertEquals(testThreshold, deserializedThreshold);
        
        String serializedRule = monitoringService.serializeRule(testRule);
        AlertRule deserializedRule = monitoringService.deserializeRule(serializedRule);
        assertNotNull(deserializedRule);
        assertEquals(testRule, deserializedRule);
    }
    
    @Test
    void testMonitoringCompressionRules() {
        byte[] compressed = monitoringService.compressMetric(testMetric);
        assertNotNull(compressed);
        
        byte[] compressedAlert = monitoringService.compressAlert(testAlert);
        assertNotNull(compressedAlert);
        
        byte[] compressedThreshold = monitoringService.compressThreshold(testThreshold);
        assertNotNull(compressedThreshold);
        
        byte[] compressedRule = monitoringService.compressRule(testRule);
        assertNotNull(compressedRule);
    }
    
    @Test
    void testMonitoringDecompressionRules() {
        byte[] compressed = monitoringService.compressMetric(testMetric);
        Metric decompressed = monitoringService.decompressMetric(compressed);
        assertNotNull(decompressed);
        assertEquals(testMetric, decompressed);
        
        byte[] compressedAlert = monitoringService.compressAlert(testAlert);
        Alert decompressedAlert = monitoringService.decompressAlert(compressedAlert);
        assertNotNull(decompressedAlert);
        assertEquals(testAlert, decompressedAlert);
        
        byte[] compressedThreshold = monitoringService.compressThreshold(testThreshold);
        MetricThreshold decompressedThreshold = monitoringService.decompressThreshold(compressedThreshold);
        assertNotNull(decompressedThreshold);
        assertEquals(testThreshold, decompressedThreshold);
        
        byte[] compressedRule = monitoringService.compressRule(testRule);
        AlertRule decompressedRule = monitoringService.decompressRule(compressedRule);
        assertNotNull(decompressedRule);
        assertEquals(testRule, decompressedRule);
    }
    
    @Test
    void testMonitoringEncryptionRules() {
        byte[] encrypted = monitoringService.encryptMetric(testMetric);
        assertNotNull(encrypted);
        
        byte[] encryptedAlert = monitoringService.encryptAlert(testAlert);
        assertNotNull(encryptedAlert);
        
        byte[] encryptedThreshold = monitoringService.encryptThreshold(testThreshold);
        assertNotNull(encryptedThreshold);
        
        byte[] encryptedRule = monitoringService.encryptRule(testRule);
        assertNotNull(encryptedRule);
    }
    
    @Test
    void testMonitoringDecryptionRules() {
        byte[] encrypted = monitoringService.encryptMetric(testMetric);
        Metric decrypted = monitoringService.decryptMetric(encrypted);
        assertNotNull(decrypted);
        assertEquals(testMetric, decrypted);
        
        byte[] encryptedAlert = monitoringService.encryptAlert(testAlert);
        Alert decryptedAlert = monitoringService.decryptAlert(encryptedAlert);
        assertNotNull(decryptedAlert);
        assertEquals(testAlert, decryptedAlert);
        
        byte[] encryptedThreshold = monitoringService.encryptThreshold(testThreshold);
        MetricThreshold decryptedThreshold = monitoringService.decryptThreshold(encryptedThreshold);
        assertNotNull(decryptedThreshold);
        assertEquals(testThreshold, decryptedThreshold);
        
        byte[] encryptedRule = monitoringService.encryptRule(testRule);
        AlertRule decryptedRule = monitoringService.decryptRule(encryptedRule);
        assertNotNull(decryptedRule);
        assertEquals(testRule, decryptedRule);
    }
    
    @Test
    void testMonitoringCachingRules() {
        assertTrue(monitoringService.cacheMetric(testMetric));
        assertTrue(monitoringService.cacheAlert(testAlert));
        assertTrue(monitoringService.cacheThreshold(testThreshold));
        assertTrue(monitoringService.cacheRule(testRule));
    }
    
    @Test
    void testMonitoringPersistenceRules() {
        assertTrue(monitoringService.persistMetric(testMetric));
        assertTrue(monitoringService.persistAlert(testAlert));
        assertTrue(monitoringService.persistThreshold(testThreshold));
        assertTrue(monitoringService.persistRule(testRule));
    }
    
    @Test
    void testMonitoringExportRules() {
        assertTrue(monitoringService.exportMetric(testMetric));
        assertTrue(monitoringService.exportAlert(testAlert));
        assertTrue(monitoringService.exportThreshold(testThreshold));
        assertTrue(monitoringService.exportRule(testRule));
    }
    
    @Test
    void testMonitoringImportRules() {
        Metric imported = monitoringService.importMetric();
        assertNotNull(imported);
        
        Alert importedAlert = monitoringService.importAlert();
        assertNotNull(importedAlert);
        
        MetricThreshold importedThreshold = monitoringService.importThreshold();
        assertNotNull(importedThreshold);
        
        AlertRule importedRule = monitoringService.importRule();
        assertNotNull(importedRule);
    }
    
    @Test
    void testMonitoringBackupRestoreRules() {
        assertTrue(monitoringService.backupMetrics());
        assertTrue(monitoringService.restoreMetrics());
        
        assertTrue(monitoringService.backupAlerts());
        assertTrue(monitoringService.restoreAlerts());
        
        assertTrue(monitoringService.backupThresholds());
        assertTrue(monitoringService.restoreThresholds());
        
        assertTrue(monitoringService.backupRules());
        assertTrue(monitoringService.restoreRules());
    }
}
