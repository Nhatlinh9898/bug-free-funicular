package com.ecommerce.monitoring_tests.config;

import com.ecommerce.logistics.monitoring.config.MonitoringProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class MonitoringConfigAdvancedTest {
    
    @Autowired
    private MonitoringProperties properties;
    
    @BeforeEach
    void setUp() {
        // Reset properties to default values
        properties.setCollection(new MonitoringProperties.Collection());
        properties.getCollection().setInterval(60);
        properties.getCollection().setHistory(new MonitoringProperties.History());
        properties.getCollection().getHistory().setSize(1000);
        properties.getCollection().setBatch(new MonitoringProperties.Batch());
        properties.getCollection().getBatch().setSize(100);
    }
    
    @Test
    void testCollectionAdvancedConfiguration() {
        // Test collection interval edge cases
        properties.getCollection().setInterval(1);
        assertEquals(1, properties.getCollection().getInterval());
        
        properties.getCollection().setInterval(3600);
        assertEquals(3600, properties.getCollection().getInterval());
        
        // Test history size edge cases
        properties.getCollection().getHistory().setSize(1);
        assertEquals(1, properties.getCollection().getHistory().getSize());
        
        properties.getCollection().getHistory().setSize(1000000);
        assertEquals(1000000, properties.getCollection().getHistory().getSize());
        
        // Test batch size edge cases
        properties.getCollection().getBatch().setSize(1);
        assertEquals(1, properties.getCollection().getBatch().getSize());
        
        properties.getCollection().getBatch().setSize(10000);
        assertEquals(10000, properties.getCollection().getBatch().getSize());
    }
    
    @Test
    void testThresholdAdvancedConfiguration() {
        // Test delivery thresholds edge cases
        properties.getThresholds().getDelivery().setDelay(0);
        assertEquals(0, properties.getThresholds().getDelivery().getDelay());
        
        properties.getThresholds().getDelivery().setBattery(0);
        assertEquals(0, properties.getThresholds().getDelivery().getBattery());
        
        properties.getThresholds().getDelivery().setSuccessRate(0);
        assertEquals(0, properties.getThresholds().getDelivery().getSuccessRate());
        
        // Test route thresholds edge cases
        properties.getThresholds().getRoute().setOptimization(0);
        assertEquals(0, properties.getThresholds().getRoute().getOptimization());
        
        properties.getThresholds().getRoute().setTraffic(0);
        assertEquals(0, properties.getThresholds().getRoute().getTraffic());
        
        properties.getThresholds().getRoute().setMaintenance(0);
        assertEquals(0, properties.getThresholds().getRoute().getMaintenance());
        
        // Test demand thresholds edge cases
        properties.getThresholds().getDemand().setForecastError(0);
        assertEquals(0, properties.getThresholds().getDemand().getForecastError());
        
        properties.getThresholds().getDemand().setInventory(0);
        assertEquals(0, properties.getThresholds().getDemand().getInventory());
        
        properties.getThresholds().getDemand().setMarketRisk(0);
        assertEquals(0, properties.getThresholds().getDemand().getMarketRisk());
    }
    
    @Test
    void testAlertAdvancedConfiguration() {
        // Test delivery alerts edge cases
        properties.getAlerts().getDelivery().setDelay(0);
        assertEquals(0, properties.getAlerts().getDelivery().getDelay());
        
        properties.getAlerts().getDelivery().setBattery(0);
        assertEquals(0, properties.getAlerts().getDelivery().getBattery());
        
        // Test route alerts edge cases
        properties.getAlerts().getRoute().setOptimization(0);
        assertEquals(0, properties.getAlerts().getRoute().getOptimization());
        
        properties.getAlerts().getRoute().setTraffic(0);
        assertEquals(0, properties.getAlerts().getRoute().getTraffic());
        
        // Test demand alerts edge cases
        properties.getAlerts().getDemand().setForecastError(0);
        assertEquals(0, properties.getAlerts().getDemand().getForecastError());
        
        properties.getAlerts().getDemand().setInventory(0);
        assertEquals(0, properties.getAlerts().getDemand().getInventory());
    }
    
    @Test
    void testPerformanceAdvancedConfiguration() {
        // Test CPU thresholds edge cases
        properties.getPerformance().getCpu().setWarning(0);
        assertEquals(0, properties.getPerformance().getCpu().getWarning());
        
        properties.getPerformance().getCpu().setCritical(0);
        assertEquals(0, properties.getPerformance().getCpu().getCritical());
        
        // Test memory thresholds edge cases
        properties.getPerformance().getMemory().setWarning(0);
        assertEquals(0, properties.getPerformance().getMemory().getWarning());
        
        properties.getPerformance().getMemory().setCritical(0);
        assertEquals(0, properties.getPerformance().getMemory().getCritical());
        
        // Test disk thresholds edge cases
        properties.getPerformance().getDisk().setWarning(0);
        assertEquals(0, properties.getPerformance().getDisk().getWarning());
        
        properties.getPerformance().getDisk().setCritical(0);
        assertEquals(0, properties.getPerformance().getDisk().getCritical());
    }
    
    @Test
    void testVisualizationAdvancedConfiguration() {
        // Test visualization settings edge cases
        properties.getVisualization().setRefreshRate(1);
        assertEquals(1, properties.getVisualization().getRefreshRate());
        
        properties.getVisualization().setRefreshRate(3600);
        assertEquals(3600, properties.getVisualization().getRefreshRate());
        
        // Test chart dimensions edge cases
        properties.getVisualization().getChart().setWidth(100);
        assertEquals(100, properties.getVisualization().getChart().getWidth());
        
        properties.getVisualization().getChart().setWidth(5000);
        assertEquals(5000, properties.getVisualization().getChart().getWidth());
        
        properties.getVisualization().getChart().setHeight(100);
        assertEquals(100, properties.getVisualization().getChart().getHeight());
        
        properties.getVisualization().getChart().setHeight(5000);
        assertEquals(5000, properties.getVisualization().getChart().getHeight());
    }
    
    @Test
    void testStorageAdvancedConfiguration() {
        // Test storage settings edge cases
        properties.getStorage().setType("MEMORY");
        assertEquals("MEMORY", properties.getStorage().getType());
        
        properties.getStorage().setType("DATABASE");
        assertEquals("DATABASE", properties.getStorage().getType());
        
        // Test retention edge cases
        properties.getStorage().getRetention().setMetrics(1);
        assertEquals(1, properties.getStorage().getRetention().getMetrics());
        
        properties.getStorage().getRetention().setMetrics(365);
        assertEquals(365, properties.getStorage().getRetention().getMetrics());
    }
    
    @Test
    void testSecurityAdvancedConfiguration() {
        // Test security settings edge cases
        properties.getSecurity().setAuthentication(true);
        assertTrue(properties.getSecurity().isAuthentication());
        
        properties.getSecurity().setAuthorization(true);
        assertTrue(properties.getSecurity().isAuthorization());
        
        // Test encryption key size edge cases
        properties.getSecurity().getEncryption().setKeySize(128);
        assertEquals(128, properties.getSecurity().getEncryption().getKeySize());
        
        properties.getSecurity().getEncryption().setKeySize(256);
        assertEquals(256, properties.getSecurity().getEncryption().getKeySize());
    }
    
    @Test
    void testNotificationsAdvancedConfiguration() {
        // Test email notifications edge cases
        properties.getNotifications().getEmail().setEnabled(true);
        assertTrue(properties.getNotifications().getEmail().isEnabled());
        
        properties.getNotifications().getEmail().setProvider("SMTP");
        assertEquals("SMTP", properties.getNotifications().getEmail().getProvider());
        
        // Test SMS notifications edge cases
        properties.getNotifications().getSms().setEnabled(true);
        assertTrue(properties.getNotifications().getSms().isEnabled());
        
        properties.getNotifications().getSms().setProvider("TWILIO");
        assertEquals("TWILIO", properties.getNotifications().getSms().getProvider());
        
        // Test webhook notifications edge cases
        properties.getNotifications().getWebhook().setEnabled(true);
        assertTrue(properties.getNotifications().getWebhook().isEnabled());
    }
    
    @Test
    void testMaintenanceAdvancedConfiguration() {
        // Test maintenance window edge cases
        properties.getMaintenance().getWindow().setStart("00:00");
        assertEquals("00:00", properties.getMaintenance().getWindow().getStart());
        
        properties.getMaintenance().getWindow().setEnd("23:59");
        assertEquals("23:59", properties.getMaintenance().getWindow().getEnd());
        
        // Test backup settings edge cases
        properties.getMaintenance().getBackup().setFrequency("HOURLY");
        assertEquals("HOURLY", properties.getMaintenance().getBackup().getFrequency());
        
        properties.getMaintenance().getBackup().setRetention(1);
        assertEquals(1, properties.getMaintenance().getBackup().getRetention());
    }
    
    @Test
    void testAdvancedConfiguration() {
        // Test sampling settings edge cases
        properties.getAdvanced().getSampling().setRate(0);
        assertEquals(0, properties.getAdvanced().getSampling().getRate());
        
        properties.getAdvanced().getSampling().setRate(100);
        assertEquals(100, properties.getAdvanced().getSampling().getRate());
        
        // Test anomaly detection edge cases
        properties.getAdvanced().getAnomalyDetection().setEnabled(true);
        assertTrue(properties.getAdvanced().getAnomalyDetection().isEnabled());
        
        properties.getAdvanced().getAnomalyDetection().setThreshold(0);
        assertEquals(0, properties.getAdvanced().getAnomalyDetection().getThreshold());
        
        // Test machine learning edge cases
        properties.getAdvanced().getMachineLearning().setEnabled(true);
        assertTrue(properties.getAdvanced().getMachineLearning().isEnabled());
        
        properties.getAdvanced().getMachineLearning().setUpdateFrequency(1);
        assertEquals(1, properties.getAdvanced().getMachineLearning().getUpdateFrequency());
    }
    
    @Test
    void testIntegrationAdvancedConfiguration() {
        // Test third-party integrations edge cases
        properties.getIntegrations().getThirdParty().setEnabled(true);
        assertTrue(properties.getIntegrations().getThirdParty().isEnabled());
        
        properties.getIntegrations().getThirdParty().getProviders().clear();
        properties.getIntegrations().getThirdParty().getProviders().add("ELASTICSEARCH");
        assertTrue(properties.getIntegrations().getThirdParty().getProviders().contains("ELASTICSEARCH"));
        
        // Test custom endpoints edge cases
        properties.getIntegrations().getCustom().setEnabled(true);
        assertTrue(properties.getIntegrations().getCustom().isEnabled());
    }
    
    @Test
    void testLoggingAdvancedConfiguration() {
        // Test logging settings edge cases
        properties.getLogging().setLevel("TRACE");
        assertEquals("TRACE", properties.getLogging().getLevel());
        
        properties.getLogging().setFormat("JSON");
        assertEquals("JSON", properties.getLogging().getFormat());
        
        // Test output settings edge cases
        properties.getLogging().getOutput().clear();
        properties.getLogging().getOutput().add("STDOUT");
        assertTrue(properties.getLogging().getOutput().contains("STDOUT"));
        
        properties.getLogging().setRetention(1);
        assertEquals(1, properties.getLogging().getRetention());
    }
    
    @Test
    void testEndpointAdvancedConfiguration() {
        // Test health endpoint edge cases
        properties.getEndpoints().getHealth().setEnabled(true);
        assertTrue(properties.getEndpoints().getHealth().isEnabled());
        
        properties.getEndpoints().getHealth().setPath("/");
        assertEquals("/", properties.getEndpoints().getHealth().getPath());
        
        // Test metrics endpoint edge cases
        properties.getEndpoints().getMetrics().setEnabled(true);
        assertTrue(properties.getEndpoints().getMetrics().isEnabled());
        
        properties.getEndpoints().getMetrics().setPath("/metrics");
        assertEquals("/metrics", properties.getEndpoints().getMetrics().getPath());
    }
    
    @Test
    void testConfigurationValidation() {
        // Test invalid collection interval
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getCollection().setInterval(-1);
        });
        
        // Test invalid history size
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getCollection().getHistory().setSize(-1);
        });
        
        // Test invalid batch size
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getCollection().getBatch().setSize(-1);
        });
        
        // Test invalid threshold values
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getThresholds().getDelivery().setDelay(-1);
        });
        
        // Test invalid alert values
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getAlerts().getDelivery().setDelay(-1);
        });
        
        // Test invalid performance thresholds
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getPerformance().getCpu().setWarning(-1);
        });
        
        // Test invalid visualization settings
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getVisualization().setRefreshRate(-1);
        });
        
        // Test invalid storage settings
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getStorage().setRetention(new MonitoringProperties.Retention());
            properties.getStorage().getRetention().setMetrics(-1);
        });
        
        // Test invalid security settings
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getSecurity().getEncryption().setKeySize(32);
        });
        
        // Test invalid notification settings
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getNotifications().getEmail().setFrom("invalid-email");
        });
        
        // Test invalid maintenance settings
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getMaintenance().getWindow().setStart("24:00");
        });
        
        // Test invalid advanced settings
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getAdvanced().getSampling().setRate(-1);
        });
        
        // Test invalid integration settings
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getIntegrations().getCustom().getEndpoints().add(null);
        });
        
        // Test invalid logging settings
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getLogging().setLevel("INVALID");
        });
        
        // Test invalid endpoint settings
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getEndpoints().getHealth().setPath("invalid-path");
        });
    }
    
    @Test
    void testConfigurationDefaults() {
        // Test default collection settings
        assertEquals(60, properties.getCollection().getInterval());
        assertEquals(1000, properties.getCollection().getHistory().getSize());
        assertEquals(100, properties.getCollection().getBatch().getSize());
        
        // Test default thresholds
        assertEquals(20, properties.getThresholds().getDelivery().getDelay());
        assertEquals(15, properties.getThresholds().getDelivery().getBattery());
        assertEquals(90, properties.getThresholds().getDelivery().getSuccessRate());
        
        // Test default alerts
        assertEquals(25, properties.getAlerts().getDelivery().getDelay());
        assertEquals(18, properties.getAlerts().getDelivery().getBattery());
        
        // Test default performance thresholds
        assertEquals(65, properties.getPerformance().getCpu().getWarning());
        assertEquals(85, properties.getPerformance().getCpu().getCritical());
        
        // Test default visualization settings
        assertEquals(45, properties.getVisualization().getRefreshRate());
        assertEquals(1400, properties.getVisualization().getChart().getWidth());
        assertEquals(700, properties.getVisualization().getChart().getHeight());
        
        // Test default storage settings
        assertEquals("FILE", properties.getStorage().getType());
        assertEquals(60, properties.getStorage().getRetention().getMetrics());
        
        // Test default security settings
        assertFalse(properties.getSecurity().isAuthentication());
        assertFalse(properties.getSecurity().isAuthorization());
        
        // Test default notification settings
        assertFalse(properties.getNotifications().getEmail().isEnabled());
        assertFalse(properties.getNotifications().getSms().isEnabled());
        
        // Test default maintenance settings
        assertEquals("22:00", properties.getMaintenance().getWindow().getStart());
        assertEquals(60, properties.getMaintenance().getBackup().getRetention());
        
        // Test default advanced settings
        assertFalse(properties.getAdvanced().getAnomalyDetection().isEnabled());
        assertEquals(75, properties.getAdvanced().getSampling().getRate());
        
        // Test default integration settings
        assertFalse(properties.getIntegrations().getThirdParty().isEnabled());
        assertTrue(properties.getIntegrations().getCustom().getEndpoints().isEmpty());
        
        // Test default logging settings
        assertEquals("DEBUG", properties.getLogging().getLevel());
        assertEquals(60, properties.getLogging().getRetention());
        
        // Test default endpoint settings
        assertFalse(properties.getEndpoints().getHealth().isEnabled());
        assertEquals("/healthz", properties.getEndpoints().getHealth().getPath());
    }
    
    @Test
    void testConfigurationOverrides() {
        // Test collection overrides
        properties.getCollection().setInterval(300);
        assertEquals(300, properties.getCollection().getInterval());
        
        properties.getCollection().getHistory().setSize(5000);
        assertEquals(5000, properties.getCollection().getHistory().getSize());
        
        // Test threshold overrides
        properties.getThresholds().getDelivery().setDelay(30);
        assertEquals(30, properties.getThresholds().getDelivery().getDelay());
        
        // Test alert overrides
        properties.getAlerts().getDelivery().setDelay(40);
        assertEquals(40, properties.getAlerts().getDelivery().getDelay());
        
        // Test performance overrides
        properties.getPerformance().getCpu().setWarning(70);
        assertEquals(70, properties.getPerformance().getCpu().getWarning());
        
        // Test visualization overrides
        properties.getVisualization().setRefreshRate(60);
        assertEquals(60, properties.getVisualization().getRefreshRate());
        
        // Test storage overrides
        properties.getStorage().setType("DATABASE");
        assertEquals("DATABASE", properties.getStorage().getType());
        
        // Test security overrides
        properties.getSecurity().setAuthentication(true);
        assertTrue(properties.getSecurity().isAuthentication());
        
        // Test notification overrides
        properties.getNotifications().getEmail().setEnabled(true);
        assertTrue(properties.getNotifications().getEmail().isEnabled());
        
        // Test maintenance overrides
        properties.getMaintenance().getWindow().setStart("00:00");
        assertEquals("00:00", properties.getMaintenance().getWindow().getStart());
        
        // Test advanced overrides
        properties.getAdvanced().getSampling().setRate(90);
        assertEquals(90, properties.getAdvanced().getSampling().getRate());
        
        // Test integration overrides
        properties.getIntegrations().getThirdParty().setEnabled(true);
        assertTrue(properties.getIntegrations().getThirdParty().isEnabled());
        
        // Test logging overrides
        properties.getLogging().setLevel("TRACE");
        assertEquals("TRACE", properties.getLogging().getLevel());
        
        // Test endpoint overrides
        properties.getEndpoints().getHealth().setEnabled(true);
        assertTrue(properties.getEndpoints().getHealth().isEnabled());
    }
    
    @Test
    void testConfigurationConsistency() {
        // Test threshold consistency
        properties.getThresholds().getDelivery().setDelay(20);
        properties.getAlerts().getDelivery().setDelay(25);
        assertTrue(properties.getAlerts().getDelivery().getDelay() > properties.getThresholds().getDelivery().getDelay());
        
        // Test performance consistency
        properties.getPerformance().getCpu().setWarning(65);
        properties.getPerformance().getCpu().setCritical(85);
        assertTrue(properties.getPerformance().getCpu().getCritical() > properties.getPerformance().getCpu().getWarning());
        
        // Test storage consistency
        properties.getStorage().getRetention().setMetrics(30);
        properties.getStorage().getRetention().setAlerts(60);
        assertTrue(properties.getStorage().getRetention().getAlerts() >= properties.getStorage().getRetention().getMetrics());
        
        // Test visualization consistency
        properties.getVisualization().getChart().setWidth(1200);
        properties.getVisualization().getChart().setHeight(600);
        assertTrue(properties.getVisualization().getChart().getWidth() >= properties.getVisualization().getChart().getHeight());
        
        // Test maintenance consistency
        properties.getMaintenance().getBackup().setRetention(30);
        properties.getMaintenance().getCleanup().setFrequency("DAILY");
        assertTrue(properties.getMaintenance().getCleanup().getFrequency().equals("DAILY") || properties.getMaintenance().getCleanup().getFrequency().equals("WEEKLY"));
        
        // Test logging consistency
        properties.getLogging().setLevel("INFO");
        properties.getLogging().setRetention(30);
        assertTrue(properties.getLogging().getRetention() >= 0);
    }
    
    @Test
    void testConfigurationInterdependencies() {
        // Test collection and threshold interdependencies
        properties.getCollection().setInterval(300);
        properties.getThresholds().getDelivery().setDelay(30);
        assertTrue(properties.getCollection().getInterval() >= properties.getThresholds().getDelivery().getDelay());
        
        // Test performance and alert interdependencies
        properties.getPerformance().getCpu().setWarning(70);
        properties.getAlerts().getDelivery().setDelay(40);
        assertTrue(properties.getPerformance().getCpu().getWarning() < 100);
        
        // Test visualization and storage interdependencies
        properties.getVisualization().setRefreshRate(60);
        properties.getStorage().getRetention().setMetrics(30);
        assertTrue(properties.getVisualization().getRefreshRate() <= properties.getStorage().getRetention().getMetrics());
        
        // Test security and notification interdependencies
        properties.getSecurity().setAuthentication(true);
        properties.getNotifications().getEmail().setEnabled(true);
        assertTrue(properties.getSecurity().isAuthentication() || properties.getSecurity().isAuthorization());
        
        // Test maintenance and backup interdependencies
        properties.getMaintenance().getWindow().setStart("00:00");
        properties.getMaintenance().getBackup().setFrequency("DAILY");
        assertTrue(properties.getMaintenance().getWindow().getStart().equals("00:00") || properties.getMaintenance().getWindow().getStart().equals("01:00"));
        
        // Test logging and endpoint interdependencies
        properties.getLogging().setLevel("DEBUG");
        properties.getEndpoints().getHealth().setEnabled(true);
        assertTrue(properties.getLogging().getLevel().equals("DEBUG") || properties.getLogging().getLevel().equals("INFO"));
    }
}
