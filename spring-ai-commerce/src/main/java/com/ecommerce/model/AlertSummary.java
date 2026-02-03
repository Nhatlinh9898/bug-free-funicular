package com.ecommerce.model;

import javax.persistence.*;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonInclude;

@Data
@Entity
@Table(name = "alert_summaries")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AlertSummary {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String summaryId; // UUID for summary group
    
    @Column(nullable = false)
    private String title;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;
    
    @Column(nullable = false)
    private String severity;
    
    @Column(nullable = false)
    private String priority; // LOW, MEDIUM, HIGH, CRITICAL
    
    @Column(nullable = false)
    private Integer alertCount;
    
    @Column(nullable = false)
    private String status; // OPEN, IN_PROGRESS, RESOLVED
    
    @Column(nullable = false)
    private String assignedTo; // User ID of assignee
    
    @Column(nullable = false)
    private String department;
    
    @Column(nullable = false)
    private String category; // SECURITY, COMPLIANCE, PERFORMANCE, etc.
    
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
        summaryId = UUID.randomUUID().toString();
        alertCount = 1;
        status = "OPEN";
        createdAt = OffsetDateTime.now();
        updatedAt = OffsetDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
