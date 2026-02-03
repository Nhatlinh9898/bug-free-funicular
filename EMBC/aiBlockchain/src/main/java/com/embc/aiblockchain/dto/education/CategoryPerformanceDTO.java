package com.embc.aiblockchain.dto.education;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Data Transfer Object for category performance in exam results.
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Performance metrics for a specific question category in an exam")
public class CategoryPerformanceDTO {
    
    @Schema(
        description = "Name of the category",
        example = "Algebra"
    )
    private String categoryName;
    
    @Schema(
        description = "Number of questions in this category",
        example = "10"
    )
    private Integer questionCount;
    
    @Schema(
        description = "Total points possible in this category",
        example = "30.0"
    )
    private Double pointsPossible;
    
    @Schema(
        description = "Points earned in this category",
        example = "25.5"
    )
    private Double pointsEarned;
    
    @Schema(
        description = "Percentage score for this category",
        example = "85.0"
    )
    private Double scorePercentage;
    
    @Schema(
        description = "Number of correct answers in this category",
        example = "8"
    )
    private Integer correctCount;
    
    @Schema(
        description = "Number of incorrect answers in this category",
        example = "2"
    )
    private Integer incorrectCount;
    
    @Schema(
        description = "Number of unanswered questions in this category",
        example = "0"
    )
    private Integer unansweredCount;
    
    @Schema(
        description = "Accuracy percentage for this category",
        example = "80.0"
    )
    private Double accuracyPercentage;
    
    @Schema(
        description = "Average time spent per question in this category (seconds)",
        example = "120.5"
    )
    private Double averageTimePerQuestion;
    
    @Schema(
        description = "Class average for this category (for class results)",
        example = "72.5"
    )
    private Double classAverage;
    
    @Schema(
        description = "Percentile rank in this category (for individual results)",
        example = "88.0"
    )
    private Double percentileRank;
    
    @Schema(
        description = "Strength/weakness indicator (1-5, where 5 is strongest)",
        example = "4"
    )
    private Integer strengthLevel;
    
    @Schema(
        description = "Feedback specific to this category"
    )
    private String feedback;
    
    @Schema(
        description = "Suggested areas for improvement"
    )
    private String improvementAreas;
}
