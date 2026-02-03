package com.ecommerce.logistics.monitoring.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@Table("alert_rules")
public class AlertRule {
    
    @Id
    private Long id;
    
    @Version
    private Long version;
    
    private String name;
    private String description;
    private String type;
    private String subtype;
    private String tag;
    private double threshold;
    private String unit;
    private String comparison;
    private int duration;
    private String status;
    private List<String> notificationChannels;
    private Map<String, Object> metadata;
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
