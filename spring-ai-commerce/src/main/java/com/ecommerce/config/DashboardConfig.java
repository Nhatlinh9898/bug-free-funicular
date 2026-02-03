package com.ecommerce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

@Configuration
public class DashboardConfig {
    
    @Bean
    public TaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(10);
        scheduler.setThreadNamePrefix("dashboard-task-");
        return scheduler;
    }
    
    @Bean
    public DashboardMetricsCollector dashboardMetricsCollector(TaskScheduler scheduler) {
        return new DashboardMetricsCollector(scheduler);
    }
}
