package com.ecommerce.monitoring_tests.config;

import com.ecommerce.logistics.monitoring.config.MonitoringProperties;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
class MonitoringPropertiesTest {
    
    private MonitoringProperties properties;
    
    @Test
    void testDefaultValues() {
        properties = new MonitoringProperties();
        
        // Test default collection values
        assertNotNull(properties.getCollection());
        assertNotNull(properties.getCollection().getHistory());
        assertNotNull(properties.getCollection().getBatch());
        
        // Test default threshold values
        assertNotNull(properties.getThresholds());
        assertNotNull(properties.getThresholds().getDelivery());
        assertNotNull(properties.getThresholds().getRoute());
        assertNotNull(properties.getThresholds().getDemand());
        
        // Test default alert values
        assertNotNull(properties.getAlerts());
        assertNotNull(properties.getAlerts().getDelivery());
        assertNotNull(properties.getAlerts().getRoute());
        assertNotNull(properties.getAlerts().getDemand());
        
        // Test default performance values
        assertNotNull(properties.getPerformance());
        assertNotNull(properties.getPerformance().getCpu());
        assertNotNull(properties.getPerformance().getMemory());
        assertNotNull(properties.getPerformance().getDisk());
        
        // Test default visualization values
        assertNotNull(properties.getVisualization());
        assertNotNull(properties.getVisualization().getChart());
        assertNotNull(properties.getVisualization().getDashboard());
        
        // Test default storage values
        assertNotNull(properties.getStorage());
        assertNotNull(properties.getStorage().getRetention());
        
        // Test default security values
        assertNotNull(properties.getSecurity());
        assertNotNull(properties.getSecurity().getEncryption());
        
        // Test default notification values
        assertNotNull(properties.getNotifications());
        assertNotNull(properties.getNotifications().getEmail());
        assertNotNull(properties.getNotifications().getSms());
        assertNotNull(properties.getNotifications().getWebhook());
        
        // Test default maintenance values
        assertNotNull(properties.getMaintenance());
        assertNotNull(properties.getMaintenance().getWindow());
        assertNotNull(properties.getMaintenance().getBackup());
        assertNotNull(properties.getMaintenance().getCleanup());
        
        // Test default advanced values
        assertNotNull(properties.getAdvanced());
        assertNotNull(properties.getAdvanced().getSampling());
        assertNotNull(properties.getAdvanced().getAnomalyDetection());
        assertNotNull(properties.getAdvanced().getMachineLearning());
        
        // Test default integration values
        assertNotNull(properties.getIntegrations());
        assertNotNull(properties.getIntegrations().getThirdParty());
        assertNotNull(properties.getIntegrations().getCustom());
        
        // Test default logging values
        assertNotNull(properties.getLogging());
        assertNotNull(properties.getEndpoints());
        assertNotNull(properties.getEndpoints().getHealth());
        assertNotNull(properties.getEndpoints().getMetrics());
        assertNotNull(properties.getEndpoints().getDashboard());
        assertNotNull(properties.getEndpoints().getAlerts());
    }
    
    @Test
    void testValueValidation() {
        properties = new MonitoringProperties();
        
        // Test collection interval validation
        properties.getCollection().setInterval(-1);
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getCollection().validate();
        });
        
        // Test history size validation
        properties.getCollection().getHistory().setSize(-1);
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getCollection().getHistory().validate();
        });
        
        // Test batch size validation
        properties.getCollection().getBatch().setSize(-1);
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getCollection().getBatch().validate();
        });
        
        // Test threshold validation
        properties.getThresholds().getDelivery().setDelay(-1);
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getThresholds().getDelivery().validate();
        });
        
        // Test alert validation
        properties.getAlerts().getDelivery().setDelay(-1);
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getAlerts().getDelivery().validate();
        });
        
        // Test performance threshold validation
        properties.getPerformance().getCpu().setWarning(-1);
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getPerformance().getCpu().validate();
        });
        
        // Test storage validation
        properties.getStorage().setType("INVALID");
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getStorage().validate();
        });
        
        // Test notification validation
        properties.getNotifications().getEmail().setProvider("INVALID");
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getNotifications().getEmail().validate();
        });
        
        // Test maintenance window validation
        properties.getMaintenance().getWindow().setStart("INVALID");
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getMaintenance().getWindow().validate();
        });
        
        // Test logging validation
        properties.getLogging().setLevel("INVALID");
        assertThrows(IllegalArgumentException.class, () -> {
            properties.getLogging().validate();
        });
    }
    
    @Test
    void testValueRanges() {
        properties = new MonitoringProperties();
        
        // Test collection value ranges
        properties.getCollection().setInterval(0);
        assertTrue(properties.getCollection().isIntervalValid());
        
        properties.getCollection().setInterval(3600);
        assertTrue(properties.getCollection().isIntervalValid());
        
        // Test threshold value ranges
        properties.getThresholds().getDelivery().setDelay(0);
        assertTrue(properties.getThresholds().getDelivery().isDelayValid());
        
        properties.getThresholds().getDelivery().setDelay(120);
        assertTrue(properties.getThresholds().getDelivery().isDelayValid());
        
        // Test performance value ranges
        properties.getPerformance().getCpu().setWarning(0);
        assertTrue(properties.getPerformance().getCpu().isWarningValid());
        
        properties.getPerformance().getCpu().setWarning(100);
        assertTrue(properties.getPerformance().getCpu().isWarningValid());
        
        // Test storage value ranges
        properties.getStorage().getRetention().setMetrics(0);
        assertTrue(properties.getStorage().getRetention().isMetricsValid());
        
        properties.getStorage().getRetention().setMetrics(365);
        assertTrue(properties.getStorage().getRetention().isMetricsValid());
        
        // Test notification value ranges
        properties.getNotifications().getEmail().setProvider("SMTP");
        assertTrue(properties.getNotifications().getEmail().isProviderValid());
        
        properties.getNotifications().getEmail().setProvider("SENDGRID");
        assertTrue(properties.getNotifications().getEmail().isProviderValid());
        
        // Test maintenance value ranges
        properties.getMaintenance().getWindow().setStart("00:00");
        assertTrue(properties.getMaintenance().getWindow().isStartValid());
        
        properties.getMaintenance().getWindow().setEnd("23:59");
        assertTrue(properties.getMaintenance().getWindow().isEndValid());
        
        // Test logging value ranges
        properties.getLogging().setLevel("TRACE");
        assertTrue(properties.getLogging().isLevelValid());
        
        properties.getLogging().setLevel("ERROR");
        assertTrue(properties.getLogging().isLevelValid());
    }
    
    @Test
    void testPropertyUpdates() {
        properties = new MonitoringProperties();
        
        // Test collection update
        properties.getCollection().setInterval(30);
        assertEquals(30, properties.getCollection().getInterval());
        
        // Test threshold update
        properties.getThresholds().getDelivery().setDelay(20);
        assertEquals(20, properties.getThresholds().getDelivery().getDelay());
        
        // Test alert update
        properties.getAlerts().getDelivery().setDelay(25);
        assertEquals(25, properties.getAlerts().getDelivery().getDelay());
        
        // Test performance update
        properties.getPerformance().getCpu().setWarning(65);
        assertEquals(65, properties.getPerformance().getCpu().getWarning());
        
        // Test visualization update
        properties.getVisualization().setRefreshRate(45);
        assertEquals(45, properties.getVisualization().getRefreshRate());
        
        // Test storage update
        properties.getStorage().setType("FILE");
        assertEquals("FILE", properties.getStorage().getType());
        
        // Test security update
        properties.getSecurity().setAuthentication(true);
        assertTrue(properties.getSecurity().isAuthentication());
        
        // Test notification update
        properties.getNotifications().getEmail().setEnabled(true);
        assertTrue(properties.getNotifications().getEmail().isEnabled());
        
        // Test maintenance update
        properties.getMaintenance().getWindow().setStart("22:00");
        assertEquals("22:00", properties.getMaintenance().getWindow().getStart());
        
        // Test logging update
        properties.getLogging().setLevel("DEBUG");
        assertEquals("DEBUG", properties.getLogging().getLevel());
    }
    
    @Test
    void testPropertyReset() {
        properties = new MonitoringProperties();
        
        // Set some values
        properties.getCollection().setInterval(30);
        properties.getThresholds().getDelivery().setDelay(20);
        properties.getAlerts().getDelivery().setDelay(25);
        
        // Reset properties
        properties.reset();
        
        // Verify defaults
        assertEquals(60, properties.getCollection().getInterval());
        assertEquals(30, properties.getThresholds().getDelivery().getDelay());
        assertEquals(30, properties.getAlerts().getDelivery().getDelay());
    }
    
    @Test
    void testPropertyCopy() {
        properties = new MonitoringProperties();
        
        // Set some values
        properties.getCollection().setInterval(30);
        properties.getThresholds().getDelivery().setDelay(20);
        
        // Copy properties
        MonitoringProperties copy = properties.copy();
        
        // Verify copy
        assertEquals(properties.getCollection().getInterval(), copy.getCollection().getInterval());
        assertEquals(properties.getThresholds().getDelivery().getDelay(), copy.getThresholds().getDelivery().getDelay());
        
        // Modify original
        properties.getCollection().setInterval(45);
        
        // Verify copy is unchanged
        assertNotEquals(properties.getCollection().getInterval(), copy.getCollection().getInterval());
    }
    
    @Test
    void testPropertyEquality() {
        properties = new MonitoringProperties();
        MonitoringProperties other = new MonitoringProperties();
        
        // Test default equality
        assertTrue(properties.equals(other));
        
        // Modify one property
        properties.getCollection().setInterval(30);
        assertFalse(properties.equals(other));
        
        // Test null comparison
        assertFalse(properties.equals(null));
        
        // Test different class comparison
        assertFalse(properties.equals(new Object()));
    }
    
    @Test
    void testPropertyHashCode() {
        properties = new MonitoringProperties();
        MonitoringProperties other = new MonitoringProperties();
        
        // Test default hash code
        assertEquals(properties.hashCode(), other.hashCode());
        
        // Modify one property
        properties.getCollection().setInterval(30);
        assertNotEquals(properties.hashCode(), other.hashCode());
    }
    
    @Test
    void testPropertyToString() {
        properties = new MonitoringProperties();
        
        // Test string representation
        String toString = properties.toString();
        assertTrue(toString.contains("MonitoringProperties"));
        assertTrue(toString.contains("collection"));
        assertTrue(toString.contains("thresholds"));
    }
}
