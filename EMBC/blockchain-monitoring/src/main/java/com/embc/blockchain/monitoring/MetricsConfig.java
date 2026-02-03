package com.embc.blockchain.monitoring;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@RequiredArgsConstructor
public class MetricsConfig {
    
    @Bean
    public MetricsCollector metricsCollector() {
        return new MetricsCollector();
    }
    
    @Bean
    public MonitoringService monitoringService() {
        return new MonitoringService();
    }
}
