package com.ecommerce.model;

import javax.persistence.*;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "alert_history")
public class AlertHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String alertId; // UUID for alert correlation
    
    @Column(nullable = false)
    private Long ruleId;
    
    @Column(nullable = false)
    private String ruleName;
    
    @Column(nullable = false)
    private String ruleType;
    
    @Column(nullable = false)
    private String severity;
    
    @Column(nullable = false)
    private String notificationType;
    
    @Column(nullable = false)
    private String notificationTarget;
    
    @Column(nullable = false)
    private String status; // PENDING, SENT, FAILED
    
    @Column(nullable = false)
    private String details; // JSON of alert details
    
    @Column(nullable = false)
    private OffsetDateTime triggeredAt;
    
    @Column(nullable = true)
    private OffsetDateTime sentAt;
    
    @Column(nullable = true)
    private String error; // If notification failed
    
    @Column(nullable = false)
    private OffsetDateTime createdAt;
    
    @Column(nullable = false)
    private OffsetDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        alertId = UUID.randomUUID().toString();
        triggeredAt = OffsetDateTime.now();
        createdAt = OffsetDateTime.now();
        updatedAt = OffsetDateTime.now();
        status = "PENDING";
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
