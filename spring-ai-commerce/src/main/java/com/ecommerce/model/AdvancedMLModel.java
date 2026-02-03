package com.ecommerce.model;

import javax.persistence.*;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonInclude;

@Data
@Entity
@Table(name = "advanced_ml_models")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AdvancedMLModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private String description;
    
    @Column(nullable = false)
    private String modelType; // LSTM, TRANSFORMER, RANDOM_FOREST, XGBOOST
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String modelConfig; // JSON configuration
    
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
    private Double accuracyScore;
    
    @Column(nullable = false)
    private Double precisionScore;
    
    @Column(nullable = false)
    private Double recallScore;
    
    @Column(nullable = false)
    private Double f1Score;
    
    @Column(nullable = false)
    private String status; // TRAINING, READY, ERROR
    
    @Column(nullable = false)
    private boolean enabled;
    
    @Column(nullable = false)
    private OffsetDateTime createdAt;
    
    @Column(nullable = false)
    private OffsetDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        status = "TRAINING";
        enabled = true;
        createdAt = OffsetDateTime.now();
        updatedAt = OffsetDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
