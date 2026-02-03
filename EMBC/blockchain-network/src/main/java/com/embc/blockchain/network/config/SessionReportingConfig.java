package com.embc.blockchain.network.config;

import com.embc.blockchain.network.service.SessionReportingService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Configuration
@EnableScheduling
public class SessionReportingConfig {
    
    private final SessionReportingService reportingService;
    
    public SessionReportingConfig(SessionReportingService reportingService) {
        this.reportingService = reportingService;
    }
    
    @Bean
    public SessionReportingProperties sessionReportingProperties() {
        return new SessionReportingProperties();
    }
    
    @Scheduled(fixedRate = 300000) // Every 5 minutes
    public void generateReport() {
        reportingService.generateSessionReport();
    }
    
    @Scheduled(fixedRate = 3600000) // Every hour
    public void cleanupOldReports() {
        reportingService.cleanupOldReports();
    }
    
    @Scheduled(fixedRate = 1800000) // Every 30 minutes
    public void detectSuspiciousActivities() {
        reportingService.detectSuspiciousActivities();
    }
    
    @ConfigurationProperties(prefix = "session.reporting")
    public static class SessionReportingProperties {
        private Duration reportInterval = Duration.ofMinutes(5);
        private Duration cleanupInterval = Duration.ofHours(1);
        private Duration detectionInterval = Duration.ofMinutes(30);
        private int maxReports = 24; // Keep last 24 hours
        private int maxSuspiciousActivities = 100;
        private int maxConcurrentSessionsPerIp = 3;
        private Duration maxSessionDuration = Duration.ofHours(1);
        private boolean enableIpTracking = true;
        private boolean enableRoleTracking = true;
        private boolean enableDurationTracking = true;
        private boolean enableSuspiciousDetection = true;
        
        // Getters and setters
        public Duration getReportInterval() { return reportInterval; }
        public void setReportInterval(Duration reportInterval) { this.reportInterval = reportInterval; }
        
        public Duration getCleanupInterval() { return cleanupInterval; }
        public void setCleanupInterval(Duration cleanupInterval) { this.cleanupInterval = cleanupInterval; }
        
        public Duration getDetectionInterval() { return detectionInterval; }
        public void setDetectionInterval(Duration detectionInterval) { this.detectionInterval = detectionInterval; }
        
        public int getMaxReports() { return maxReports; }
        public void setMaxReports(int maxReports) { this.maxReports = maxReports; }
        
        public int getMaxSuspiciousActivities() { return maxSuspiciousActivities; }
        public void setMaxSuspiciousActivities(int maxSuspiciousActivities) {
            this.maxSuspiciousActivities = maxSuspiciousActivities;
        }
        
        public int getMaxConcurrentSessionsPerIp() { return maxConcurrentSessionsPerIp; }
        public void setMaxConcurrentSessionsPerIp(int maxConcurrentSessionsPerIp) {
            this.maxConcurrentSessionsPerIp = maxConcurrentSessionsPerIp;
        }
        
        public Duration getMaxSessionDuration() { return maxSessionDuration; }
        public void setMaxSessionDuration(Duration maxSessionDuration) {
            this.maxSessionDuration = maxSessionDuration;
        }
        
        public boolean isEnableIpTracking() { return enableIpTracking; }
        public void setEnableIpTracking(boolean enableIpTracking) {
            this.enableIpTracking = enableIpTracking;
        }
        
        public boolean isEnableRoleTracking() { return enableRoleTracking; }
        public void setEnableRoleTracking(boolean enableRoleTracking) {
            this.enableRoleTracking = enableRoleTracking;
        }
        
        public boolean isEnableDurationTracking() { return enableDurationTracking; }
        public void setEnableDurationTracking(boolean enableDurationTracking) {
            this.enableDurationTracking = enableDurationTracking;
        }
        
        public boolean isEnableSuspiciousDetection() { return enableSuspiciousDetection; }
        public void setEnableSuspiciousDetection(boolean enableSuspiciousDetection) {
            this.enableSuspiciousDetection = enableSuspiciousDetection;
        }
    }
}
