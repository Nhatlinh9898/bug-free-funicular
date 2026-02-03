package com.embc.aiblockchain.dto.education;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Data Transfer Object for question statistics in exam results.
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Statistical data for a specific question across all attempts")
public class QuestionStatisticsDTO {
    
    @Schema(
        description = "Number of students who answered this question correctly",
        example = "15"
    )
    private Integer correctCount;
    
    @Schema(
        description = "Number of students who answered this question incorrectly",
        example = "5"
    )
    private Integer incorrectCount;
    
    @Schema(
        description = "Number of students who didn't answer this question",
        example = "2"
    )
    private Integer unansweredCount;
    
    @Schema(
        description = "Percentage of students who answered this question correctly",
        example = "68.2"
    )
    private Double correctPercentage;
    
    @Schema(
        description = "Average score for this question (points)",
        example = "3.8"
    )
    private Double averageScore;
    
    @Schema(
        description = "Standard deviation of scores for this question",
        example = "1.2"
    )
    private Double standardDeviation;
    
    @Schema(
        description = "Discrimination index (item discrimination)",
        example = "0.45"
    )
    private Double discriminationIndex;
    
    @Schema(
        description = "Point-biserial correlation coefficient",
        example = "0.38"
    )
    private Double pointBiserial;
    
    @Schema(
        description = "Difficulty index (p-value, 0-1)",
        example = "0.68"
    )
    private Double difficultyIndex;
    
    @Schema(
        description = "Average time spent on this question (seconds)",
        example = "45.5"
    )
    private Double averageTimeSpent;
    
    @Schema(
        description = "Distribution of selected answers (for multiple choice)"
    )
    private Map<String, Integer> answerDistribution;
    
    @Schema(
        description = "Percentage distribution of selected answers"
    )
    private Map<String, Double> answerPercentageDistribution;
    
    @ArraySchema(
        arraySchema = @Schema(description = "Common incorrect answers and their frequencies"),
        schema = @Schema(implementation = CommonMistakeDTO.class)
    )
    private List<CommonMistakeDTO> commonMistakes;
    
    @Schema(
        description = "Number of students who changed their answer",
        example = "3"
    )
    private Integer answerChangesCount;
    
    @Schema(
        description = "Correlation with total score",
        example = "0.65"
    )
    private Double correlationWithTotal;
    
    @Schema(
        description = "Item reliability coefficient",
        example = "0.78"
    )
    private Double reliabilityCoefficient;
    
    @Schema(
        description = "Whether this question should be reviewed by an instructor",
        example = "false"
    )
    private boolean needsReview = false;
    
    @Schema(
        description = "Reason why this question might need review"
    )
    private String reviewReason;
    
    @Schema(
        description = "Performance by student group (e.g., by gender, ability level)"
    )
    private Map<String, GroupPerformanceDTO> groupPerformance;
    
    @Schema(
        description = "Additional metadata about the question statistics"
    )
    private Map<String, Object> metadata;
}
