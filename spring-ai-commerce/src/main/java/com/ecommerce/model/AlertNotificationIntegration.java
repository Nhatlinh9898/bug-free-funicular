package com.ecommerce.model;

import javax.persistence.*;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonInclude;

@Data
@Entity
@Table(name = "alert_notification_integrations")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AlertNotificationIntegration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private String type; // EMAIL, SMS, SLACK, WEBHOOK, PUSH, IN_APP
    
    @Column(nullable = false)
    private String provider; // SENDGRID, TWILIO, SLACK, CUSTOM
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String configuration; // JSON configuration
    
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
    private String status; // ACTIVE, INACTIVE, ERROR
    
    @Column(nullable = false)
    private String lastTestStatus; // SUCCESS, FAILURE
    
    @Column(nullable = false)
    private OffsetDateTime lastTestTime;
    
    @Column(nullable = false)
    private OffsetDateTime createdAt;
    
    @Column(nullable = false)
    private OffsetDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        status = "ACTIVE";
        lastTestStatus = "SUCCESS";
        lastTestTime = OffsetDateTime.now().minusDays(1);
        createdAt = OffsetDateTime.now();
        updatedAt = OffsetDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
