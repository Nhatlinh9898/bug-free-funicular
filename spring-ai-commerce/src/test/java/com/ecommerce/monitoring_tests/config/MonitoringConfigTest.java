package com.ecommerce.monitoring_tests.config;

import com.ecommerce.logistics.monitoring.config.MonitoringConfig;
import com.ecommerce.logistics.monitoring.config.MonitoringProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class MonitoringConfigTest {
    
    @Autowired
    private MonitoringConfig monitoringConfig;
    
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
    void testCollectionConfiguration() {
        // Test collection interval
        properties.getCollection().setInterval(30);
        assertEquals(30, properties.getCollection().getInterval());
        
        // Test history size
        properties.getCollection().getHistory().setSize(500);
        assertEquals(500, properties.getCollection().getHistory().getSize());
        
        // Test batch size
        properties.getCollection().getBatch().setSize(50);
        assertEquals(50, properties.getCollection().getBatch().getSize());
    }
    
    @Test
    void testThresholdConfiguration() {
        // Test delivery thresholds
        properties.getThresholds().getDelivery().setDelay(20);
        properties.getThresholds().getDelivery().setBattery(15);
        properties.getThresholds().getDelivery().setSuccessRate(90);
        
        assertEquals(20, properties.getThresholds().getDelivery().getDelay());
        assertEquals(15, properties.getThresholds().getDelivery().getBattery());
        assertEquals(90, properties.getThresholds().getDelivery().getSuccessRate());
        
        // Test route thresholds
        properties.getThresholds().getRoute().setOptimization(75);
        properties.getThresholds().getRoute().setTraffic(65);
        properties.getThresholds().getRoute().setMaintenance(8);
        
        assertEquals(75, properties.getThresholds().getRoute().getOptimization());
        assertEquals(65, properties.getThresholds().getRoute().getTraffic());
        assertEquals(8, properties.getThresholds().getRoute().getMaintenance());
        
        // Test demand thresholds
        properties.getThresholds().getDemand().setForecastError(8);
        properties.getThresholds().getDemand().setInventory(25);
        properties.getThresholds().getDemand().setMarketRisk(3);
        
        assertEquals(8, properties.getThresholds().getDemand().getForecastError());
        assertEquals(25, properties.getThresholds().getDemand().getInventory());
        assertEquals(3, properties.getThresholds().getDemand().getMarketRisk());
    }
    
    @Test
    void testAlertConfiguration() {
        // Test delivery alerts
        properties.getAlerts().getDelivery().setDelay(25);
        properties.getAlerts().getDelivery().setBattery(18);
        
        assertEquals(25, properties.getAlerts().getDelivery().getDelay());
        assertEquals(18, properties.getAlerts().getDelivery().getBattery());
        
        // Test route alerts
        properties.getAlerts().getRoute().setOptimization(70);
        properties.getAlerts().getRoute().setTraffic(75);
        
        assertEquals(70, properties.getAlerts().getRoute().getOptimization());
        assertEquals(75, properties.getAlerts().getRoute().getTraffic());
        
        // Test demand alerts
        properties.getAlerts().getDemand().setForecastError(12);
        properties.getAlerts().getDemand().setInventory(35);
        
        assertEquals(12, properties.getAlerts().getDemand().getForecastError());
        assertEquals(35, properties.getAlerts().getDemand().getInventory());
    }
    
    @Test
    void testPerformanceConfiguration() {
        // Test CPU thresholds
        properties.getPerformance().getCpu().setWarning(65);
        properties.getPerformance().getCpu().setCritical(85);
        
        assertEquals(65, properties.getPerformance().getCpu().getWarning());
        assertEquals(85, properties.getPerformance().getCpu().getCritical());
        
        // Test memory thresholds
        properties.getPerformance().getMemory().setWarning(75);
        properties.getPerformance().getMemory().setCritical(92);
        
        assertEquals(75, properties.getPerformance().getMemory().getWarning());
        assertEquals(92, properties.getPerformance().getMemory().getCritical());
        
        // Test disk thresholds
        properties.getPerformance().getDisk().setWarning(80);
        properties.getPerformance().getDisk().setCritical(90);
        
        assertEquals(80, properties.getPerformance().getDisk().getWarning());
        assertEquals(90, properties.getPerformance().getDisk().getCritical());
    }
    
    @Test
    void testVisualizationConfiguration() {
        // Test visualization settings
        properties.getVisualization().setRefreshRate(45);
        properties.getVisualization().getChart().setWidth(1400);
        properties.getVisualization().getChart().setHeight(700);
        properties.getVisualization().getChart().setType("BAR");
        properties.getVisualization().getDashboard().setLayout("FLOW");
        properties.getVisualization().getDashboard().setTheme("LIGHT");
        
        assertEquals(45, properties.getVisualization().getRefreshRate());
        assertEquals(1400, properties.getVisualization().getChart().getWidth());
        assertEquals(700, properties.getVisualization().getChart().getHeight());
        assertEquals("BAR", properties.getVisualization().getChart().getType());
        assertEquals("FLOW", properties.getVisualization().getDashboard().getLayout());
        assertEquals("LIGHT", properties.getVisualization().getDashboard().getTheme());
    }
    
    @Test
    void testStorageConfiguration() {
        // Test storage settings
        properties.getStorage().setType("FILE");
        properties.getStorage().getRetention().setMetrics(60);
        properties.getStorage().getRetention().setAlerts(120);
        properties.getStorage().getRetention().setLogs(240);
        properties.getStorage().setCompression(false);
        properties.getStorage().setEncryption(false);
        
        assertEquals("FILE", properties.getStorage().getType());
        assertEquals(60, properties.getStorage().getRetention().getMetrics());
        assertEquals(120, properties.getStorage().getRetention().getAlerts());
        assertEquals(240, properties.getStorage().getRetention().getLogs());
        assertFalse(properties.getStorage().isCompression());
        assertFalse(properties.getStorage().isEncryption());
    }
    
    @Test
    void testSecurityConfiguration() {
        // Test security settings
        properties.getSecurity().setAuthentication(false);
        properties.getSecurity().setAuthorization(false);
        properties.getSecurity().setAuditLogs(false);
        properties.getSecurity().getEncryption().setEnabled(false);
        properties.getSecurity().getEncryption().setKeySize(128);
        
        assertFalse(properties.getSecurity().isAuthentication());
        assertFalse(properties.getSecurity().isAuthorization());
        assertFalse(properties.getSecurity().isAuditLogs());
        assertFalse(properties.getSecurity().getEncryption().isEnabled());
        assertEquals(128, properties.getSecurity().getEncryption().getKeySize());
    }
    
    @Test
    void testNotificationsConfiguration() {
        // Test email notifications
        properties.getNotifications().getEmail().setEnabled(false);
        properties.getNotifications().getEmail().setProvider("SENDGRID");
        properties.getNotifications().getEmail().setFrom("alerts@ecommerce.com");
        
        assertFalse(properties.getNotifications().getEmail().isEnabled());
        assertEquals("SENDGRID", properties.getNotifications().getEmail().getProvider());
        assertEquals("alerts@ecommerce.com", properties.getNotifications().getEmail().getFrom());
        
        // Test SMS notifications
        properties.getNotifications().getSms().setEnabled(false);
        properties.getNotifications().getSms().setProvider("TWILIO");
        
        assertFalse(properties.getNotifications().getSms().isEnabled());
        assertEquals("TWILIO", properties.getNotifications().getSms().getProvider());
        
        // Test webhook notifications
        properties.getNotifications().getWebhook().setEnabled(false);
        properties.getNotifications().getWebhook().setUrl("https://webhook.example.com");
        
        assertFalse(properties.getNotifications().getWebhook().isEnabled());
        assertEquals("https://webhook.example.com", properties.getNotifications().getWebhook().getUrl());
    }
    
    @Test
    void testMaintenanceConfiguration() {
        // Test maintenance window
        properties.getMaintenance().getWindow().setStart("22:00");
        properties.getMaintenance().getWindow().setEnd("05:00");
        
        assertEquals("22:00", properties.getMaintenance().getWindow().getStart());
        assertEquals("05:00", properties.getMaintenance().getWindow().getEnd());
        
        // Test backup settings
        properties.getMaintenance().getBackup().setFrequency("WEEKLY");
        properties.getMaintenance().getBackup().setRetention(60);
        
        assertEquals("WEEKLY", properties.getMaintenance().getBackup().getFrequency());
        assertEquals(60, properties.getMaintenance().getBackup().getRetention());
        
        // Test cleanup settings
        properties.getMaintenance().getCleanup().setEnabled(false);
        properties.getMaintenance().getCleanup().setFrequency("MONTHLY");
        
        assertFalse(properties.getMaintenance().getCleanup().isEnabled());
        assertEquals("MONTHLY", properties.getMaintenance().getCleanup().getFrequency());
    }
    
    @Test
    void testAdvancedConfiguration() {
        // Test sampling settings
        properties.getAdvanced().getSampling().setRate(75);
        properties.getAdvanced().getSampling().setType("SYSTEMATIC");
        
        assertEquals(75, properties.getAdvanced().getSampling().getRate());
        assertEquals("SYSTEMATIC", properties.getAdvanced().getSampling().getType());
        
        // Test anomaly detection
        properties.getAdvanced().getAnomalyDetection().setEnabled(false);
        properties.getAdvanced().getAnomalyDetection().setThreshold(2);
        properties.getAdvanced().getAnomalyDetection().setWindow(30);
        
        assertFalse(properties.getAdvanced().getAnomalyDetection().isEnabled());
        assertEquals(2, properties.getAdvanced().getAnomalyDetection().getThreshold());
        assertEquals(30, properties.getAdvanced().getAnomalyDetection().getWindow());
        
        // Test machine learning
        properties.getAdvanced().getMachineLearning().setEnabled(false);
        properties.getAdvanced().getMachineLearning().setModelPath("models/custom");
        properties.getAdvanced().getMachineLearning().setUpdateFrequency(12);
        
        assertFalse(properties.getAdvanced().getMachineLearning().isEnabled());
        assertEquals("models/custom", properties.getAdvanced().getMachineLearning().getModelPath());
        assertEquals(12, properties.getAdvanced().getMachineLearning().getUpdateFrequency());
    }
    
    @Test
    void testIntegrationConfiguration() {
        // Test third-party integrations
        properties.getIntegrations().getThirdParty().setEnabled(false);
        properties.getIntegrations().getThirdParty().getProviders().clear();
        properties.getIntegrations().getThirdParty().getProviders().add("ELASTICSEARCH");
        
        assertFalse(properties.getIntegrations().getThirdParty().isEnabled());
        assertTrue(properties.getIntegrations().getThirdParty().getProviders().contains("ELASTICSEARCH"));
        
        // Test custom endpoints
        properties.getIntegrations().getCustom().setEnabled(false);
        properties.getIntegrations().getCustom().getEndpoints().clear();
        
        Endpoint endpoint = new Endpoint();
        endpoint.setUrl("https://api.custom2.com");
        endpoint.setMethod("GET");
        endpoint.setHeaders(Map.of("Authorization", "Bearer {{token2}}"));
        
        properties.getIntegrations().getCustom().getEndpoints().add(endpoint);
        
        assertFalse(properties.getIntegrations().getCustom().isEnabled());
        assertEquals(1, properties.getIntegrations().getCustom().getEndpoints().size());
    }
    
    @Test
    void testLoggingConfiguration() {
        // Test logging settings
        properties.getLogging().setLevel("DEBUG");
        properties.getLogging().setFormat("TEXT");
        properties.getLogging().getOutput().clear();
        properties.getLogging().getOutput().add("ELASTICSEARCH");
        properties.getLogging().setRetention(60);
        
        assertEquals("DEBUG", properties.getLogging().getLevel());
        assertEquals("TEXT", properties.getLogging().getFormat());
        assertTrue(properties.getLogging().getOutput().contains("ELASTICSEARCH"));
        assertEquals(60, properties.getLogging().getRetention());
    }
    
    @Test
    void testEndpointConfiguration() {
        // Test health endpoint
        properties.getEndpoints().getHealth().setEnabled(false);
        properties.getEndpoints().getHealth().setPath("/healthz");
        properties.getEndpoints().getHealth().setSensitive(false);
        
        assertFalse(properties.getEndpoints().getHealth().isEnabled());
        assertEquals("/healthz", properties.getEndpoints().getHealth().getPath());
        assertFalse(properties.getEndpoints().getHealth().isSensitive());
        
        // Test metrics endpoint
        properties.getEndpoints().getMetrics().setEnabled(false);
        properties.getEndpoints().getMetrics().setPath("/metricsz");
        properties.getEndpoints().getMetrics().setSensitive(false);
        
        assertFalse(properties.getEndpoints().getMetrics().isEnabled());
        assertEquals("/metricsz", properties.getEndpoints().getMetrics().getPath());
        assertFalse(properties.getEndpoints().getMetrics().isSensitive());
    }
}
