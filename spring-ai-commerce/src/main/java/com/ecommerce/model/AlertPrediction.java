package com.ecommerce.model;

import javax.persistence.*;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonInclude;

@Data
@Entity
@Table(name = "alert_predictions")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AlertPrediction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private String description;
    
    @Column(nullable = false)
    private String modelType; // ML, RULE_BASED, HYBRID
    
    @Column(nullable = false)
    private String predictionData; // JSON data
    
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
    private Double confidenceScore;
    
    @Column(nullable = false)
    private String predictionTime; // 1h, 24h, 7d, 30d, etc.
    
    @Column(nullable = false)
    private boolean enabled;
    
    @Column(nullable = false)
    private OffsetDateTime createdAt;
    
    @Column(nullable = false)
    private OffsetDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        enabled = true;
        createdAt = OffsetDateTime.now();
        updatedAt = OffsetDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
