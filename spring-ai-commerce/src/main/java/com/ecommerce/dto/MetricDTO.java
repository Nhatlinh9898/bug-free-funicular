package com.ecommerce.dto;

import com.ecommerce.model.Metric;
import lombok.Data;

@Data
public class MetricDTO {
    private Long id;
    private String type;
    private String nodeId;
    private String metricName;
    private Double value;
    private String unit;
    private String timestamp;
    private String details;
    private Integer confidenceScore;
    private String source;

    public static MetricDTO fromEntity(Metric metric) {
        MetricDTO dto = new MetricDTO();
        dto.setId(metric.getId());
        dto.setType(metric.getType().name());
        dto.setNodeId(metric.getNodeId());
        dto.setMetricName(metric.getMetricName());
        dto.setValue(metric.getValue());
        dto.setUnit(metric.getUnit());
        dto.setTimestamp(metric.getTimestamp().toString());
        dto.setDetails(metric.getDetails());
        dto.setConfidenceScore(metric.getConfidenceScore());
        dto.setSource(metric.getSource());
        return dto;
    }

    public Metric toEntity() {
        Metric metric = new Metric();
        metric.setId(id);
        metric.setType(Metric.MetricType.valueOf(type));
        metric.setNodeId(nodeId);
        metric.setMetricName(metricName);
        metric.setValue(value);
        metric.setUnit(unit);
        metric.setTimestamp(LocalDateTime.parse(timestamp));
        metric.setDetails(details);
        metric.setConfidenceScore(confidenceScore);
        metric.setSource(source);
        return metric;
    }
}
