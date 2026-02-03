package com.embc.aiblockchain.dto.education;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

/**
 * Data Transfer Object for group performance metrics.
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Performance metrics for a specific group of students")
public class GroupPerformanceDTO {
    
    @Schema(
        description = "Name or identifier of the group",
        example = "Female Students"
    )
    private String groupName;
    
    @Schema(
        description = "Number of students in this group",
        example = "15"
    )
    private Integer studentCount;
    
    @Schema(
        description = "Average score for this group",
        example = "78.5"
    )
    private Double averageScore;
    
    @Schema(
        description = "Median score for this group",
        example = "80.0"
    )
    private Double medianScore;
    
    @Schema(
        description = "Highest score in this group",
        example = "95.0"
    )
    private Double highestScore;
    
    @Schema(
        description = "Lowest score in this group",
        example = "55.0"
    )
    private Double lowestScore;
    
    @Schema(
        description = "Standard deviation of scores in this group",
        example = "10.5"
    )
    private Double standardDeviation;
    
    @Schema(
        description = "Number of students who passed in this group",
        example = "12"
    )
    private Integer passedCount;
    
    @Schema(
        description = "Number of students who failed in this group",
        example = "3"
    )
    private Integer failedCount;
    
    @Schema(
        description = "Pass rate percentage for this group",
        example = "80.0"
    )
    private Double passRate;
    
    @Schema(
        description = "Average time spent on the exam by this group (minutes)",
        example = "85.5"
    )
    private Double averageTimeSpent;
    
    @Schema(
        description = "Performance by question category for this group"
    )
    private Map<String, Double> categoryPerformance;
    
    @Schema(
        description = "Performance by difficulty level for this group"
    )
    private Map<String, Double> difficultyPerformance;
    
    @Schema(
        description = "Performance over time (for longitudinal analysis)"
    )
    private Map<String, Double> performanceTrend;
    
    @Schema(
        description = "Effect size compared to other groups (if applicable)",
        example = "0.45"
    )
    private Double effectSize;
    
    @Schema(
        description = "Statistical significance of differences (p-value)",
        example = "0.03"
    )
    private Double statisticalSignificance;
    
    @Schema(
        description = "Additional metadata about the group performance"
    )
    private Map<String, Object> metadata;
}
