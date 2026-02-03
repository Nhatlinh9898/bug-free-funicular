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
class LogisticsMonitoringServiceTest {
    
    @Autowired
    private MonitoringService monitoringService;
    
    @Autowired
    private MonitoringProperties properties;
    
    private Metric deliveryMetric;
    private Metric inventoryMetric;
    private Metric warehouseMetric;
    private Alert deliveryAlert;
    private Alert inventoryAlert;
    private Alert warehouseAlert;
    private MetricThreshold deliveryThreshold;
    private MetricThreshold inventoryThreshold;
    private MetricThreshold warehouseThreshold;
    private AlertRule deliveryRule;
    private AlertRule inventoryRule;
    private AlertRule warehouseRule;
    
    @BeforeEach
    void setUp() {
        // Delivery Metrics
        deliveryMetric = new Metric();
        deliveryMetric.setType("DELIVERY");
        deliveryMetric.setSubtype("SUCCESS_RATE");
        deliveryMetric.setValue(95.0);
        deliveryMetric.setTimestamp(Instant.now());
        deliveryMetric.setTags(List.of("high_priority", "production"));
        
        deliveryAlert = new Alert();
        deliveryAlert.setType("DELIVERY");
        deliveryAlert.setSubtype("SUCCESS_RATE");
        deliveryAlert.setSeverity("CRITICAL");
        deliveryAlert.setTimestamp(Instant.now());
        deliveryAlert.setTags(List.of("high_priority", "production"));
        
        deliveryThreshold = new MetricThreshold();
        deliveryThreshold.setType("DELIVERY");
        deliveryThreshold.setSubtype("SUCCESS_RATE");
        deliveryThreshold.setValue(90.0);
        deliveryThreshold.setComparison("LESS_THAN");
        deliveryThreshold.setTags(List.of("high_priority", "production"));
        
        deliveryRule = new AlertRule();
        deliveryRule.setType("DELIVERY");
        deliveryRule.setSubtype("SUCCESS_RATE");
        deliveryRule.setThreshold(90.0);
        deliveryRule.setComparison("LESS_THAN");
        deliveryRule.setTags(List.of("high_priority", "production"));
        
        // Inventory Metrics
        inventoryMetric = new Metric();
        inventoryMetric.setType("INVENTORY");
        inventoryMetric.setSubtype("STOCK_LEVEL");
        inventoryMetric.setValue(85.0);
        inventoryMetric.setTimestamp(Instant.now());
        inventoryMetric.setTags(List.of("high_priority", "production"));
        
        inventoryAlert = new Alert();
        inventoryAlert.setType("INVENTORY");
        inventoryAlert.setSubtype("STOCK_LEVEL");
        inventoryAlert.setSeverity("WARNING");
        inventoryAlert.setTimestamp(Instant.now());
        inventoryAlert.setTags(List.of("high_priority", "production"));
        
        inventoryThreshold = new MetricThreshold();
        inventoryThreshold.setType("INVENTORY");
        inventoryThreshold.setSubtype("STOCK_LEVEL");
        inventoryThreshold.setValue(90.0);
        inventoryThreshold.setComparison("LESS_THAN");
        inventoryThreshold.setTags(List.of("high_priority", "production"));
        
        inventoryRule = new AlertRule();
        inventoryRule.setType("INVENTORY");
        inventoryRule.setSubtype("STOCK_LEVEL");
        inventoryRule.setThreshold(90.0);
        inventoryRule.setComparison("LESS_THAN");
        inventoryRule.setTags(List.of("high_priority", "production"));
        
        // Warehouse Metrics
        warehouseMetric = new Metric();
        warehouseMetric.setType("WAREHOUSE");
        warehouseMetric.setSubtype("UTILIZATION");
        warehouseMetric.setValue(80.0);
        warehouseMetric.setTimestamp(Instant.now());
        warehouseMetric.setTags(List.of("high_priority", "production"));
        
        warehouseAlert = new Alert();
        warehouseAlert.setType("WAREHOUSE");
        warehouseAlert.setSubtype("UTILIZATION");
        warehouseAlert.setSeverity("INFO");
        warehouseAlert.setTimestamp(Instant.now());
        warehouseAlert.setTags(List.of("high_priority", "production"));
        
        warehouseThreshold = new MetricThreshold();
        warehouseThreshold.setType("WAREHOUSE");
        warehouseThreshold.setSubtype("UTILIZATION");
        warehouseThreshold.setValue(95.0);
        warehouseThreshold.setComparison("GREATER_THAN");
        warehouseThreshold.setTags(List.of("high_priority", "production"));
        
        warehouseRule = new AlertRule();
        warehouseRule.setType("WAREHOUSE");
        warehouseRule.setSubtype("UTILIZATION");
        warehouseRule.setThreshold(95.0);
        warehouseRule.setComparison("GREATER_THAN");
        warehouseRule.setTags(List.of("high_priority", "production"));
    }
    
    @Test
    void testDeliveryMonitoring() {
        assertTrue(monitoringService.processMetric(deliveryMetric));
        assertTrue(monitoringService.generateAlert(deliveryMetric));
        assertTrue(monitoringService.validateThreshold(deliveryThreshold));
        assertTrue(monitoringService.evaluateRule(deliveryMetric, deliveryRule));
        
        List<Metric> aggregated = monitoringService.aggregateMetrics(List.of(deliveryMetric));
        assertNotNull(aggregated);
        assertFalse(aggregated.isEmpty());
        
        Map<String, Double> analyzed = monitoringService.analyzeMetrics(List.of(deliveryMetric));
        assertNotNull(analyzed);
        assertTrue(analyzed.containsKey("DELIVERY.SUCCESS_RATE"));
    }
    
    @Test
    void testInventoryMonitoring() {
        assertTrue(monitoringService.processMetric(inventoryMetric));
        assertTrue(monitoringService.generateAlert(inventoryMetric));
        assertTrue(monitoringService.validateThreshold(inventoryThreshold));
        assertTrue(monitoringService.evaluateRule(inventoryMetric, inventoryRule));
        
        List<Metric> aggregated = monitoringService.aggregateMetrics(List.of(inventoryMetric));
        assertNotNull(aggregated);
        assertFalse(aggregated.isEmpty());
        
        Map<String, Double> analyzed = monitoringService.analyzeMetrics(List.of(inventoryMetric));
        assertNotNull(analyzed);
        assertTrue(analyzed.containsKey("INVENTORY.STOCK_LEVEL"));
    }
    
    @Test
    void testWarehouseMonitoring() {
        assertTrue(monitoringService.processMetric(warehouseMetric));
        assertTrue(monitoringService.generateAlert(warehouseMetric));
        assertTrue(monitoringService.validateThreshold(warehouseThreshold));
        assertTrue(monitoringService.evaluateRule(warehouseMetric, warehouseRule));
        
        List<Metric> aggregated = monitoringService.aggregateMetrics(List.of(warehouseMetric));
        assertNotNull(aggregated);
        assertFalse(aggregated.isEmpty());
        
        Map<String, Double> analyzed = monitoringService.analyzeMetrics(List.of(warehouseMetric));
        assertNotNull(analyzed);
        assertTrue(analyzed.containsKey("WAREHOUSE.UTILIZATION"));
    }
    
    @Test
    void testCrossComponentMonitoring() {
        List<Metric> allMetrics = List.of(deliveryMetric, inventoryMetric, warehouseMetric);
        
        assertTrue(monitoringService.processMetrics(allMetrics));
        
        List<Alert> generatedAlerts = monitoringService.generateAlerts(allMetrics);
        assertNotNull(generatedAlerts);
        assertFalse(generatedAlerts.isEmpty());
        
        List<MetricThreshold> evaluatedThresholds = monitoringService.evaluateThresholds(allMetrics);
        assertNotNull(evaluatedThresholds);
        assertFalse(evaluatedThresholds.isEmpty());
        
        List<AlertRule> evaluatedRules = monitoringService.evaluateRules(allMetrics);
        assertNotNull(evaluatedRules);
        assertFalse(evaluatedRules.isEmpty());
    }
    
    @Test
    void testMonitoringPerformance() {
        long startTime = System.currentTimeMillis();
        monitoringService.processMetric(deliveryMetric);
        long deliveryTime = System.currentTimeMillis() - startTime;
        
        startTime = System.currentTimeMillis();
        monitoringService.processMetric(inventoryMetric);
        long inventoryTime = System.currentTimeMillis() - startTime;
        
        startTime = System.currentTimeMillis();
        monitoringService.processMetric(warehouseMetric);
        long warehouseTime = System.currentTimeMillis() - startTime;
        
        assertTrue(deliveryTime < properties.getPerformance().getMaxProcessingTime());
        assertTrue(inventoryTime < properties.getPerformance().getMaxProcessingTime());
        assertTrue(warehouseTime < properties.getPerformance().getMaxProcessingTime());
    }
    
    @Test
    void testMonitoringSecurity() {
        assertTrue(monitoringService.authenticateMetric(deliveryMetric));
        assertTrue(monitoringService.authorizeMetric(inventoryMetric));
        assertTrue(monitoringService.authenticateAlert(warehouseAlert));
        
        Metric encrypted = monitoringService.encryptMetric(deliveryMetric);
        assertNotNull(encrypted);
        
        Alert encryptedAlert = monitoringService.encryptAlert(warehouseAlert);
        assertNotNull(encryptedAlert);
    }
    
    @Test
    void testMonitoringDataQuality() {
        assertTrue(monitoringService.validateMetricData(deliveryMetric));
        assertTrue(monitoringService.validateAlertData(deliveryAlert));
        assertTrue(monitoringService.validateThresholdData(deliveryThreshold));
        assertTrue(monitoringService.validateRuleData(deliveryRule));
        
        assertTrue(monitoringService.cleanMetricData(deliveryMetric));
        assertTrue(monitoringService.cleanAlertData(deliveryAlert));
        assertTrue(monitoringService.cleanThresholdData(deliveryThreshold));
        assertTrue(monitoringService.cleanRuleData(deliveryRule));
    }
    
    @Test
    void testMonitoringDataIntegrity() {
        assertTrue(monitoringService.checkMetricIntegrity(deliveryMetric));
        assertTrue(monitoringService.checkAlertIntegrity(deliveryAlert));
        assertTrue(monitoringService.checkThresholdIntegrity(deliveryThreshold));
        assertTrue(monitoringService.checkRuleIntegrity(deliveryRule));
        
        assertTrue(monitoringService.restoreMetricData(deliveryMetric));
        assertTrue(monitoringService.restoreAlertData(deliveryAlert));
        assertTrue(monitoringService.restoreThresholdData(deliveryThreshold));
        assertTrue(monitoringService.restoreRuleData(deliveryRule));
    }
    
    @Test
    void testMonitoringDataConsistency() {
        assertTrue(monitoringService.checkMetricConsistency(deliveryMetric));
        assertTrue(monitoringService.checkAlertConsistency(deliveryAlert));
        assertTrue(monitoringService.checkThresholdConsistency(deliveryThreshold));
        assertTrue(monitoringService.checkRuleConsistency(deliveryRule));
        
        assertTrue(monitoringService.syncMetricData(deliveryMetric));
        assertTrue(monitoringService.syncAlertData(deliveryAlert));
        assertTrue(monitoringService.syncThresholdData(deliveryThreshold));
        assertTrue(monitoringService.syncRuleData(deliveryRule));
    }
    
    @Test
    void testMonitoringDataAccuracy() {
        assertTrue(monitoringService.validateMetricAccuracy(deliveryMetric));
        assertTrue(monitoringService.validateAlertAccuracy(deliveryAlert));
        assertTrue(monitoringService.validateThresholdAccuracy(deliveryThreshold));
        assertTrue(monitoringService.validateRuleAccuracy(deliveryRule));
        
        assertTrue(monitoringService.correctMetricData(deliveryMetric));
        assertTrue(monitoringService.correctAlertData(deliveryAlert));
        assertTrue(monitoringService.correctThresholdData(deliveryThreshold));
        assertTrue(monitoringService.correctRuleData(deliveryRule));
    }
    
    @Test
    void testMonitoringDataCompleteness() {
        assertTrue(monitoringService.checkMetricCompleteness(deliveryMetric));
        assertTrue(monitoringService.checkAlertCompleteness(deliveryAlert));
        assertTrue(monitoringService.checkThresholdCompleteness(deliveryThreshold));
        assertTrue(monitoringService.checkRuleCompleteness(deliveryRule));
        
        assertTrue(monitoringService.completeMetricData(deliveryMetric));
        assertTrue(monitoringService.completeAlertData(deliveryAlert));
        assertTrue(monitoringService.completeThresholdData(deliveryThreshold));
        assertTrue(monitoringService.completeRuleData(deliveryRule));
    }
    
    @Test
    void testMonitoringDataFreshness() {
        assertTrue(monitoringService.checkMetricFreshness(deliveryMetric));
        assertTrue(monitoringService.checkAlertFreshness(deliveryAlert));
        assertTrue(monitoringService.checkThresholdFreshness(deliveryThreshold));
        assertTrue(monitoringService.checkRuleFreshness(deliveryRule));
        
        assertTrue(monitoringService.updateMetricData(deliveryMetric));
        assertTrue(monitoringService.updateAlertData(deliveryAlert));
        assertTrue(monitoringService.updateThresholdData(deliveryThreshold));
        assertTrue(monitoringService.updateRuleData(deliveryRule));
    }
    
    @Test
    void testMonitoringDataTimeliness() {
        assertTrue(monitoringService.checkMetricTimeliness(deliveryMetric));
        assertTrue(monitoringService.checkAlertTimeliness(deliveryAlert));
        assertTrue(monitoringService.checkThresholdTimeliness(deliveryThreshold));
        assertTrue(monitoringService.checkRuleTimeliness(deliveryRule));
        
        assertTrue(monitoringService.syncMetricTimeliness(deliveryMetric));
        assertTrue(monitoringService.syncAlertTimeliness(deliveryAlert));
        assertTrue(monitoringService.syncThresholdTimeliness(deliveryThreshold));
        assertTrue(monitoringService.syncRuleTimeliness(deliveryRule));
    }
    
    @Test
    void testMonitoringDataTraceability() {
        assertTrue(monitoringService.traceMetricData(deliveryMetric));
        assertTrue(monitoringService.traceAlertData(deliveryAlert));
        assertTrue(monitoringService.traceThresholdData(deliveryThreshold));
        assertTrue(monitoringService.traceRuleData(deliveryRule));
        
        assertTrue(monitoringService.logMetricData(deliveryMetric));
        assertTrue(monitoringService.logAlertData(deliveryAlert));
        assertTrue(monitoringService.logThresholdData(deliveryThreshold));
        assertTrue(monitoringService.logRuleData(deliveryRule));
    }
    
    @Test
    void testMonitoringDataAudit() {
        assertTrue(monitoringService.auditMetricData(deliveryMetric));
        assertTrue(monitoringService.auditAlertData(deliveryAlert));
        assertTrue(monitoringService.auditThresholdData(deliveryThreshold));
        assertTrue(monitoringService.auditRuleData(deliveryRule));
        
        assertTrue(monitoringService.generateMetricAudit(deliveryMetric));
        assertTrue(monitoringService.generateAlertAudit(deliveryAlert));
        assertTrue(monitoringService.generateThresholdAudit(deliveryThreshold));
        assertTrue(monitoringService.generateRuleAudit(deliveryRule));
    }
    
    @Test
    void testMonitoringDataValidation() {
        assertTrue(monitoringService.validateMetric(deliveryMetric));
        assertTrue(monitoringService.validateAlert(deliveryAlert));
        assertTrue(monitoringService.validateThreshold(deliveryThreshold));
        assertTrue(monitoringService.validateRule(deliveryRule));
        
        assertTrue(monitoringService.validateMetricType(deliveryMetric.getType()));
        assertTrue(monitoringService.validateAlertType(deliveryAlert.getType()));
        assertTrue(monitoringService.validateThresholdType(deliveryThreshold.getType()));
        assertTrue(monitoringService.validateRuleType(deliveryRule.getType()));
    }
    
    @Test
    void testMonitoringDataTransformation() {
        Metric transformed = monitoringService.transformMetric(deliveryMetric);
        assertNotNull(transformed);
        
        Alert transformedAlert = monitoringService.transformAlert(deliveryAlert);
        assertNotNull(transformedAlert);
        
        MetricThreshold transformedThreshold = monitoringService.transformThreshold(deliveryThreshold);
        assertNotNull(transformedThreshold);
        
        AlertRule transformedRule = monitoringService.transformRule(deliveryRule);
        assertNotNull(transformedRule);
    }
    
    @Test
    void testMonitoringDataNormalization() {
        Metric normalized = monitoringService.normalizeMetric(deliveryMetric);
        assertNotNull(normalized);
        
        Alert normalizedAlert = monitoringService.normalizeAlert(deliveryAlert);
        assertNotNull(normalizedAlert);
        
        MetricThreshold normalizedThreshold = monitoringService.normalizeThreshold(deliveryThreshold);
        assertNotNull(normalizedThreshold);
        
        AlertRule normalizedRule = monitoringService.normalizeRule(deliveryRule);
        assertNotNull(normalizedRule);
    }
    
    @Test
    void testMonitoringDataEncoding() {
        String encoded = monitoringService.encodeMetric(deliveryMetric);
        assertNotNull(encoded);
        
        String encodedAlert = monitoringService.encodeAlert(deliveryAlert);
        assertNotNull(encodedAlert);
        
        String encodedThreshold = monitoringService.encodeThreshold(deliveryThreshold);
        assertNotNull(encodedThreshold);
        
        String encodedRule = monitoringService.encodeRule(deliveryRule);
        assertNotNull(encodedRule);
    }
    
    @Test
    void testMonitoringDataDecoding() {
        String encoded = monitoringService.encodeMetric(deliveryMetric);
        Metric decoded = monitoringService.decodeMetric(encoded);
        assertNotNull(decoded);
        
        String encodedAlert = monitoringService.encodeAlert(deliveryAlert);
        Alert decodedAlert = monitoringService.decodeAlert(encodedAlert);
        assertNotNull(decodedAlert);
        
        String encodedThreshold = monitoringService.encodeThreshold(deliveryThreshold);
        MetricThreshold decodedThreshold = monitoringService.decodeThreshold(encodedThreshold);
        assertNotNull(decodedThreshold);
        
        String encodedRule = monitoringService.encodeRule(deliveryRule);
        AlertRule decodedRule = monitoringService.decodeRule(encodedRule);
        assertNotNull(decodedRule);
    }
    
    @Test
    void testMonitoringDataSerialization() {
        String serialized = monitoringService.serializeMetric(deliveryMetric);
        assertNotNull(serialized);
        
        String serializedAlert = monitoringService.serializeAlert(deliveryAlert);
        assertNotNull(serializedAlert);
        
        String serializedThreshold = monitoringService.serializeThreshold(deliveryThreshold);
        assertNotNull(serializedThreshold);
        
        String serializedRule = monitoringService.serializeRule(deliveryRule);
        assertNotNull(serializedRule);
    }
    
    @Test
    void testMonitoringDataDeserialization() {
        String serialized = monitoringService.serializeMetric(deliveryMetric);
        Metric deserialized = monitoringService.deserializeMetric(serialized);
        assertNotNull(deserialized);
        
        String serializedAlert = monitoringService.serializeAlert(deliveryAlert);
        Alert deserializedAlert = monitoringService.deserializeAlert(serializedAlert);
        assertNotNull(deserializedAlert);
        
        String serializedThreshold = monitoringService.serializeThreshold(deliveryThreshold);
        MetricThreshold deserializedThreshold = monitoringService.deserializeThreshold(serializedThreshold);
        assertNotNull(deserializedThreshold);
        
        String serializedRule = monitoringService.serializeRule(deliveryRule);
        AlertRule deserializedRule = monitoringService.deserializeRule(serializedRule);
        assertNotNull(deserializedRule);
    }
    
    @Test
    void testMonitoringDataCompression() {
        byte[] compressed = monitoringService.compressMetric(deliveryMetric);
        assertNotNull(compressed);
        
        byte[] compressedAlert = monitoringService.compressAlert(deliveryAlert);
        assertNotNull(compressedAlert);
        
        byte[] compressedThreshold = monitoringService.compressThreshold(deliveryThreshold);
        assertNotNull(compressedThreshold);
        
        byte[] compressedRule = monitoringService.compressRule(deliveryRule);
        assertNotNull(compressedRule);
    }
    
    @Test
    void testMonitoringDataDecompression() {
        byte[] compressed = monitoringService.compressMetric(deliveryMetric);
        Metric decompressed = monitoringService.decompressMetric(compressed);
        assertNotNull(decompressed);
        
        byte[] compressedAlert = monitoringService.compressAlert(deliveryAlert);
        Alert decompressedAlert = monitoringService.decompressAlert(compressedAlert);
        assertNotNull(decompressedAlert);
        
        byte[] compressedThreshold = monitoringService.compressThreshold(deliveryThreshold);
        MetricThreshold decompressedThreshold = monitoringService.decompressThreshold(compressedThreshold);
        assertNotNull(decompressedThreshold);
        
        byte[] compressedRule = monitoringService.compressRule(deliveryRule);
        AlertRule decompressedRule = monitoringService.decompressRule(compressedRule);
        assertNotNull(decompressedRule);
    }
    
    @Test
    void testMonitoringDataEncryption() {
        byte[] encrypted = monitoringService.encryptMetric(deliveryMetric);
        assertNotNull(encrypted);
        
        byte[] encryptedAlert = monitoringService.encryptAlert(deliveryAlert);
        assertNotNull(encryptedAlert);
        
        byte[] encryptedThreshold = monitoringService.encryptThreshold(deliveryThreshold);
        assertNotNull(encryptedThreshold);
        
        byte[] encryptedRule = monitoringService.encryptRule(deliveryRule);
        assertNotNull(encryptedRule);
    }
    
    @Test
    void testMonitoringDataDecryption() {
        byte[] encrypted = monitoringService.encryptMetric(deliveryMetric);
        Metric decrypted = monitoringService.decryptMetric(encrypted);
        assertNotNull(decrypted);
        
        byte[] encryptedAlert = monitoringService.encryptAlert(deliveryAlert);
        Alert decryptedAlert = monitoringService.decryptAlert(encryptedAlert);
        assertNotNull(decryptedAlert);
        
        byte[] encryptedThreshold = monitoringService.encryptThreshold(deliveryThreshold);
        MetricThreshold decryptedThreshold = monitoringService.decryptThreshold(encryptedThreshold);
        assertNotNull(decryptedThreshold);
        
        byte[] encryptedRule = monitoringService.encryptRule(deliveryRule);
        AlertRule decryptedRule = monitoringService.decryptRule(encryptedRule);
        assertNotNull(decryptedRule);
    }
    
    @Test
    void testMonitoringDataCaching() {
        assertTrue(monitoringService.cacheMetric(deliveryMetric));
        assertTrue(monitoringService.cacheAlert(deliveryAlert));
        assertTrue(monitoringService.cacheThreshold(deliveryThreshold));
        assertTrue(monitoringService.cacheRule(deliveryRule));
    }
    
    @Test
    void testMonitoringDataPersistence() {
        assertTrue(monitoringService.persistMetric(deliveryMetric));
        assertTrue(monitoringService.persistAlert(deliveryAlert));
        assertTrue(monitoringService.persistThreshold(deliveryThreshold));
        assertTrue(monitoringService.persistRule(deliveryRule));
    }
    
    @Test
    void testMonitoringDataExport() {
        assertTrue(monitoringService.exportMetric(deliveryMetric));
        assertTrue(monitoringService.exportAlert(deliveryAlert));
        assertTrue(monitoringService.exportThreshold(deliveryThreshold));
        assertTrue(monitoringService.exportRule(deliveryRule));
    }
    
    @Test
    void testMonitoringDataImport() {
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
    void testMonitoringDataBackup() {
        assertTrue(monitoringService.backupMetrics());
        assertTrue(monitoringService.backupAlerts());
        assertTrue(monitoringService.backupThresholds());
        assertTrue(monitoringService.backupRules());
    }
    
    @Test
    void testMonitoringDataRestore() {
        assertTrue(monitoringService.restoreMetrics());
        assertTrue(monitoringService.restoreAlerts());
        assertTrue(monitoringService.restoreThresholds());
        assertTrue(monitoringService.restoreRules());
    }
    
    @Test
    void testMonitoringDataCleanup() {
        assertTrue(monitoringService.cleanupMetrics());
        assertTrue(monitoringService.cleanupAlerts());
        assertTrue(monitoringService.cleanupThresholds());
        assertTrue(monitoringService.cleanupRules());
    }
}
