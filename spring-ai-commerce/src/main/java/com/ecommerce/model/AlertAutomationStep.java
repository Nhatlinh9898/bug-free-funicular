package com.ecommerce.model;

import javax.persistence.*;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonInclude;

@Data
@Entity
@Table(name = "alert_automation_steps")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AlertAutomationStep {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String automationId;
    
    @Column(nullable = false)
    private Integer stepNumber;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private String description;
    
    @Column(nullable = false)
    private String type; // BLOCK, ISOLATE, MONITOR, ANALYZE, REPORT, CUSTOM
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String action; // JSON action definition
    
    @Column(nullable = false)
    private String condition; // JSON condition
    
    @Column(nullable = false)
    private Integer timeout; // Minutes
    
    @Column(nullable = false)
    private String status; // PENDING, IN_PROGRESS, COMPLETED, FAILED, SKIPPED
    
    @Column(nullable = true)
    private String department; // Optional department filter
    
    @Column(nullable = true)
    private String role; // Optional role filter
    
    @Column(nullable = true)
    private String actionType; // Optional action type filter
    
    @Column(nullable = false)
    private String executionLog; // JSON log of execution
    
    @Column(nullable = false)
    private OffsetDateTime createdAt;
    
    @Column(nullable = false)
    private OffsetDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        status = "PENDING";
        executionLog = "[]";
        createdAt = OffsetDateTime.now();
        updatedAt = OffsetDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
