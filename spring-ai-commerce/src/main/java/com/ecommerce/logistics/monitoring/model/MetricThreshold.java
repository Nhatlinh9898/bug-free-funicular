package com.ecommerce.logistics.monitoring.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Data
@Table("metric_thresholds")
public class MetricThreshold {
    
    @Id
    private Long id;
    
    @Version
    private Long version;
    
    private String type;
    private String subtype;
    private String tag;
    private double value;
    private String unit;
    private String comparison;
    private String status;
    private Instant timestamp;
    private Instant createdAt;
    private Instant updatedAt;
    
    public enum Status {
        ACTIVE, INACTIVE, ARCHIVED
    }
    
    public enum Comparison {
        GREATER_THAN, LESS_THAN, EQUAL_TO, GREATER_THAN_EQUAL, LESS_THAN_EQUAL
    }
}
