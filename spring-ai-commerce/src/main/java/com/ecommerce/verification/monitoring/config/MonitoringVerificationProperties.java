package com.ecommerce.verification.monitoring.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "verification")
public class MonitoringVerificationProperties {
    
    private Employee employee = new Employee();
    private Department department = new Department();
    private Audit audit = new Audit();
    private Analytics analytics = new Analytics();
    private Consistency consistency = new Consistency();
    private Integration integration = new Integration();
    private Cache cache = new Cache();
    private Logging logging = new Logging();
    private Security security = new Security();
    private Performance performance = new Performance();
    private Compliance compliance = new Compliance();
    private Anomaly anomaly = new Anomaly();
    
    @Data
    public static class Employee {
        private int maxLoginAttempts = 5;
        private double minPerformanceScore = 70;
        private double minAttendanceRate = 90;
        private double minEngagementScore = 80;
        private long activityWindow = 86400;
        private long maxRetention = 2592000;
    }
    
    @Data
    public static class Department {
        private double maxBudgetUtilization = 90;
        private double maxTurnoverRate = 15;
        private double minPerformanceScore = 75;
        private long activityWindow = 86400;
        private long maxRetention = 2592000;
    }
    
    @Data
    public static class Audit {
        private int maxActionsPerMinute = 100;
        private int maxConcurrentUsers = 500;
        private int maxRequestsPerSecond = 1000;
        private long activityWindow = 86400;
        private long maxRetention = 2592000;
    }
    
    @Data
    public static class Analytics {
        private int maxLoginAttempts = 5;
        private double minPerformanceScore = 70;
        private double minAttendanceRate = 90;
        private double minEngagementScore = 80;
        private long activityWindow = 86400;
        private long maxRetention = 2592000;
        private double maxBudgetUtilization = 90;
        private double maxTurnoverRate = 15;
        private double minDepartmentPerformance = 75;
    }
    
    @Data
    public static class Consistency {
        private int maxRetries = 3;
        private int timeoutMs = 5000;
        private int cacheTtl = 3600;
        private int maxCacheSize = 10000;
        private long activityWindow = 86400;
        private long maxRetention = 2592000;
    }
    
    @Data
    public static class Integration {
        private int maxParallelVerification = 10;
        private int timeoutMs = 30000;
        private int retryCount = 3;
        private int retryDelayMs = 1000;
        private long activityWindow = 86400;
        private long maxRetention = 2592000;
    }
    
    @Data
    public static class Cache {
        private int ttl = 3600;
        private int maxSize = 10000;
        private int cleanupInterval = 3600;
        private long activityWindow = 86400;
        private long maxRetention = 2592000;
    }
    
    @Data
    public static class Logging {
        private String level = "INFO";
        private int maxSize = 10485760;
        private int maxHistory = 30;
        private long activityWindow = 86400;
        private long maxRetention = 2592000;
    }
    
    @Data
    public static class Security {
        private int maxSessionDuration = 28800;
        private int passwordExpirationDays = 90;
        private int maxLoginFailures = 5;
        private long activityWindow = 86400;
        private long maxRetention = 2592000;
    }
    
    @Data
    public static class Performance {
        private int maxResponseTimeMs = 1000;
        private int maxConcurrentRequests = 100;
        private long activityWindow = 86400;
        private long maxRetention = 2592000;
    }
    
    @Data
    public static class Compliance {
        private int maxViolations = 5;
        private long activityWindow = 86400;
        private long maxRetention = 2592000;
    }
    
    @Data
    public static class Anomaly {
        private double threshold = 3;
        private long activityWindow = 86400;
        private long maxRetention = 2592000;
    }
}
