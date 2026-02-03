package com.ecommerce.model;

import javax.persistence.*;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonInclude;

@Data
@Entity
@Table(name = "alert_schedules")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AlertSchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private String description;
    
    @Column(nullable = false)
    private String type; // DAILY, WEEKLY, MONTHLY, CUSTOM
    
    @Column(nullable = false)
    private String schedule; // CRON expression or custom schedule
    
    @Column(nullable = false)
    private String category; // SECURITY, COMPLIANCE, PERFORMANCE, etc.
    
    @Column(nullable = false)
    private String severity; // LOW, MEDIUM, HIGH, CRITICAL
    
    @Column(nullable = true)
    private String department; // Optional department filter
    
    @Column(nullable = true)
    private String role; // Optional role filter
    
    @Column(nullable = true)
    private String actionType; // Optional action type filter
    
    @Column(nullable = false)
    private String notificationType; // EMAIL, SMS, SLACK, WEBHOOK
    
    @Column(nullable = false)
    private String notificationTarget;
    
    @Column(nullable = false)
    private String reportType; // PDF, HTML, CSV, JSON
    
    @Column(nullable = false)
    private String storagePath; // Path to store generated reports
    
    @Column(nullable = false)
    private String status; // ACTIVE, INACTIVE, ERROR
    
    @Column(nullable = false)
    private OffsetDateTime lastRunTime;
    
    @Column(nullable = false)
    private OffsetDateTime nextRunTime;
    
    @Column(nullable = false)
    private OffsetDateTime createdAt;
    
    @Column(nullable = false)
    private OffsetDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        status = "ACTIVE";
        lastRunTime = OffsetDateTime.now().minusDays(1);
        nextRunTime = calculateNextRunTime();
        createdAt = OffsetDateTime.now();
        updatedAt = OffsetDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
    
    private OffsetDateTime calculateNextRunTime() {
        // Implement schedule calculation
        return OffsetDateTime.now().plusDays(1);
    }
}
