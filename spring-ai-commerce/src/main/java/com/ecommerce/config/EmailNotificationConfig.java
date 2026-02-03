package com.ecommerce.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "email")
public class EmailNotificationConfig {
    
    private boolean enabled = true;
    
    private AlertConfig alert;
    private RecommendationConfig recommendation;
    private NodeConfig node;
    private MetricConfig metric;
    
    @Data
    public static class AlertConfig {
        private boolean enabled = true;
        private String[] recipients;
        private String[] ccRecipients;
        private String[] bccRecipients;
        private int severityThreshold = 2; // Only notify for severity >= threshold
        private boolean sendOnStatusChange = true;
        private Duration cooldownPeriod = Duration.ofMinutes(30);
    }
    
    @Data
    public static class RecommendationConfig {
        private boolean enabled = true;
        private String[] recipients;
        private String[] ccRecipients;
        private String[] bccRecipients;
        private int priorityThreshold = 2; // Only notify for priority >= threshold
        private boolean sendOnStatusChange = true;
        private Duration cooldownPeriod = Duration.ofHours(1);
    }
    
    @Data
    public static class NodeConfig {
        private boolean enabled = true;
        private String[] recipients;
        private String[] ccRecipients;
        private String[] bccRecipients;
        private boolean sendOnStatusChange = true;
        private boolean sendPeriodicUpdates = false;
        private Duration updateInterval = Duration.ofHours(1);
    }
    
    @Data
    public static class MetricConfig {
        private boolean enabled = true;
        private String[] recipients;
        private String[] ccRecipients;
        private String[] bccRecipients;
        private double anomalyThreshold = 2.0; // Standard deviations
        private boolean sendOnAnomaly = true;
        private Duration cooldownPeriod = Duration.ofMinutes(15);
    }
}
