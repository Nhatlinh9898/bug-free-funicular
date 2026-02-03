package com.ecommerce.service;

import com.ecommerce.model.Metric;
import com.ecommerce.repository.MetricRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MetricService {
    @Autowired
    private MetricRepository metricRepository;

    public List<Metric> getAllMetrics() {
        return metricRepository.findAll();
    }

    public List<Metric> getMetricsByNode(String nodeId) {
        return metricRepository.findByNodeId(nodeId);
    }

    public List<Metric> getMetricsByType(Metric.MetricType type) {
        return metricRepository.findByType(type);
    }

    public List<Metric> getMetricsByName(String name) {
        return metricRepository.findByMetricName(name);
    }

    public List<Metric> getMetricsByTimeRange(LocalDateTime start, LocalDateTime end) {
        return metricRepository.findMetricsByTimeRange(start, end);
    }

    public List<Metric> getNodeMetricsByTimeRange(String nodeId, LocalDateTime start, LocalDateTime end) {
        return metricRepository.findNodeMetricsByTimeRange(nodeId, start, end);
    }

    public List<Metric> getTypeMetricsByTimeRange(Metric.MetricType type, LocalDateTime start, LocalDateTime end) {
        return metricRepository.findTypeMetricsByTimeRange(type, start, end);
    }

    public Double getAverageMetricValue(Metric.MetricType type, String name, LocalDateTime start, LocalDateTime end) {
        return metricRepository.findAverageMetricValue(type, name, start, end);
    }

    public Double getMaxMetricValue(Metric.MetricType type, String name, LocalDateTime start, LocalDateTime end) {
        return metricRepository.findMaxMetricValue(type, name, start, end);
    }

    public Double getMinMetricValue(Metric.MetricType type, String name, LocalDateTime start, LocalDateTime end) {
        return metricRepository.findMinMetricValue(type, name, start, end);
    }

    public Metric createMetric(Metric metric) {
        return metricRepository.save(metric);
    }

    public Metric updateMetric(Metric metric) {
        return metricRepository.save(metric);
    }

    public void deleteMetric(Long id) {
        metricRepository.deleteById(id);
    }
}
