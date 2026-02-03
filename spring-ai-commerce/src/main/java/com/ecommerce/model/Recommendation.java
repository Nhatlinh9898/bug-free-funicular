package com.ecommerce.model;

import java.time.LocalDateTime;
import javax.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "recommendations")
public class Recommendation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String recommendationId;

    @Enumerated(EnumType.STRING)
    private RecommendationType type;

    @Enumerated(EnumType.STRING)
    private RecommendationPriority priority;

    @Enumerated(EnumType.STRING)
    private RecommendationStatus status;

    private String title;
    private String description;
    private String solution;
    private String affectedNode;
    private String affectedComponent;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private String completedBy;
    private String completionDetails;
    private Integer estimatedEffort;
    private Integer impactScore;

    @Enumerated(EnumType.STRING)
    public enum RecommendationType {
        NETWORK,
        BLOCKCHAIN,
        SYSTEM,
        COMPLIANCE,
        SECURITY
    }

    @Enumerated(EnumType.STRING)
    public enum RecommendationPriority {
        CRITICAL,
        HIGH,
        MEDIUM,
        LOW
    }

    @Enumerated(EnumType.STRING)
    public enum RecommendationStatus {
        PENDING,
        IN_PROGRESS,
        COMPLETED,
        DISMISSED
    }
}
