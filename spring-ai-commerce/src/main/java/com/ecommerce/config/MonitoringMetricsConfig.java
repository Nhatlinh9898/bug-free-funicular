package com.ecommerce.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.binder.jvm.JvmMemoryMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmGcMetrics;
import io.micrometer.core.instrument.binder.system.ProcessorMetrics;
import io.micrometer.core.instrument.binder.system.UptimeMetrics;
import io.micrometer.core.instrument.binder.system.FileDescriptorMetrics;
import io.micrometer.core.instrument.binder.http.server.TomcatMetrics;
import io.micrometer.core.instrument.binder.cache.CacheMeterBinder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
public class MonitoringMetricsConfig {
    
    @Autowired
    private MeterRegistry meterRegistry;
    
    @Autowired(required = false)
    private CacheManager cacheManager;
    
    public MonitoringMetricsConfig() {
        // JVM Metrics
        new JvmMemoryMetrics().bindTo(meterRegistry);
        new JvmGcMetrics().bindTo(meterRegistry);
        
        // System Metrics
        new ProcessorMetrics().bindTo(meterRegistry);
        new UptimeMetrics().bindTo(meterRegistry);
        new FileDescriptorMetrics().bindTo(meterRegistry);
        
        // Tomcat Metrics (if using Tomcat)
        new TomcatMetrics().bindTo(meterRegistry);
        
        // Cache Metrics
        if (cacheManager != null) {
            cacheManager.getCacheNames().forEach(cacheName -> {
                CacheMeterBinder.bindCache(cacheManager.getCache(cacheName), meterRegistry);
            });
        }
    }
    
    @Scheduled(fixedRate = 60000) // Every minute
    public void collectCustomMetrics() {
        // Custom metrics collection
        meterRegistry.gauge("system.cpu.usage", () -> Runtime.getRuntime().availableProcessors());
        meterRegistry.gauge("system.memory.free", () -> Runtime.getRuntime().freeMemory());
        meterRegistry.gauge("system.memory.total", () -> Runtime.getRuntime().totalMemory());
        meterRegistry.gauge("system.memory.max", () -> Runtime.getRuntime().maxMemory());
    }
    
    @Bean
    public MeterRegistryCustomizer<MeterRegistry> metricsCommonTags() {
        return registry -> registry.config()
                .commonTags("application", "blockchain-monitor");
    }
}
