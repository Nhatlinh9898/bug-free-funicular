package com.ecommerce.verification.monitoring.config;

import com.ecommerce.verification.monitoring.audit.MonitoringAuditVerificationService;
import com.ecommerce.verification.monitoring.analytics.MonitoringAnalyticsVerificationService;
import com.ecommerce.verification.monitoring.consistency.MonitoringConsistencyVerificationService;
import com.ecommerce.verification.monitoring.employee.EmployeeVerificationService;
import com.ecommerce.verification.monitoring.integration.MonitoringVerificationIntegrationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MonitoringVerificationConfig {
    
    @Bean
    public EmployeeVerificationService employeeVerificationService() {
        return new EmployeeVerificationService();
    }
    
    @Bean
    public MonitoringAuditVerificationService auditVerificationService() {
        return new MonitoringAuditVerificationService();
    }
    
    @Bean
    public MonitoringAnalyticsVerificationService analyticsVerificationService() {
        return new MonitoringAnalyticsVerificationService();
    }
    
    @Bean
    public MonitoringConsistencyVerificationService consistencyVerificationService() {
        return new MonitoringConsistencyVerificationService();
    }
    
    @Bean
    public MonitoringVerificationIntegrationService monitoringVerificationIntegrationService(
            EmployeeVerificationService employeeService,
            MonitoringAuditVerificationService auditService,
            MonitoringAnalyticsVerificationService analyticsService,
            MonitoringConsistencyVerificationService consistencyService) {
        
        MonitoringVerificationIntegrationService service = new MonitoringVerificationIntegrationService();
        service.setEmployeeService(employeeService);
        service.setAuditService(auditService);
        service.setAnalyticsService(analyticsService);
        service.setConsistencyService(consistencyService);
        return service;
    }
}
