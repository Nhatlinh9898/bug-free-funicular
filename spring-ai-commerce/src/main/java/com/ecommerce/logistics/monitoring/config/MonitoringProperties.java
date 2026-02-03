package com.ecommerce.logistics.monitoring.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "monitoring")
@Data
public class MonitoringProperties {
    
    private Collection collection;
    private Thresholds thresholds;
    private Alerts alerts;
    private Performance performance;
    private Visualization visualization;
    private Storage storage;
    private Security security;
    private Notifications notifications;
    private Maintenance maintenance;
    private Advanced advanced;
    private Integrations integrations;
    private Logging logging;
    private Endpoints endpoints;
    
    @Data
    public static class Collection {
        private int interval;
        private History history;
        private Batch batch;
    }
    
    @Data
    public static class History {
        private int size;
        private int retention;
    }
    
    @Data
    public static class Batch {
        private int size;
        private int timeout;
    }
    
    @Data
    public static class Thresholds {
        private Delivery delivery;
        private Route route;
        private Demand demand;
    }
    
    @Data
    public static class Delivery {
        private int delay;
        private int battery;
        private int successRate;
    }
    
    @Data
    public static class Route {
        private int optimization;
        private int traffic;
        private int maintenance;
    }
    
    @Data
    public static class Demand {
        private int forecastError;
        private int inventory;
        private int marketRisk;
    }
    
    @Data
    public static class Alerts {
        private Delivery delivery;
        private Route route;
        private Demand demand;
    }
    
    @Data
    public static class Performance {
        private Cpu cpu;
        private Memory memory;
        private Disk disk;
    }
    
    @Data
    public static class Cpu {
        private int warning;
        private int critical;
    }
    
    @Data
    public static class Memory {
        private int warning;
        private int critical;
    }
    
    @Data
    public static class Disk {
        private int warning;
        private int critical;
    }
    
    @Data
    public static class Visualization {
        private int refreshRate;
        private Chart chart;
        private Dashboard dashboard;
    }
    
    @Data
    public static class Chart {
        private int width;
        private int height;
        private String type;
    }
    
    @Data
    public static class Dashboard {
        private String layout;
        private String theme;
    }
    
    @Data
    public static class Storage {
        private String type;
        private Retention retention;
        private boolean compression;
        private boolean encryption;
    }
    
    @Data
    public static class Retention {
        private int metrics;
        private int alerts;
        private int logs;
    }
    
    @Data
    public static class Security {
        private boolean authentication;
        private boolean authorization;
        private boolean auditLogs;
        private Encryption encryption;
    }
    
    @Data
    public static class Encryption {
        private boolean enabled;
        private int keySize;
    }
    
    @Data
    public static class Notifications {
        private Email email;
        private Sms sms;
        private Webhook webhook;
    }
    
    @Data
    public static class Email {
        private boolean enabled;
        private String provider;
        private String from;
    }
    
    @Data
    public static class Sms {
        private boolean enabled;
        private String provider;
    }
    
    @Data
    public static class Webhook {
        private boolean enabled;
        private String url;
    }
    
    @Data
    public static class Maintenance {
        private Window window;
        private Backup backup;
        private Cleanup cleanup;
    }
    
    @Data
    public static class Window {
        private String start;
        private String end;
    }
    
    @Data
    public static class Backup {
        private String frequency;
        private int retention;
    }
    
    @Data
    public static class Cleanup {
        private boolean enabled;
        private String frequency;
    }
    
    @Data
    public static class Advanced {
        private Sampling sampling;
        private AnomalyDetection anomalyDetection;
        private MachineLearning machineLearning;
    }
    
    @Data
    public static class Sampling {
        private int rate;
        private String type;
    }
    
    @Data
    public static class AnomalyDetection {
        private boolean enabled;
        private int threshold;
        private int window;
    }
    
    @Data
    public static class MachineLearning {
        private boolean enabled;
        private String modelPath;
        private int updateFrequency;
    }
    
    @Data
    public static class Integrations {
        private ThirdParty thirdParty;
        private Custom custom;
    }
    
    @Data
    public static class ThirdParty {
        private boolean enabled;
        private List<String> providers;
    }
    
    @Data
    public static class Custom {
        private boolean enabled;
        private List<Endpoint> endpoints;
    }
    
    @Data
    public static class Endpoint {
        private String url;
        private String method;
        private Map<String, String> headers;
    }
    
    @Data
    public static class Logging {
        private String level;
        private String format;
        private List<String> output;
        private int retention;
    }
    
    @Data
    public static class Endpoints {
        private Health health;
        private Metrics metrics;
        private Dashboard dashboard;
        private Alerts alerts;
    }
    
    @Data
    public static class Health {
        private boolean enabled;
        private String path;
        private boolean sensitive;
    }
    
    @Data
    public static class Metrics {
        private boolean enabled;
        private String path;
        private boolean sensitive;
    }
    
    @Data
    public static class Dashboard {
        private boolean enabled;
        private String path;
        private boolean sensitive;
    }
    
    @Data
    public static class Alerts {
        private boolean enabled;
        private String path;
        private boolean sensitive;
    }
}
