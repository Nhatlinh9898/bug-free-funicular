package com.ecommerce.model;

import java.time.LocalDateTime;
import javax.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "metrics")
public class Metric {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private MetricType type;

    private String nodeId;
    private String metricName;
    private Double value;
    private String unit;
    private LocalDateTime timestamp;
    private String details;
    private Integer confidenceScore;
    private String source;

    @Enumerated(EnumType.STRING)
    public enum MetricType {
        NETWORK,
        BLOCKCHAIN,
        SYSTEM,
        COMPLIANCE,
        SECURITY
    }
}
