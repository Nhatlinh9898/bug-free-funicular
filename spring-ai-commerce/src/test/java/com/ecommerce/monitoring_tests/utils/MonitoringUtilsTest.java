package com.ecommerce.monitoring_tests.utils;

import com.ecommerce.logistics.monitoring.utils.MonitoringUtils;
import com.ecommerce.logistics.monitoring.config.MonitoringProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class MonitoringUtilsTest {
    
    @Autowired
    private MonitoringUtils monitoringUtils;
    
    @Autowired
    private MonitoringProperties properties;
    
    private Map<String, Object> testMetrics;
    
    @BeforeEach
    void setUp() {
        testMetrics = new HashMap<>();
        testMetrics.put("cpu_usage", 75.0);
        testMetrics.put("memory_usage", 80.0);
        testMetrics.put("disk_usage", 85.0);
        testMetrics.put("delivery_delay", 15.0);
        testMetrics.put("battery_level", 20.0);
        testMetrics.put("success_rate", 92.0);
    }
    
    @Test
    void testMetricValidation() {
        // Test valid metrics
        assertTrue(monitoringUtils.validateMetrics(testMetrics));
        
        // Test invalid metric type
        testMetrics.put("invalid_metric", "not_a_number");
        assertFalse(monitoringUtils.validateMetrics(testMetrics));
        
        // Test invalid metric value
        testMetrics.put("cpu_usage", 105.0);
        assertFalse(monitoringUtils.validateMetrics(testMetrics));
        
        // Test missing required metric
        testMetrics.remove("cpu_usage");
        assertFalse(monitoringUtils.validateMetrics(testMetrics));
    }
    
    @Test
    void testThresholdValidation() {
        // Test valid thresholds
        assertTrue(monitoringUtils.validateThresholds(properties.getThresholds()));
        
        // Test invalid delivery threshold
        properties.getThresholds().getDelivery().setDelay(-1);
        assertFalse(monitoringUtils.validateThresholds(properties.getThresholds()));
        
        // Test invalid route threshold
        properties.getThresholds().getRoute().setOptimization(105);
        assertFalse(monitoringUtils.validateThresholds(properties.getThresholds()));
        
        // Test invalid demand threshold
        properties.getThresholds().getDemand().setForecastError(-1);
        assertFalse(monitoringUtils.validateThresholds(properties.getThresholds()));
    }
    
    @Test
    void testAlertGeneration() {
        // Test alert generation for CPU usage
        Map<String, Object> cpuMetrics = new HashMap<>();
        cpuMetrics.put("cpu_usage", 95.0);
        
        boolean alert = monitoringUtils.generateAlert(cpuMetrics, "CPU_USAGE", properties.getPerformance().getCpu().getCritical());
        assertTrue(alert);
        
        // Test alert generation for memory usage
        Map<String, Object> memoryMetrics = new HashMap<>();
        memoryMetrics.put("memory_usage", 95.0);
        
        alert = monitoringUtils.generateAlert(memoryMetrics, "MEMORY_USAGE", properties.getPerformance().getMemory().getCritical());
        assertTrue(alert);
        
        // Test alert generation for delivery delay
        Map<String, Object> deliveryMetrics = new HashMap<>();
        deliveryMetrics.put("delivery_delay", 30.0);
        
        alert = monitoringUtils.generateAlert(deliveryMetrics, "DELIVERY_DELAY", properties.getThresholds().getDelivery().getDelay());
        assertTrue(alert);
    }
    
    @Test
    void testMetricAggregation() {
        // Test metric aggregation
        Map<String, Object> aggregated = monitoringUtils.aggregateMetrics(testMetrics);
        assertNotNull(aggregated);
        assertTrue(aggregated.containsKey("cpu_usage"));
        assertTrue(aggregated.containsKey("memory_usage"));
        assertTrue(aggregated.containsKey("disk_usage"));
        
        // Test invalid metric aggregation
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("invalid_metric", "not_a_number");
        
        aggregated = monitoringUtils.aggregateMetrics(invalidMetrics);
        assertNull(aggregated);
    }
    
    @Test
    void testMetricAnalysis() {
        // Test metric analysis
        Map<String, Double> analysis = monitoringUtils.analyzeMetrics(testMetrics);
        assertNotNull(analysis);
        assertTrue(analysis.containsKey("cpu_usage"));
        assertTrue(analysis.containsKey("memory_usage"));
        assertTrue(analysis.containsKey("disk_usage"));
        
        // Test invalid metric analysis
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("invalid_metric", "not_a_number");
        
        analysis = monitoringUtils.analyzeMetrics(invalidMetrics);
        assertNull(analysis);
    }
    
    @Test
    void testMetricForecasting() {
        // Test metric forecasting
        Map<String, Double> forecast = monitoringUtils.forecastMetrics(testMetrics);
        assertNotNull(forecast);
        assertTrue(forecast.containsKey("cpu_usage"));
        assertTrue(forecast.containsKey("memory_usage"));
        assertTrue(forecast.containsKey("disk_usage"));
        
        // Test invalid metric forecasting
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("invalid_metric", "not_a_number");
        
        forecast = monitoringUtils.forecastMetrics(invalidMetrics);
        assertNull(forecast);
    }
    
    @Test
    void testAnomalyDetection() {
        // Test anomaly detection
        boolean anomaly = monitoringUtils.detectAnomaly(testMetrics);
        assertFalse(anomaly);
        
        // Test anomaly detection with invalid metrics
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("cpu_usage", 105.0);
        
        anomaly = monitoringUtils.detectAnomaly(invalidMetrics);
        assertTrue(anomaly);
    }
    
    @Test
    void testPatternRecognition() {
        // Test pattern recognition
        Map<String, String> patterns = monitoringUtils.recognizePatterns(testMetrics);
        assertNotNull(patterns);
        assertTrue(patterns.containsKey("cpu_usage"));
        assertTrue(patterns.containsKey("memory_usage"));
        assertTrue(patterns.containsKey("disk_usage"));
        
        // Test pattern recognition with invalid metrics
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("invalid_metric", "not_a_number");
        
        patterns = monitoringUtils.recognizePatterns(invalidMetrics);
        assertNull(patterns);
    }
    
    @Test
    void testClusterAnalysis() {
        // Test cluster analysis
        Map<String, Integer> clusters = monitoringUtils.analyzeClusters(testMetrics);
        assertNotNull(clusters);
        assertTrue(clusters.containsKey("cpu_usage"));
        assertTrue(clusters.containsKey("memory_usage"));
        assertTrue(clusters.containsKey("disk_usage"));
        
        // Test cluster analysis with invalid metrics
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("invalid_metric", "not_a_number");
        
        clusters = monitoringUtils.analyzeClusters(invalidMetrics);
        assertNull(clusters);
    }
    
    @Test
    void testTimeSeriesAnalysis() {
        // Test time series analysis
        Map<String, Double[]> timeSeries = monitoringUtils.analyzeTimeSeries(testMetrics);
        assertNotNull(timeSeries);
        assertTrue(timeSeries.containsKey("cpu_usage"));
        assertTrue(timeSeries.containsKey("memory_usage"));
        assertTrue(timeSeries.containsKey("disk_usage"));
        
        // Test time series analysis with invalid metrics
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("invalid_metric", "not_a_number");
        
        timeSeries = monitoringUtils.analyzeTimeSeries(invalidMetrics);
        assertNull(timeSeries);
    }
    
    @Test
    void testSeasonalityAnalysis() {
        // Test seasonality analysis
        Map<String, Double[]> seasonality = monitoringUtils.analyzeSeasonality(testMetrics);
        assertNotNull(seasonality);
        assertTrue(seasonality.containsKey("cpu_usage"));
        assertTrue(seasonality.containsKey("memory_usage"));
        assertTrue(seasonality.containsKey("disk_usage"));
        
        // Test seasonality analysis with invalid metrics
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("invalid_metric", "not_a_number");
        
        seasonality = monitoringUtils.analyzeSeasonality(invalidMetrics);
        assertNull(seasonality);
    }
    
    @Test
    void testTrendAnalysis() {
        // Test trend analysis
        Map<String, Double[]> trend = monitoringUtils.analyzeTrend(testMetrics);
        assertNotNull(trend);
        assertTrue(trend.containsKey("cpu_usage"));
        assertTrue(trend.containsKey("memory_usage"));
        assertTrue(trend.containsKey("disk_usage"));
        
        // Test trend analysis with invalid metrics
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("invalid_metric", "not_a_number");
        
        trend = monitoringUtils.analyzeTrend(invalidMetrics);
        assertNull(trend);
    }
    
    @Test
    void testCorrelationAnalysis() {
        // Test correlation analysis
        Map<String, Double> correlation = monitoringUtils.analyzeCorrelation(testMetrics);
        assertNotNull(correlation);
        assertTrue(correlation.containsKey("cpu_usage"));
        assertTrue(correlation.containsKey("memory_usage"));
        assertTrue(correlation.containsKey("disk_usage"));
        
        // Test correlation analysis with invalid metrics
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("invalid_metric", "not_a_number");
        
        correlation = monitoringUtils.analyzeCorrelation(invalidMetrics);
        assertNull(correlation);
    }
    
    @Test
    void testMetricTransformation() {
        // Test metric transformation
        Map<String, Object> transformed = monitoringUtils.transformMetrics(testMetrics);
        assertNotNull(transformed);
        assertTrue(transformed.containsKey("cpu_usage"));
        assertTrue(transformed.containsKey("memory_usage"));
        assertTrue(transformed.containsKey("disk_usage"));
        
        // Test metric transformation with invalid metrics
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("invalid_metric", "not_a_number");
        
        transformed = monitoringUtils.transformMetrics(invalidMetrics);
        assertNull(transformed);
    }
    
    @Test
    void testMetricNormalization() {
        // Test metric normalization
        Map<String, Double> normalized = monitoringUtils.normalizeMetrics(testMetrics);
        assertNotNull(normalized);
        assertTrue(normalized.containsKey("cpu_usage"));
        assertTrue(normalized.containsKey("memory_usage"));
        assertTrue(normalized.containsKey("disk_usage"));
        
        // Test metric normalization with invalid metrics
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("invalid_metric", "not_a_number");
        
        normalized = monitoringUtils.normalizeMetrics(invalidMetrics);
        assertNull(normalized);
    }
    
    @Test
    void testMetricScaling() {
        // Test metric scaling
        Map<String, Double> scaled = monitoringUtils.scaleMetrics(testMetrics);
        assertNotNull(scaled);
        assertTrue(scaled.containsKey("cpu_usage"));
        assertTrue(scaled.containsKey("memory_usage"));
        assertTrue(scaled.containsKey("disk_usage"));
        
        // Test metric scaling with invalid metrics
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("invalid_metric", "not_a_number");
        
        scaled = monitoringUtils.scaleMetrics(invalidMetrics);
        assertNull(scaled);
    }
    
    @Test
    void testMetricEncoding() {
        // Test metric encoding
        Map<String, String> encoded = monitoringUtils.encodeMetrics(testMetrics);
        assertNotNull(encoded);
        assertTrue(encoded.containsKey("cpu_usage"));
        assertTrue(encoded.containsKey("memory_usage"));
        assertTrue(encoded.containsKey("disk_usage"));
        
        // Test metric encoding with invalid metrics
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("invalid_metric", "not_a_number");
        
        encoded = monitoringUtils.encodeMetrics(invalidMetrics);
        assertNull(encoded);
    }
    
    @Test
    void testMetricDecoding() {
        // Test metric decoding
        Map<String, Object> decoded = monitoringUtils.decodeMetrics(testMetrics);
        assertNotNull(decoded);
        assertTrue(decoded.containsKey("cpu_usage"));
        assertTrue(decoded.containsKey("memory_usage"));
        assertTrue(decoded.containsKey("disk_usage"));
        
        // Test metric decoding with invalid metrics
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("invalid_metric", "not_a_number");
        
        decoded = monitoringUtils.decodeMetrics(invalidMetrics);
        assertNull(decoded);
    }
    
    @Test
    void testMetricSerialization() {
        // Test metric serialization
        String serialized = monitoringUtils.serializeMetrics(testMetrics);
        assertNotNull(serialized);
        
        // Test metric deserialization
        Map<String, Object> deserialized = monitoringUtils.deserializeMetrics(serialized);
        assertNotNull(deserialized);
        assertTrue(deserialized.containsKey("cpu_usage"));
        assertTrue(deserialized.containsKey("memory_usage"));
        assertTrue(deserialized.containsKey("disk_usage"));
        
        // Test serialization with invalid metrics
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("invalid_metric", "not_a_number");
        
        serialized = monitoringUtils.serializeMetrics(invalidMetrics);
        assertNull(serialized);
    }
    
    @Test
    void testMetricCompression() {
        // Test metric compression
        byte[] compressed = monitoringUtils.compressMetrics(testMetrics);
        assertNotNull(compressed);
        
        // Test metric decompression
        Map<String, Object> decompressed = monitoringUtils.decompressMetrics(compressed);
        assertNotNull(decompressed);
        assertTrue(decompressed.containsKey("cpu_usage"));
        assertTrue(decompressed.containsKey("memory_usage"));
        assertTrue(decompressed.containsKey("disk_usage"));
        
        // Test compression with invalid metrics
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("invalid_metric", "not_a_number");
        
        compressed = monitoringUtils.compressMetrics(invalidMetrics);
        assertNull(compressed);
    }
    
    @Test
    void testMetricEncryption() {
        // Test metric encryption
        byte[] encrypted = monitoringUtils.encryptMetrics(testMetrics);
        assertNotNull(encrypted);
        
        // Test metric decryption
        Map<String, Object> decrypted = monitoringUtils.decryptMetrics(encrypted);
        assertNotNull(decrypted);
        assertTrue(decrypted.containsKey("cpu_usage"));
        assertTrue(decrypted.containsKey("memory_usage"));
        assertTrue(decrypted.containsKey("disk_usage"));
        
        // Test encryption with invalid metrics
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("invalid_metric", "not_a_number");
        
        encrypted = monitoringUtils.encryptMetrics(invalidMetrics);
        assertNull(encrypted);
    }
    
    @Test
    void testMetricCaching() {
        // Test metric caching
        boolean cached = monitoringUtils.cacheMetrics(testMetrics);
        assertTrue(cached);
        
        // Test metric retrieval from cache
        Map<String, Object> retrieved = monitoringUtils.getMetricsFromCache();
        assertNotNull(retrieved);
        assertTrue(retrieved.containsKey("cpu_usage"));
        assertTrue(retrieved.containsKey("memory_usage"));
        assertTrue(retrieved.containsKey("disk_usage"));
        
        // Test caching with invalid metrics
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("invalid_metric", "not_a_number");
        
        cached = monitoringUtils.cacheMetrics(invalidMetrics);
        assertFalse(cached);
    }
    
    @Test
    void testMetricPersistence() {
        // Test metric persistence
        boolean persisted = monitoringUtils.persistMetrics(testMetrics);
        assertTrue(persisted);
        
        // Test metric retrieval from persistence
        Map<String, Object> retrieved = monitoringUtils.getMetricsFromPersistence();
        assertNotNull(retrieved);
        assertTrue(retrieved.containsKey("cpu_usage"));
        assertTrue(retrieved.containsKey("memory_usage"));
        assertTrue(retrieved.containsKey("disk_usage"));
        
        // Test persistence with invalid metrics
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("invalid_metric", "not_a_number");
        
        persisted = monitoringUtils.persistMetrics(invalidMetrics);
        assertFalse(persisted);
    }
    
    @Test
    void testMetricExport() {
        // Test metric export to CSV
        boolean exported = monitoringUtils.exportMetricsToCSV(testMetrics);
        assertTrue(exported);
        
        // Test metric export to JSON
        exported = monitoringUtils.exportMetricsToJSON(testMetrics);
        assertTrue(exported);
        
        // Test metric export to XML
        exported = monitoringUtils.exportMetricsToXML(testMetrics);
        assertTrue(exported);
        
        // Test export with invalid metrics
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("invalid_metric", "not_a_number");
        
        exported = monitoringUtils.exportMetricsToCSV(invalidMetrics);
        assertFalse(exported);
    }
    
    @Test
    void testMetricImport() {
        // Test metric import from CSV
        Map<String, Object> imported = monitoringUtils.importMetricsFromCSV();
        assertNotNull(imported);
        assertTrue(imported.containsKey("cpu_usage"));
        assertTrue(imported.containsKey("memory_usage"));
        assertTrue(imported.containsKey("disk_usage"));
        
        // Test metric import from JSON
        imported = monitoringUtils.importMetricsFromJSON();
        assertNotNull(imported);
        assertTrue(imported.containsKey("cpu_usage"));
        assertTrue(imported.containsKey("memory_usage"));
        assertTrue(imported.containsKey("disk_usage"));
        
        // Test metric import from XML
        imported = monitoringUtils.importMetricsFromXML();
        assertNotNull(imported);
        assertTrue(imported.containsKey("cpu_usage"));
        assertTrue(imported.containsKey("memory_usage"));
        assertTrue(imported.containsKey("disk_usage"));
    }
    
    @Test
    void testMetricBackup() {
        // Test metric backup
        boolean backedUp = monitoringUtils.backupMetrics(testMetrics);
        assertTrue(backedUp);
        
        // Test metric restore from backup
        Map<String, Object> restored = monitoringUtils.restoreMetricsFromBackup();
        assertNotNull(restored);
        assertTrue(restored.containsKey("cpu_usage"));
        assertTrue(restored.containsKey("memory_usage"));
        assertTrue(restored.containsKey("disk_usage"));
        
        // Test backup with invalid metrics
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("invalid_metric", "not_a_number");
        
        backedUp = monitoringUtils.backupMetrics(invalidMetrics);
        assertFalse(backedUp);
    }
    
    @Test
    void testMetricCleanup() {
        // Test metric cleanup
        boolean cleaned = monitoringUtils.cleanupMetrics();
        assertTrue(cleaned);
        
        // Test cleanup with invalid metrics
        Map<String, Object> invalidMetrics = new HashMap<>();
        invalidMetrics.put("invalid_metric", "not_a_number");
        
        cleaned = monitoringUtils.cleanupMetrics(invalidMetrics);
        assertFalse(cleaned);
    }
    
    @Test
    void testMetricValidationRules() {
        // Test metric validation rules
        assertTrue(monitoringUtils.validateMetric("cpu_usage", 75.0));
        assertTrue(monitoringUtils.validateMetric("memory_usage", 80.0));
        assertTrue(monitoringUtils.validateMetric("disk_usage", 85.0));
        
        // Test invalid metric validation
        assertFalse(monitoringUtils.validateMetric("invalid_metric", "not_a_number"));
        assertFalse(monitoringUtils.validateMetric("cpu_usage", 105.0));
        assertFalse(monitoringUtils.validateMetric("memory_usage", -1.0));
    }
    
    @Test
    void testMetricTransformationRules() {
        // Test metric transformation rules
        Map<String, Object> transformed = monitoringUtils.transformMetric("cpu_usage", 75.0);
        assertNotNull(transformed);
        assertTrue(transformed.containsKey("cpu_usage"));
        
        // Test invalid metric transformation
        transformed = monitoringUtils.transformMetric("invalid_metric", "not_a_number");
        assertNull(transformed);
    }
    
    @Test
    void testMetricNormalizationRules() {
        // Test metric normalization rules
        Double normalized = monitoringUtils.normalizeMetric("cpu_usage", 75.0);
        assertNotNull(normalized);
        assertTrue(normalized >= 0 && normalized <= 1);
        
        // Test invalid metric normalization
        normalized = monitoringUtils.normalizeMetric("invalid_metric", "not_a_number");
        assertNull(normalized);
    }
    
    @Test
    void testMetricScalingRules() {
        // Test metric scaling rules
        Double scaled = monitoringUtils.scaleMetric("cpu_usage", 75.0);
        assertNotNull(scaled);
        assertTrue(scaled >= 0 && scaled <= 100);
        
        // Test invalid metric scaling
        scaled = monitoringUtils.scaleMetric("invalid_metric", "not_a_number");
        assertNull(scaled);
    }
    
    @Test
    void testMetricEncodingRules() {
        // Test metric encoding rules
        String encoded = monitoringUtils.encodeMetric("cpu_usage", 75.0);
        assertNotNull(encoded);
        
        // Test invalid metric encoding
        encoded = monitoringUtils.encodeMetric("invalid_metric", "not_a_number");
        assertNull(encoded);
    }
    
    @Test
    void testMetricDecodingRules() {
        // Test metric decoding rules
        Double decoded = monitoringUtils.decodeMetric("cpu_usage", "75.0");
        assertNotNull(decoded);
        assertEquals(75.0, decoded);
        
        // Test invalid metric decoding
        decoded = monitoringUtils.decodeMetric("invalid_metric", "not_a_number");
        assertNull(decoded);
    }
    
    @Test
    void testMetricSerializationRules() {
        // Test metric serialization rules
        String serialized = monitoringUtils.serializeMetric("cpu_usage", 75.0);
        assertNotNull(serialized);
        
        // Test invalid metric serialization
        serialized = monitoringUtils.serializeMetric("invalid_metric", "not_a_number");
        assertNull(serialized);
    }
    
    @Test
    void testMetricCompressionRules() {
        // Test metric compression rules
        byte[] compressed = monitoringUtils.compressMetric("cpu_usage", 75.0);
        assertNotNull(compressed);
        
        // Test invalid metric compression
        compressed = monitoringUtils.compressMetric("invalid_metric", "not_a_number");
        assertNull(compressed);
    }
    
    @Test
    void testMetricEncryptionRules() {
        // Test metric encryption rules
        byte[] encrypted = monitoringUtils.encryptMetric("cpu_usage", 75.0);
        assertNotNull(encrypted);
        
        // Test invalid metric encryption
        encrypted = monitoringUtils.encryptMetric("invalid_metric", "not_a_number");
        assertNull(encrypted);
    }
    
    @Test
    void testMetricCachingRules() {
        // Test metric caching rules
        boolean cached = monitoringUtils.cacheMetric("cpu_usage", 75.0);
        assertTrue(cached);
        
        // Test invalid metric caching
        cached = monitoringUtils.cacheMetric("invalid_metric", "not_a_number");
        assertFalse(cached);
    }
    
    @Test
    void testMetricPersistenceRules() {
        // Test metric persistence rules
        boolean persisted = monitoringUtils.persistMetric("cpu_usage", 75.0);
        assertTrue(persisted);
        
        // Test invalid metric persistence
        persisted = monitoringUtils.persistMetric("invalid_metric", "not_a_number");
        assertFalse(persisted);
    }
    
    @Test
    void testMetricExportRules() {
        // Test metric export rules
        boolean exported = monitoringUtils.exportMetric("cpu_usage", 75.0);
        assertTrue(exported);
        
        // Test invalid metric export
        exported = monitoringUtils.exportMetric("invalid_metric", "not_a_number");
        assertFalse(exported);
    }
    
    @Test
    void testMetricImportRules() {
        // Test metric import rules
        Double imported = monitoringUtils.importMetric("cpu_usage");
        assertNotNull(imported);
        
        // Test invalid metric import
        imported = monitoringUtils.importMetric("invalid_metric");
        assertNull(imported);
    }
    
    @Test
    void testMetricBackupRules() {
        // Test metric backup rules
        boolean backedUp = monitoringUtils.backupMetric("cpu_usage", 75.0);
        assertTrue(backedUp);
        
        // Test invalid metric backup
        backedUp = monitoringUtils.backupMetric("invalid_metric", "not_a_number");
        assertFalse(backedUp);
    }
    
    @Test
    void testMetricCleanupRules() {
        // Test metric cleanup rules
        boolean cleaned = monitoringUtils.cleanupMetric("cpu_usage");
        assertTrue(cleaned);
        
        // Test invalid metric cleanup
        cleaned = monitoringUtils.cleanupMetric("invalid_metric");
        assertFalse(cleaned);
    }
}
