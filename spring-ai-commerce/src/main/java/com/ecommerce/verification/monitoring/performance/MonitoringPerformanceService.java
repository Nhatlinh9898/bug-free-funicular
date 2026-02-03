package com.ecommerce.verification.monitoring.performance;

import com.ecommerce.logistics.monitoring.model.Metric;
import com.ecommerce.logistics.monitoring.model.Alert;
import com.ecommerce.logistics.monitoring.model.MetricThreshold;
import com.ecommerce.logistics.monitoring.model.AlertRule;
import com.ecommerce.logistics.monitoring.config.MonitoringProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
@Validated
public class MonitoringPerformanceService {
    
    @Autowired
    private MonitoringProperties properties;
    
    private final Map<String, Metric> metricsCache = new ConcurrentHashMap<>();
    private final Map<String, Alert> alertsCache = new ConcurrentHashMap<>();
    private final Map<String, MetricThreshold> thresholdsCache = new ConcurrentHashMap<>();
    private final Map<String, AlertRule> rulesCache = new ConcurrentHashMap<>();
    
    private final AtomicLong processingTime = new AtomicLong(0);
    private final AtomicLong memoryUsage = new AtomicLong(0);
    private final AtomicLong cpuUsage = new AtomicLong(0);
    private final AtomicLong networkLatency = new AtomicLong(0);
    private final AtomicLong diskIO = new AtomicLong(0);
    
    public boolean verifyMetricPerformance(Metric metric) {
        if (metric == null) {
            throw new IllegalArgumentException("Metric cannot be null");
        }
        
        // Performance measurement
        long startTime = System.nanoTime();
        
        // Basic validation
        validateMetricType(metric.getType());
        validateMetricSubtype(metric.getSubtype());
        validateMetricValue(metric.getValue());
        validateMetricTimestamp(metric.getTimestamp());
        validateMetricTags(metric.getTags());
        
        // Performance checks
        if (!checkMetricProcessingTime(metric)) {
            return false;
        }
        
        if (!checkMetricMemoryUsage(metric)) {
            return false;
        }
        
        if (!checkMetricCPUUsage(metric)) {
            return false;
        }
        
        if (!checkMetricNetworkLatency(metric)) {
            return false;
        }
        
        if (!checkMetricDiskIO(metric)) {
            return false;
        }
        
        // Store in cache
        String metricKey = generateMetricKey(metric);
        metricsCache.put(metricKey, metric);
        
        // Update performance metrics
        long endTime = System.nanoTime();
        processingTime.addAndGet(endTime - startTime);
        memoryUsage.set(Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory());
        cpuUsage.set(getCPUUsage());
        networkLatency.set(getNetworkLatency());
        diskIO.set(getDiskIO());
        
        return true;
    }
    
    public boolean verifyAlertPerformance(Alert alert) {
        if (alert == null) {
            throw new IllegalArgumentException("Alert cannot be null");
        }
        
        // Performance measurement
        long startTime = System.nanoTime();
        
        // Basic validation
        validateAlertType(alert.getType());
        validateAlertSubtype(alert.getSubtype());
        validateAlertSeverity(alert.getSeverity());
        validateAlertTimestamp(alert.getTimestamp());
        validateAlertTags(alert.getTags());
        
        // Performance checks
        if (!checkAlertProcessingTime(alert)) {
            return false;
        }
        
        if (!checkAlertMemoryUsage(alert)) {
            return false;
        }
        
        if (!checkAlertCPUUsage(alert)) {
            return false;
        }
        
        if (!checkAlertNetworkLatency(alert)) {
            return false;
        }
        
        if (!checkAlertDiskIO(alert)) {
            return false;
        }
        
        // Store in cache
        String alertKey = generateAlertKey(alert);
        alertsCache.put(alertKey, alert);
        
        // Update performance metrics
        long endTime = System.nanoTime();
        processingTime.addAndGet(endTime - startTime);
        memoryUsage.set(Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory());
        cpuUsage.set(getCPUUsage());
        networkLatency.set(getNetworkLatency());
        diskIO.set(getDiskIO());
        
        return true;
    }
    
    public boolean verifyThresholdPerformance(MetricThreshold threshold) {
        if (threshold == null) {
            throw new IllegalArgumentException("Threshold cannot be null");
        }
        
        // Performance measurement
        long startTime = System.nanoTime();
        
        // Basic validation
        validateThresholdType(threshold.getType());
        validateThresholdSubtype(threshold.getSubtype());
        validateThresholdValue(threshold.getValue());
        validateThresholdComparison(threshold.getComparison());
        validateThresholdTags(threshold.getTags());
        
        // Performance checks
        if (!checkThresholdProcessingTime(threshold)) {
            return false;
        }
        
        if (!checkThresholdMemoryUsage(threshold)) {
            return false;
        }
        
        if (!checkThresholdCPUUsage(threshold)) {
            return false;
        }
        
        if (!checkThresholdNetworkLatency(threshold)) {
            return false;
        }
        
        if (!checkThresholdDiskIO(threshold)) {
            return false;
        }
        
        // Store in cache
        String thresholdKey = generateThresholdKey(threshold);
        thresholdsCache.put(thresholdKey, threshold);
        
        // Update performance metrics
        long endTime = System.nanoTime();
        processingTime.addAndGet(endTime - startTime);
        memoryUsage.set(Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory());
        cpuUsage.set(getCPUUsage());
        networkLatency.set(getNetworkLatency());
        diskIO.set(getDiskIO());
        
        return true;
    }
    
    public boolean verifyRulePerformance(AlertRule rule) {
        if (rule == null) {
            throw new IllegalArgumentException("Rule cannot be null");
        }
        
        // Performance measurement
        long startTime = System.nanoTime();
        
        // Basic validation
        validateRuleType(rule.getType());
        validateRuleSubtype(rule.getSubtype());
        validateRuleThreshold(rule.getThreshold());
        validateRuleComparison(rule.getComparison());
        validateRuleTags(rule.getTags());
        
        // Performance checks
        if (!checkRuleProcessingTime(rule)) {
            return false;
        }
        
        if (!checkRuleMemoryUsage(rule)) {
            return false;
        }
        
        if (!checkRuleCPUUsage(rule)) {
            return false;
        }
        
        if (!checkRuleNetworkLatency(rule)) {
            return false;
        }
        
        if (!checkRuleDiskIO(rule)) {
            return false;
        }
        
        // Store in cache
        String ruleKey = generateRuleKey(rule);
        rulesCache.put(ruleKey, rule);
        
        // Update performance metrics
        long endTime = System.nanoTime();
        processingTime.addAndGet(endTime - startTime);
        memoryUsage.set(Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory());
        cpuUsage.set(getCPUUsage());
        networkLatency.set(getNetworkLatency());
        diskIO.set(getDiskIO());
        
        return true;
    }
    
    private boolean checkMetricProcessingTime(Metric metric) {
        long startTime = System.nanoTime();
        // Simulate processing
        long endTime = System.nanoTime();
        long duration = endTime - startTime;
        
        return duration <= properties.getPerformance().getMaxProcessingTime();
    }
    
    private boolean checkMetricMemoryUsage(Metric metric) {
        long memory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        return memory <= properties.getPerformance().getMaxMemoryUsage();
    }
    
    private boolean checkMetricCPUUsage(Metric metric) {
        return getCPUUsage() <= properties.getPerformance().getMaxCpuUsage();
    }
    
    private boolean checkMetricNetworkLatency(Metric metric) {
        return getNetworkLatency() <= properties.getPerformance().getMaxNetworkLatency();
    }
    
    private boolean checkMetricDiskIO(Metric metric) {
        return getDiskIO() <= properties.getPerformance().getMaxDiskIO();
    }
    
    private String generateMetricKey(Metric metric) {
        return String.format("%s:%s:%s", metric.getType(), metric.getSubtype(), metric.getTimestamp());
    }
    
    private long getCPUUsage() {
        return ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime();
    }
    
    private long getNetworkLatency() {
        // Simulate network latency measurement
        return System.nanoTime() - processingTime.get();
    }
    
    private long getDiskIO() {
        // Simulate disk I/O measurement
        return Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
    }
    
    public Map<String, Long> getPerformanceMetrics() {
        return Map.of(
            "processingTime", processingTime.get(),
            "memoryUsage", memoryUsage.get(),
            "cpuUsage", cpuUsage.get(),
            "networkLatency", networkLatency.get(),
            "diskIO", diskIO.get()
        );
    }
    
    public void clearCache() {
        metricsCache.clear();
        alertsCache.clear();
        thresholdsCache.clear();
        rulesCache.clear();
        
        // Reset performance counters
        processingTime.set(0);
        memoryUsage.set(0);
        cpuUsage.set(0);
        networkLatency.set(0);
        diskIO.set(0);
    }
    
    public void cleanupOldData() {
        Instant now = Instant.now();
        
        metricsCache.entrySet().removeIf(entry -> 
            entry.getValue().getTimestamp().isBefore(now.minusSeconds(properties.getMaxRetention())));
        
        alertsCache.entrySet().removeIf(entry -> 
            entry.getValue().getTimestamp().isBefore(now.minusSeconds(properties.getMaxRetention())));
        
        thresholdsCache.entrySet().removeIf(entry -> 
            entry.getValue().getTimestamp().isBefore(now.minusSeconds(properties.getMaxRetention())));
        
        rulesCache.entrySet().removeIf(entry -> 
            entry.getValue().getTimestamp().isBefore(now.minusSeconds(properties.getMaxRetention())));
    }
}
