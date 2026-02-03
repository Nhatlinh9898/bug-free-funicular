package com.ecommerce.service.interface;

import com.ecommerce.dto.MetricDTO;
import com.ecommerce.model.Metric;
import java.time.LocalDateTime;
import java.util.List;

public interface MetricServiceInterface {
    List<Metric> getAllMetrics();
    List<Metric> getMetricsByNode(String nodeId);
    List<Metric> getMetricsByType(Metric.MetricType type);
    List<Metric> getMetricsByName(String name);
    List<Metric> getMetricsByTimeRange(LocalDateTime start, LocalDateTime end);
    List<Metric> getNodeMetricsByTimeRange(String nodeId, LocalDateTime start, LocalDateTime end);
    List<Metric> getTypeMetricsByTimeRange(Metric.MetricType type, LocalDateTime start, LocalDateTime end);
    Double getAverageMetricValue(Metric.MetricType type, String name, LocalDateTime start, LocalDateTime end);
    Double getMaxMetricValue(Metric.MetricType type, String name, LocalDateTime start, LocalDateTime end);
    Double getMinMetricValue(Metric.MetricType type, String name, LocalDateTime start, LocalDateTime end);
    Metric createMetric(Metric metric);
    Metric updateMetric(Metric metric);
    void deleteMetric(Long id);
    
    // DTO-specific methods
    List<MetricDTO> getAllMetricsDTO();
    List<MetricDTO> getMetricsDTOByNode(String nodeId);
    List<MetricDTO> getMetricsDTOByType(String type);
    List<MetricDTO> getMetricsDTOByName(String name);
    List<MetricDTO> getMetricsDTOByTimeRange(String start, String end);
    List<MetricDTO> getNodeMetricsDTOByTimeRange(String nodeId, String start, String end);
    List<MetricDTO> getTypeMetricsDTOByTimeRange(String type, String start, String end);
    Double getAverageMetricValueDTO(String type, String name, String start, String end);
    Double getMaxMetricValueDTO(String type, String name, String start, String end);
    Double getMinMetricValueDTO(String type, String name, String start, String end);
    MetricDTO createMetricDTO(MetricDTO metricDTO);
    MetricDTO updateMetricDTO(MetricDTO metricDTO);
}
