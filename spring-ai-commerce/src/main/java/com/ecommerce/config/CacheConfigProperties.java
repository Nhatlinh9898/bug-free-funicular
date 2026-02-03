package com.ecommerce.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import java.time.Duration;

@Data
@ConfigurationProperties(prefix = "cache")
public class CacheConfigProperties {
    
    private Duration nodeCacheExpiry = Duration.ofMinutes(30);
    private Duration metricCacheExpiry = Duration.ofMinutes(15);
    private Duration alertCacheExpiry = Duration.ofMinutes(10);
    private Duration recommendationCacheExpiry = Duration.ofMinutes(20);
    
    private int maxNodeCacheSize = 1000;
    private int maxMetricCacheSize = 5000;
    private int maxAlertCacheSize = 2000;
    private int maxRecommendationCacheSize = 1500;
    
    private boolean enableCache = true;
    private boolean enableMetricsCache = true;
    private boolean enableAlertCache = true;
    private boolean enableRecommendationCache = true;
    
    private boolean autoRefreshMetrics = true;
    private Duration metricsRefreshInterval = Duration.ofMinutes(5);
    
    private boolean autoRefreshAlerts = true;
    private Duration alertsRefreshInterval = Duration.ofMinutes(2);
    
    private boolean autoRefreshRecommendations = true;
    private Duration recommendationsRefreshInterval = Duration.ofMinutes(3);
}
