package com.ecommerce.model;

import javax.persistence.*;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonInclude;

@Data
@Entity
@Table(name = "alert_analytics")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AlertAnalytics {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String alertId;
    
    @Column(nullable = false)
    private String category;
    
    @Column(nullable = false)
    private String severity;
    
    @Column(nullable = false)
    private String priority;
    
    @Column(nullable = false)
    private String status;
    
    @Column(nullable = false)
    private String department;
    
    @Column(nullable = false)
    private String workflow;
    
    @Column(nullable = false)
    private Long responseTime; // In milliseconds
    
    @Column(nullable = false)
    private Long resolutionTime; // In milliseconds
    
    @Column(nullable = false)
    private Integer alertCount;
    
    @Column(nullable = false)
    private Integer escalationCount;
    
    @Column(nullable = false)
    private Integer notificationCount;
    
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
        alertCount = 1;
        escalationCount = 0;
        notificationCount = 0;
        createdAt = OffsetDateTime.now();
        updatedAt = OffsetDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
