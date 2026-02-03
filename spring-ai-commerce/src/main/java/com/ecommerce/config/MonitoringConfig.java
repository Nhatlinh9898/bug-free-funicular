package com.ecommerce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

@Configuration
@EnableScheduling
public class MonitoringConfig {
    
    @Bean
    public ThreadPoolTaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(10);
        scheduler.setThreadNamePrefix("monitoring-scheduler-");
        return scheduler;
    }
    
    @Bean
    public MonitoringProperties monitoringProperties() {
        return new MonitoringProperties();
    }
}

public class MonitoringProperties {
    
    private int collectionInterval = 30000; // 30 seconds
    private int historySize = 100;
    private int alertThreshold = 80;
    private int maintenanceThreshold = 90;
    private int batteryThreshold = 20;
    private int deliveryDelayThreshold = 30;
    private int trafficCongestionThreshold = 50;
    private int forecastErrorThreshold = 20;
    private int inventoryThreshold = 30;
    
    // Getters and Setters
    public int getCollectionInterval() {
        return collectionInterval;
    }
    
    public void setCollectionInterval(int collectionInterval) {
        this.collectionInterval = collectionInterval;
    }
    
    public int getHistorySize() {
        return historySize;
    }
    
    public void setHistorySize(int historySize) {
        this.historySize = historySize;
    }
    
    public int getAlertThreshold() {
        return alertThreshold;
    }
    
    public void setAlertThreshold(int alertThreshold) {
        this.alertThreshold = alertThreshold;
    }
    
    public int getMaintenanceThreshold() {
        return maintenanceThreshold;
    }
    
    public void setMaintenanceThreshold(int maintenanceThreshold) {
        this.maintenanceThreshold = maintenanceThreshold;
    }
    
    public int getBatteryThreshold() {
        return batteryThreshold;
    }
    
    public void setBatteryThreshold(int batteryThreshold) {
        this.batteryThreshold = batteryThreshold;
    }
    
    public int getDeliveryDelayThreshold() {
        return deliveryDelayThreshold;
    }
    
    public void setDeliveryDelayThreshold(int deliveryDelayThreshold) {
        this.deliveryDelayThreshold = deliveryDelayThreshold;
    }
    
    public int getTrafficCongestionThreshold() {
        return trafficCongestionThreshold;
    }
    
    public void setTrafficCongestionThreshold(int trafficCongestionThreshold) {
        this.trafficCongestionThreshold = trafficCongestionThreshold;
    }
    
    public int getForecastErrorThreshold() {
        return forecastErrorThreshold;
    }
    
    public void setForecastErrorThreshold(int forecastErrorThreshold) {
        this.forecastErrorThreshold = forecastErrorThreshold;
    }
    
    public int getInventoryThreshold() {
        return inventoryThreshold;
    }
    
    public void setInventoryThreshold(int inventoryThreshold) {
        this.inventoryThreshold = inventoryThreshold;
    }
}
