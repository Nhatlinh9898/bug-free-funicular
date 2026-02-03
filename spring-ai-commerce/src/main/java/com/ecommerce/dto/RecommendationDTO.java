package com.ecommerce.dto;

import com.ecommerce.model.Recommendation;
import lombok.Data;

@Data
public class RecommendationDTO {
    private Long id;
    private String recommendationId;
    private String type;
    private String priority;
    private String status;
    private String title;
    private String description;
    private String solution;
    private String affectedNode;
    private String affectedComponent;
    private String createdAt;
    private String completedAt;
    private String completedBy;
    private String completionDetails;
    private Integer estimatedEffort;
    private Integer impactScore;

    public static RecommendationDTO fromEntity(Recommendation recommendation) {
        RecommendationDTO dto = new RecommendationDTO();
        dto.setId(recommendation.getId());
        dto.setRecommendationId(recommendation.getRecommendationId());
        dto.setType(recommendation.getType().name());
        dto.setPriority(recommendation.getPriority().name());
        dto.setStatus(recommendation.getStatus().name());
        dto.setTitle(recommendation.getTitle());
        dto.setDescription(recommendation.getDescription());
        dto.setSolution(recommendation.getSolution());
        dto.setAffectedNode(recommendation.getAffectedNode());
        dto.setAffectedComponent(recommendation.getAffectedComponent());
        dto.setCreatedAt(recommendation.getCreatedAt().toString());
        dto.setCompletedAt(recommendation.getCompletedAt() != null ? 
            recommendation.getCompletedAt().toString() : null);
        dto.setCompletedBy(recommendation.getCompletedBy());
        dto.setCompletionDetails(recommendation.getCompletionDetails());
        dto.setEstimatedEffort(recommendation.getEstimatedEffort());
        dto.setImpactScore(recommendation.getImpactScore());
        return dto;
    }

    public Recommendation toEntity() {
        Recommendation recommendation = new Recommendation();
        recommendation.setId(id);
        recommendation.setRecommendationId(recommendationId);
        recommendation.setType(Recommendation.RecommendationType.valueOf(type));
        recommendation.setPriority(Recommendation.RecommendationPriority.valueOf(priority));
        recommendation.setStatus(Recommendation.RecommendationStatus.valueOf(status));
        recommendation.setTitle(title);
        recommendation.setDescription(description);
        recommendation.setSolution(solution);
        recommendation.setAffectedNode(affectedNode);
        recommendation.setAffectedComponent(affectedComponent);
        recommendation.setCreatedAt(LocalDateTime.parse(createdAt));
        recommendation.setCompletedAt(completedAt != null ? 
            LocalDateTime.parse(completedAt) : null);
        recommendation.setCompletedBy(completedBy);
        recommendation.setCompletionDetails(completionDetails);
        recommendation.setEstimatedEffort(estimatedEffort);
        recommendation.setImpactScore(impactScore);
        return recommendation;
    }
}
