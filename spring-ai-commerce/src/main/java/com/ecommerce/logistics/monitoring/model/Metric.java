package com.ecommerce.logistics.monitoring.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.Map;

@Data
@Table("metrics")
public class Metric {
    
    @Id
    private Long id;
    
    @Version
    private Long version;
    
    private String type;
    private String subtype;
    private String source;
    private String tag;
    private double value;
    private String unit;
    private String status;
    private Map<String, Object> metadata;
    private Instant timestamp;
    private Instant createdAt;
    private Instant updatedAt;
    
    public enum Status {
        ACTIVE, INACTIVE, ARCHIVED, ERROR
    }
    
    public enum Type {
        DELIVERY, ROUTE, DEMAND, PERFORMANCE, SECURITY, MAINTENANCE, CUSTOM
    }
    
    public enum Subtype {
        SUCCESS_RATE, DELAY, BATTERY, OPTIMIZATION, TRAFFIC, INVENTORY, CPU, MEMORY, DISK, AUTHENTICATION, MAINTENANCE_WINDOW
    }
}
