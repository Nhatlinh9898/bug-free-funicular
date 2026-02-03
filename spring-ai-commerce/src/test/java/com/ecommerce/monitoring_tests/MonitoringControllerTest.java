package com.ecommerce.monitoring_tests;

import com.ecommerce.controller.monitoring.MonitoringController;
import com.ecommerce.logistics.monitoring.LogisticsMonitor;
import com.ecommerce.logistics.monitoring.MetricsCollector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class MonitoringControllerTest {
    
    @Autowired
    private MonitoringController monitoringController;
    
    @MockBean
    private LogisticsMonitor logisticsMonitor;
    
    @MockBean
    private MetricsCollector metricsCollector;
    
    private MockMvc mockMvc;
    
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(monitoringController).build();
    }
    
    @Test
    void testGetSystemHealth() throws Exception {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "healthy");
        
        when(metricsCollector.getSystemHealth()).thenReturn(health);
        
        mockMvc.perform(get("/api/monitoring/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("status").value("healthy"));
    }
    
    @Test
    void testGetCurrentMetrics() throws Exception {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("delivery_count", 10);
        
        when(metricsCollector.getCurrentMetrics()).thenReturn(metrics);
        
        mockMvc.perform(get("/api/monitoring/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("delivery_count").value(10));
    }
    
    @Test
    void testGetMetricsHistory() throws Exception {
        Map<String, Object> history = new HashMap<>();
        history.put("1625000000000", Map.of("delivery_count", 10));
        
        when(metricsCollector.getMetricsHistory()).thenReturn(history);
        
        mockMvc.perform(get("/api/monitoring/metrics/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("1625000000000.delivery_count").value(10));
    }
    
    @Test
    void testGetMetricsForPeriod() throws Exception {
        Map<String, Object> periodMetrics = new HashMap<>();
        periodMetrics.put("1625000000000", Map.of("delivery_count", 10));
        
        when(metricsCollector.getMetricsForPeriod(1625000000000L, 1625000000000L + 3600000L))
                .thenReturn(periodMetrics);
        
        mockMvc.perform(get("/api/monitoring/metrics/period")
                .param("startTime", "1625000000000")
                .param("endTime", "1625003600000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("1625000000000.delivery_count").value(10));
    }
    
    @Test
    void testGetMetricTrends() throws Exception {
        Map<String, Object> trends = new HashMap<>();
        trends.put("average", 10.0);
        
        when(metricsCollector.getMetricTrends("delivery_count", 60))
                .thenReturn(trends);
        
        mockMvc.perform(get("/api/monitoring/metrics/trends")
                .param("metricName", "delivery_count")
                .param("period", "60"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("average").value(10.0));
    }
    
    @Test
    void testGetAlerts() throws Exception {
        Map<String, Object> alerts = new HashMap<>();
        alerts.put("ALERT_001", Map.of("message", "Delivery delay detected"));
        
        when(metricsCollector.getAlerts()).thenReturn(alerts);
        
        mockMvc.perform(get("/api/monitoring/alerts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("ALERT_001.message").value("Delivery delay detected"));
    }
    
    @Test
    void testGetAlertsForPeriod() throws Exception {
        Map<String, Object> periodAlerts = new HashMap<>();
        periodAlerts.put("ALERT_001", Map.of("message", "Delivery delay detected"));
        
        when(metricsCollector.getAlertsForPeriod(1625000000000L, 1625000000000L + 3600000L))
                .thenReturn(periodAlerts);
        
        mockMvc.perform(get("/api/monitoring/alerts/period")
                .param("startTime", "1625000000000")
                .param("endTime", "1625003600000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("ALERT_001.message").value("Delivery delay detected"));
    }
    
    @Test
    void testGetAlertStatistics() throws Exception {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total_alerts", 5);
        
        when(metricsCollector.getAlertStatistics()).thenReturn(stats);
        
        mockMvc.perform(get("/api/monitoring/alerts/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("total_alerts").value(5));
    }
    
    @Test
    void testAcknowledgeAlert() throws Exception {
        doNothing().when(metricsCollector).acknowledgeAlert("ALERT_001");
        
        mockMvc.perform(post("/api/monitoring/alerts/acknowledge")
                .param("alertCode", "ALERT_001"))
                .andExpect(status().isOk());
    }
    
    @Test
    void testGetDeliveryStatus() throws Exception {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "in_progress");
        
        when(logisticsMonitor.getDeliveryStatus("delivery-001")).thenReturn(status);
        
        mockMvc.perform(get("/api/monitoring/delivery/status")
                .param("deliveryId", "delivery-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("status").value("in_progress"));
    }
    
    @Test
    void testGetRouteStatus() throws Exception {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "active");
        
        when(logisticsMonitor.getRouteStatus("route-001")).thenReturn(status);
        
        mockMvc.perform(get("/api/monitoring/route/status")
                .param("routeId", "route-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("status").value("active"));
    }
    
    @Test
    void testGetDemandForecast() throws Exception {
        Map<String, Object> forecast = new HashMap<>();
        forecast.put("expected_demand", 100);
        
        when(logisticsMonitor.getDemandForecast("product-001")).thenReturn(forecast);
        
        mockMvc.perform(get("/api/monitoring/demand/forecast")
                .param("productId", "product-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("expected_demand").value(100));
    }
    
    @Test
    void testGetPerformanceMetrics() throws Exception {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("cpu_usage", 50.0);
        
        when(metricsCollector.getPerformanceMetrics()).thenReturn(metrics);
        
        mockMvc.perform(get("/api/monitoring/performance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("cpu_usage").value(50.0));
    }
    
    @Test
    void testGetResourceUsage() throws Exception {
        Map<String, Object> usage = new HashMap<>();
        usage.put("memory_usage", 75.0);
        
        when(metricsCollector.getResourceUsage()).thenReturn(usage);
        
        mockMvc.perform(get("/api/monitoring/resource/usage"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("memory_usage").value(75.0));
    }
    
    @Test
    void testGetSystemStatus() throws Exception {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "running");
        
        when(metricsCollector.getSystemStatus()).thenReturn(status);
        
        mockMvc.perform(get("/api/monitoring/system/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("status").value("running"));
    }
    
    @Test
    void testGetMaintenanceRequired() throws Exception {
        Map<String, Object> maintenance = new HashMap<>();
        maintenance.put("vehicles", 5);
        
        when(metricsCollector.getMaintenanceRequired()).thenReturn(maintenance);
        
        mockMvc.perform(get("/api/monitoring/maintenance/required"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("vehicles").value(5));
    }
}
