package com.ecommerce.model;

import javax.persistence.*;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonInclude;

@Data
@Entity
@Table(name = "alert_aggregations")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AlertAggregation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String aggregationId; // UUID for aggregation group
    
    @Column(nullable = false)
    private String ruleId;
    
    @Column(nullable = false)
    private String ruleName;
    
    @Column(nullable = false)
    private String ruleType;
    
    @Column(nullable = false)
    private String aggregationField;
    
    @Column(nullable = false)
    private String fieldValue;
    
    @Column(nullable = false)
    private Integer alertCount;
    
    @Column(nullable = false)
    private String status; // ACTIVE, RESOLVED, SUPPRESSED
    
    @Column(nullable = false)
    private String severity;
    
    @Column(nullable = false)
    private String notificationType;
    
    @Column(nullable = false)
    private String notificationTarget;
    
    @Column(nullable = false)
    private OffsetDateTime firstAlertTime;
    
    @Column(nullable = false)
    private OffsetDateTime lastAlertTime;
    
    @Column(nullable = false)
    private OffsetDateTime createdAt;
    
    @Column(nullable = false)
    private OffsetDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        aggregationId = UUID.randomUUID().toString();
        alertCount = 1;
        status = "ACTIVE";
        createdAt = OffsetDateTime.now();
        updatedAt = OffsetDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
