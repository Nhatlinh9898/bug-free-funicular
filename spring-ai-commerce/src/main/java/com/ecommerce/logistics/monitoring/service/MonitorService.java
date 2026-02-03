package com.ecommerce.logistics.monitoring.service;

import com.ecommerce.logistics.monitoring.model.Metric;
import com.ecommerce.logistics.monitoring.model.Alert;
import com.ecommerce.logistics.monitoring.model.MetricThreshold;
import com.ecommerce.logistics.monitoring.model.AlertRule;
import com.ecommerce.logistics.monitoring.repository.MonitorRepository;
import com.ecommerce.logistics.monitoring.utils.DataAnalyzer;
import com.ecommerce.logistics.monitoring.utils.AlertProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class MonitorService {
    
    @Autowired
    private MonitorRepository repository;
    
    @Autowired
    private DataAnalyzer dataAnalyzer;
    
    @Autowired
    private AlertProcessor alertProcessor;
    
    // Metric Operations
    public Metric createMetric(Metric metric) {
        return repository.save(metric);
    }
    
    public List<Metric> getMetricsByType(String type) {
        return repository.findByType(type);
    }
    
    public List<Metric> getMetricsByTimeRange(Instant startTime, Instant endTime) {
        return repository.findByTimestampBetween(startTime.toEpochMilli(), endTime.toEpochMilli());
    }
    
    public List<Metric> getLatestMetrics(int limit) {
        return repository.findTopByOrderByTimestampDesc(limit);
    }
    
    // Alert Operations
    public Alert createAlert(Alert alert) {
        return repository.save(alert);
    }
    
    public List<Alert> getActiveAlerts() {
        return repository.findByStatus(Alert.Status.ACTIVE.toString());
    }
    
    public void acknowledgeAlert(Long alertId, String userId) {
        Alert alert = repository.findById(alertId)
                .orElseThrow(() -> new RuntimeException("Alert not found"));
        alert.setAcknowledged(true);
        alert.setAcknowledgedAt(Instant.now());
        alert.setAcknowledgedBy(userId);
        repository.save(alert);
    }
    
    // Threshold Operations
    public MetricThreshold createThreshold(MetricThreshold threshold) {
        return repository.save(threshold);
    }
    
    public List<MetricThreshold> getThresholdsByType(String type) {
        return repository.findByType(type);
    }
    
    // Alert Rule Operations
    public AlertRule createAlertRule(AlertRule rule) {
        return repository.save(rule);
    }
    
    public List<AlertRule> getActiveRules() {
        return repository.findByStatus(AlertRule.Status.ACTIVE.toString());
    }
    
    // Monitoring Operations
    public void processMetrics(List<Metric> metrics) {
        for (Metric metric : metrics) {
            processMetric(metric);
        }
    }
    
    private void processMetric(Metric metric) {
        // Analyze metric data
        Map<String, Object> analysis = dataAnalyzer.analyze(metric);
        
        // Check thresholds
        List<MetricThreshold> thresholds = getThresholdsByType(metric.getType());
        for (MetricThreshold threshold : thresholds) {
            if (checkThreshold(metric, threshold)) {
                // Generate alert if threshold is violated
                Alert alert = createAlertFromMetric(metric, threshold);
                repository.save(alert);
            }
        }
    }
    
    private boolean checkThreshold(Metric metric, MetricThreshold threshold) {
        double metricValue = metric.getValue();
        double thresholdValue = threshold.getValue();
        
        switch (threshold.getComparison()) {
            case "GREATER_THAN":
                return metricValue > thresholdValue;
            case "LESS_THAN":
                return metricValue < thresholdValue;
            case "EQUAL_TO":
                return metricValue == thresholdValue;
            case "GREATER_THAN_EQUAL":
                return metricValue >= thresholdValue;
            case "LESS_THAN_EQUAL":
                return metricValue <= thresholdValue;
            default:
                return false;
        }
    }
    
    private Alert createAlertFromMetric(Metric metric, MetricThreshold threshold) {
        Alert alert = new Alert();
        alert.setType(metric.getType());
        alert.setSubtype(metric.getSubtype());
        alert.setSource(metric.getSource());
        alert.setTag(metric.getTag());
        alert.setDescription("Metric threshold exceeded: " + threshold.getValue() + " " + threshold.getUnit());
        alert.setSeverity(Alert.Severity.CRITICAL.toString());
        alert.setStatus(Alert.Status.ACTIVE.toString());
        alert.setTimestamp(metric.getTimestamp());
        alert.setMetadata(Map.of(
            "metricId", metric.getId(),
            "thresholdId", threshold.getId(),
            "value", metric.getValue()
        ));
        return alert;
    }
    
    // Maintenance Operations
    public void cleanupOldMetrics(Instant cutoff) {
        repository.deleteByTimestampBefore(cutoff.toEpochMilli());
    }
    
    public void cleanupOldAlerts(Instant cutoff) {
        repository.deleteAlertsByTimestampBefore(cutoff.toEpochMilli());
    }
    
    // Health Check Operations
    public Map<String, Object> getHealthStatus() {
        return Map.of(
            "status", "UP",
            "timestamp", Instant.now(),
            "activeMetrics", repository.count(),
            "activeAlerts", repository.countByStatus(Alert.Status.ACTIVE.toString())
        );
    }
}
