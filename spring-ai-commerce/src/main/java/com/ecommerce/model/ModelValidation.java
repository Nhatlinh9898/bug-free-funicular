package com.ecommerce.model;

import javax.persistence.*;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonInclude;

@Data
@Entity
@Table(name = "model_validations")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ModelValidation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String modelId;
    
    @Column(nullable = false)
    private String validationType; // CROSS_VALIDATION, BOOTSTRAP, TIME_SERIES
    
    @Column(nullable = false)
    private String validationData; // JSON validation data
    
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
    private String status; // PENDING, COMPLETED, ERROR
    
    @Column(nullable = false)
    private String validationReport; // JSON report
    
    @Column(nullable = false)
    private OffsetDateTime createdAt;
    
    @Column(nullable = false)
    private OffsetDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        status = "PENDING";
        createdAt = OffsetDateTime.now();
        updatedAt = OffsetDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
