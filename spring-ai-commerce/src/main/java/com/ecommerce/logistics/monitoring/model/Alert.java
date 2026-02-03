package com.ecommerce.logistics.monitoring.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.Map;

@Data
@Table("alerts")
public class Alert {
    
    @Id
    private Long id;
    
    @Version
    private Long version;
    
    private String type;
    private String subtype;
    private String source;
    private String tag;
    private String description;
    private String severity;
    private String status;
    private boolean acknowledged;
    private Map<String, Object> metadata;
    private Instant timestamp;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant acknowledgedAt;
    private String acknowledgedBy;
    
    public enum Severity {
        INFO, WARNING, CRITICAL, ERROR
    }
    
    public enum Status {
        ACTIVE, ACKNOWLEDGED, RESOLVED, IGNORED
    }
    
    public enum Type {
        DELIVERY, ROUTE, DEMAND, PERFORMANCE, SECURITY, MAINTENANCE, CUSTOM
    }
    
    public enum Subtype {
        DELAY, BATTERY, OPTIMIZATION, TRAFFIC, INVENTORY, CPU, MEMORY, DISK, AUTHENTICATION, MAINTENANCE_WINDOW
    }
}
