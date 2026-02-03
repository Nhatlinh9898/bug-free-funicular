package com.ecommerce.logistics.monitoring.config;

import com.ecommerce.logistics.monitoring.MetricsCollector;
import com.ecommerce.logistics.monitoring.LogisticsMonitor;
import com.ecommerce.logistics.monitoring.dashboard.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

@Configuration
public class MonitoringConfig {
    
    @Autowired
    private MonitoringProperties properties;
    
    @Bean
    public ThreadPoolTaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(10);
        scheduler.setThreadNamePrefix("monitoring-scheduler-");
        return scheduler;
    }
    
    @Bean
    public MetricsCollector metricsCollector() {
        MetricsCollector collector = new MetricsCollector();
        collector.setCollectionInterval(properties.getCollection().getInterval());
        collector.setHistorySize(properties.getCollection().getHistory().getSize());
        collector.setBatchSize(properties.getCollection().getBatch().getSize());
        collector.setBatchTimeout(properties.getCollection().getBatch().getTimeout());
        return collector;
    }
    
    @Bean
    public LogisticsMonitor logisticsMonitor() {
        LogisticsMonitor monitor = new LogisticsMonitor();
        monitor.setThresholds(properties.getThresholds());
        monitor.setAlerts(properties.getAlerts());
        return monitor;
    }
    
    @Bean
    public DashboardService dashboardService() {
        DashboardService dashboard = new DashboardService();
        dashboard.setVisualizationConfig(properties.getVisualization());
        return dashboard;
    }
    
    @Bean
    public MonitoringProperties monitoringProperties() {
        return properties;
    }
    
    // Configure monitoring endpoints
    @Bean
    public void configureEndpoints() {
        properties.getEndpoints().getHealth().setEnabled(true);
        properties.getEndpoints().getMetrics().setEnabled(true);
        properties.getEndpoints().getDashboard().setEnabled(true);
        properties.getEndpoints().getAlerts().setEnabled(true);
    }
    
    // Configure alert notifications
    @Bean
    public void configureAlerts() {
        properties.getAlerts().getDelivery().setDelay(properties.getThresholds().getDelivery().getDelay());
        properties.getAlerts().getRoute().setOptimization(properties.getThresholds().getRoute().getOptimization());
        properties.getAlerts().getDemand().setForecastError(properties.getThresholds().getDemand().getForecastError());
    }
    
    // Configure performance monitoring
    @Bean
    public void configurePerformance() {
        properties.getPerformance().getCpu().setWarning(70);
        properties.getPerformance().getCpu().setCritical(90);
        properties.getPerformance().getMemory().setWarning(80);
        properties.getPerformance().getMemory().setCritical(95);
        properties.getPerformance().getDisk().setWarning(85);
        properties.getPerformance().getDisk().setCritical(95);
    }
    
    // Configure visualization settings
    @Bean
    public void configureVisualization() {
        properties.getVisualization().setRefreshRate(30);
        properties.getVisualization().getChart().setWidth(1200);
        properties.getVisualization().getChart().setHeight(600);
        properties.getVisualization().getChart().setType("LINE");
        properties.getVisualization().getDashboard().setLayout("GRID");
        properties.getVisualization().getDashboard().setTheme("DARK");
    }
    
    // Configure storage settings
    @Bean
    public void configureStorage() {
        properties.getStorage().setType("DATABASE");
        properties.getStorage().getRetention().setMetrics(30);
        properties.getStorage().getRetention().setAlerts(90);
        properties.getStorage().getRetention().setLogs(180);
        properties.getStorage().setCompression(true);
        properties.getStorage().setEncryption(true);
    }
    
    // Configure security settings
    @Bean
    public void configureSecurity() {
        properties.getSecurity().setAuthentication(true);
        properties.getSecurity().setAuthorization(true);
        properties.getSecurity().setAuditLogs(true);
        properties.getSecurity().getEncryption().setEnabled(true);
        properties.getSecurity().getEncryption().setKeySize(256);
    }
    
    // Configure notifications
    @Bean
    public void configureNotifications() {
        properties.getNotifications().getEmail().setEnabled(true);
        properties.getNotifications().getEmail().setProvider("SMTP");
        properties.getNotifications().getEmail().setFrom("monitoring@ecommerce.com");
        properties.getNotifications().getSms().setEnabled(true);
        properties.getNotifications().getSms().setProvider("TWILIO");
        properties.getNotifications().getWebhook().setEnabled(true);
        properties.getNotifications().getWebhook().setUrl("https://webhook.example.com");
    }
    
    // Configure maintenance settings
    @Bean
    public void configureMaintenance() {
        properties.getMaintenance().getWindow().setStart("23:00");
        properties.getMaintenance().getWindow().setEnd("06:00");
        properties.getMaintenance().getBackup().setFrequency("DAILY");
        properties.getMaintenance().getBackup().setRetention(30);
        properties.getMaintenance().getCleanup().setEnabled(true);
        properties.getMaintenance().getCleanup().setFrequency("WEEKLY");
    }
    
    // Configure advanced settings
    @Bean
    public void configureAdvanced() {
        properties.getAdvanced().getSampling().setRate(100);
        properties.getAdvanced().getSampling().setType("RANDOM");
        properties.getAdvanced().getAnomalyDetection().setEnabled(true);
        properties.getAdvanced().getAnomalyDetection().setThreshold(3);
        properties.getAdvanced().getAnomalyDetection().setWindow(60);
        properties.getAdvanced().getMachineLearning().setEnabled(true);
        properties.getAdvanced().getMachineLearning().setModelPath("models/monitoring");
        properties.getAdvanced().getMachineLearning().setUpdateFrequency(24);
    }
    
    // Configure integrations
    @Bean
    public void configureIntegrations() {
        properties.getIntegrations().getThirdParty().setEnabled(true);
        properties.getIntegrations().getThirdParty().getProviders().add("NEW_RELIC");
        properties.getIntegrations().getThirdParty().getProviders().add("DATADOG");
        properties.getIntegrations().getThirdParty().getProviders().add("PROMETHEUS");
        properties.getIntegrations().getCustom().setEnabled(true);
        
        Endpoint endpoint = new Endpoint();
        endpoint.setUrl("https://api.custom.com");
        endpoint.setMethod("POST");
        endpoint.setHeaders(Map.of("Authorization", "Bearer {{token}}"));
        
        properties.getIntegrations().getCustom().getEndpoints().add(endpoint);
    }
    
    // Configure logging
    @Bean
    public void configureLogging() {
        properties.getLogging().setLevel("INFO");
        properties.getLogging().setFormat("JSON");
        properties.getLogging().getOutput().add("CONSOLE");
        properties.getLogging().getOutput().add("FILE");
        properties.getLogging().getOutput().add("DATABASE");
        properties.getLogging().setRetention(30);
    }
}
