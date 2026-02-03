package com.ecommerce.metrics;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import com.ecommerce.service.UserActivityAnalyzer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class UserActivityMetrics {
    
    @Autowired
    private UserActivityAnalyzer activityAnalyzer;
    
    @Autowired
    private MeterRegistry meterRegistry;
    
    @Scheduled(fixedRate = 60000) // Update metrics every minute
    public void updateMetrics() {
        // Active users metric
        Gauge.builder("user.activity.active_users", activityAnalyzer::getActiveUsersByHour)
            .description("Number of active users by hour")
            .register(meterRegistry);
        
        // Compliance violations metric
        Gauge.builder("user.activity.compliance_violations", activityAnalyzer::getComplianceViolationsByDepartment)
            .description("Compliance violations by department")
            .register(meterRegistry);
        
        // Anomalies metric
        Gauge.builder("user.activity.anomalies", activityAnalyzer::getAnomaliesByUser)
            .description("Anomalies detected by user")
            .register(meterRegistry);
        
        // Device distribution metric
        Gauge.builder("user.activity.device_distribution", activityAnalyzer::getDeviceUsageDistribution)
            .description("Device usage distribution")
            .register(meterRegistry);
        
        // Browser distribution metric
        Gauge.builder("user.activity.browser_distribution", activityAnalyzer::getBrowserUsageDistribution)
            .description("Browser usage distribution")
            .register(meterRegistry);
        
        // Response time metric
        Gauge.builder("user.activity.response_time", activityAnalyzer::getAverageResponseTimeByHour)
            .description("Average response time by hour")
            .register(meterRegistry);
    }
}
