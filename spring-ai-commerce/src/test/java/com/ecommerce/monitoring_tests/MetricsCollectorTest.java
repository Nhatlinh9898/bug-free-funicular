package com.ecommerce.monitoring_tests;

import com.ecommerce.logistics.monitoring.LogisticsMonitor;
import com.ecommerce.logistics.monitoring.MetricsCollector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MetricsCollectorTest {
    
    @Autowired
    private MetricsCollector metricsCollector;
    
    @MockBean
    private LogisticsMonitor logisticsMonitor;
    
    @Test
    void testCollectMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("delivery_count", 10);
        metrics.put("route_count", 5);
        metrics.put("forecast_accuracy", 95.0);
        
        when(logisticsMonitor.getMetrics()).thenReturn(metrics);
        
        metricsCollector.collectMetrics();
        
        Map<String, Object> currentMetrics = metricsCollector.getCurrentMetrics();
        assertNotNull(currentMetrics);
        assertEquals(10, currentMetrics.get("delivery_count"));
        assertEquals(5, currentMetrics.get("route_count"));
        assertEquals(95.0, currentMetrics.get("forecast_accuracy"));
    }
    
    @Test
    void testGetMetricsHistory() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("delivery_count", 10);
        
        metricsCollector.collectMetrics();
        
        Map<String, Object> history = metricsCollector.getMetricsHistory();
        assertNotNull(history);
        assertTrue(history.size() > 0);
    }
    
    @Test
    void testGetMetricsForPeriod() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("delivery_count", 10);
        
        metricsCollector.collectMetrics();
        
        long startTime = System.currentTimeMillis() - 3600000; // 1 hour ago
        long endTime = System.currentTimeMillis();
        
        Map<String, Object> periodMetrics = metricsCollector.getMetricsForPeriod(startTime, endTime);
        assertNotNull(periodMetrics);
        assertTrue(periodMetrics.size() > 0);
    }
    
    @Test
    void testGetMetricTrends() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("delivery_count", 10);
        
        metricsCollector.collectMetrics();
        
        Map<String, Object> trends = metricsCollector.getMetricTrends("delivery_count", 60);
        assertNotNull(trends);
        assertTrue(trends.containsKey("average"));
        assertTrue(trends.containsKey("trend"));
        assertTrue(trends.containsKey("deviation"));
    }
    
    @Test
    void testGetAlerts() {
        Map<String, Object> alerts = metricsCollector.getAlerts();
        assertNotNull(alerts);
    }
    
    @Test
    void testGetAlertsForPeriod() {
        long startTime = System.currentTimeMillis() - 3600000; // 1 hour ago
        long endTime = System.currentTimeMillis();
        
        Map<String, Object> periodAlerts = metricsCollector.getAlertsForPeriod(startTime, endTime);
        assertNotNull(periodAlerts);
    }
    
    @Test
    void testGetAlertStatistics() {
        Map<String, Object> stats = metricsCollector.getAlertStatistics();
        assertNotNull(stats);
        assertTrue(stats.containsKey("alert_counts"));
        assertTrue(stats.containsKey("alert_rates"));
        assertTrue(stats.containsKey("total_alerts"));
    }
    
    @Test
    void testGetSystemHealth() {
        Map<String, Object> health = metricsCollector.getSystemHealth();
        assertNotNull(health);
        assertTrue(health.containsKey("delivery_health"));
        assertTrue(health.containsKey("route_health"));
        assertTrue(health.containsKey("demand_health"));
    }
    
    @Test
    void testCalculateAverage() {
        double[] values = {10.0, 20.0, 30.0};
        double average = metricsCollector.calculateAverage(values);
        assertEquals(20.0, average);
    }
    
    @Test
    void testCalculateTrend() {
        double[] values = {10.0, 20.0, 30.0};
        double trend = metricsCollector.calculateTrend(values);
        assertEquals(10.0, trend);
    }
    
    @Test
    void testCalculateStandardDeviation() {
        double[] values = {10.0, 20.0, 30.0};
        double deviation = metricsCollector.calculateStandardDeviation(values);
        assertEquals(8.16, deviation, 0.01);
    }
    
    @Test
    void testCheckDeliveryHealth() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("delivery_count", 10);
        metrics.put("delivery_delay", 5.0);
        
        double health = metricsCollector.checkDeliveryHealth(metrics);
        assertTrue(health >= 0 && health <= 1);
    }
    
    @Test
    void testCheckRouteHealth() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("route_count", 5);
        metrics.put("traffic_congestion", 30.0);
        
        double health = metricsCollector.checkRouteHealth(metrics);
        assertTrue(health >= 0 && health <= 1);
    }
    
    @Test
    void testCheckDemandHealth() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("forecast_accuracy", 95.0);
        metrics.put("inventory_level", 70.0);
        
        double health = metricsCollector.checkDemandHealth(metrics);
        assertTrue(health >= 0 && health <= 1);
    }
    
    @Test
    void testHandleCollectionError() {
        Exception error = new RuntimeException("Test error");
        metricsCollector.handleCollectionError(error);
        
        Map<String, Object> alerts = metricsCollector.getAlerts();
        assertNotNull(alerts);
        assertTrue(alerts.containsKey("MONITORING_ERROR"));
    }
    
    @Test
    void testRetryMonitoring() {
        metricsCollector.retryMonitoring();
        // Verify that metrics collection is attempted again
        verify(logisticsMonitor, times(1)).getMetrics();
    }
}
