package com.ecommerce.service;

import com.ecommerce.model.Metric;
import com.ecommerce.repository.MetricRepository;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MonitoringMetricsService {
    
    @Autowired
    private MetricRepository metricRepository;
    
    @Autowired
    private MeterRegistry meterRegistry;
    
    private final Map<String, Timer> operationTimers = new ConcurrentHashMap<>();
    
    @Transactional
    public void recordMetric(String metricName, double value, Map<String, String> tags) {
        Metric metric = new Metric();
        metric.setMetricName(metricName);
        metric.setValue(value);
        metric.setTags(tags);
        metric.setTimestamp(OffsetDateTime.now());
        
        metricRepository.save(metric);
        
        // Record in Micrometer
        meterRegistry.gauge(metricName, tags, value);
    }
    
    public void recordOperationTime(String operationName, Duration duration, Map<String, String> tags) {
        Timer timer = operationTimers.computeIfAbsent(operationName, 
            name -> Timer.builder(name)
                .tags(tags)
                .register(meterRegistry));
        
        timer.record(duration);
    }
    
    public List<Metric> getMetricsByType(String type, int limit) {
        return metricRepository.findByTypeOrderByTimestampDesc(type, limit);
    }
    
    public Map<String, Double> calculateMetricsStatistics(String type, int hours) {
        return metricRepository.calculateStatisticsByTypeAndTimeRange(
            type, 
            OffsetDateTime.now().minusHours(hours), 
            OffsetDateTime.now()
        );
    }
    
    public List<Metric> findAnomalies(String type, double threshold, int hours) {
        return metricRepository.findAnomaliesByTypeAndThreshold(
            type, 
            threshold, 
            OffsetDateTime.now().minusHours(hours), 
            OffsetDateTime.now()
        );
    }
    
    public void cleanupOldMetrics(Duration retentionPeriod) {
        OffsetDateTime cutoff = OffsetDateTime.now().minus(retentionPeriod);
        metricRepository.deleteByTimestampBefore(cutoff);
    }
    
    @Transactional
    public void updateMetricStatus(String metricId, String status) {
        Metric metric = metricRepository.findById(metricId)
            .orElseThrow(() -> new RuntimeException("Metric not found: " + metricId));
        
        metric.setStatus(status);
        metricRepository.save(metric);
    }
    
    public Map<String, Double> getMetricTrends(String type, int hours) {
        return metricRepository.calculateTrendsByTypeAndTimeRange(
            type, 
            OffsetDateTime.now().minusHours(hours), 
            OffsetDateTime.now()
        );
    }
}
