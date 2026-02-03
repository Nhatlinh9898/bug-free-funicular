package com.embc.aiblockchain.dto.education;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Data Transfer Object for individual question results in an exam.
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Detailed results for a single question in an exam")
public class QuestionResultDTO extends BaseDTO {
    
    @Schema(
        description = "ID of the question",
        example = "1",
        required = true
    )
    private Long questionId;
    
    @Schema(
        description = "The question text (read-only)",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    private String questionText;
    
    @Schema(
        description = "Type of the question",
        example = "MULTIPLE_CHOICE",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    private String questionType;
    
    @Schema(
        description = "Order/position of the question in the exam",
        example = "1"
    )
    private Integer questionOrder;
    
    @Schema(
        description = "Points possible for this question",
        example = "5.0"
    )
    private Double pointsPossible;
    
    @Schema(
        description = "Points awarded for this question",
        example = "4.0"
    )
    private Double pointsAwarded;
    
    @Schema(
        description = "The correct answer(s) to the question",
        example = "[\"Paris\"]"
    )
    private List<String> correctAnswers;
    
    @Schema(
        description = "The student's answer(s) to the question",
        example = "[\"Paris\"]"
    )
    private List<String> studentAnswers;
    
    @Schema(
        description = "Detailed response data (for complex questions)"
    )
    private Map<String, Object> detailedResponse;
    
    @Schema(
        description = "Whether the answer was correct",
        example = "true"
    )
    private Boolean isCorrect;
    
    @Schema(
        description = "Feedback for the student's answer"
    )
    private String feedback;
    
    @Schema(
        description = "Whether the question was flagged for review by the student",
        example = "false"
    )
    private boolean flagged;
    
    @Schema(
        description = "Time spent on this question in seconds",
        example = "120"
    )
    private Integer timeSpentSeconds;
    
    @Schema(
        description = "Formatted time spent (e.g., '2:00' for 2 minutes)",
        example = "2:00"
    )
    private String formattedTimeSpent;
    
    @Schema(
        description = "Whether the question was answered",
        example = "true"
    )
    private boolean answered;
    
    @Schema(
        description = "Category of the question",
        example = "Algebra"
    )
    private String category;
    
    @Schema(
        description = "Difficulty level of the question",
        example = "MEDIUM",
        allowableValues = {"EASY", "MEDIUM", "HARD"}
    )
    private String difficulty;
    
    @Schema(
        description = "Keywords or tags for the question",
        example = "capital, France, Europe"
    )
    private String keywords;
    
    @Schema(
        description = "Whether this question was automatically graded",
        example = "true"
    )
    private boolean autoGraded = true;
    
    @Schema(
        description = "Explanation of the correct answer"
    )
    private String explanation;
    
    @Schema(
        description = "Rubric assessments for this question (if applicable)"
    )
    private List<RubricAssessmentDTO> rubricAssessments;
    
    @Schema(
        description = "Class statistics for this question (for instructors)",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    private QuestionStatisticsDTO questionStatistics;
    
    @Schema(
        description = "Additional metadata about the question result"
    )
    private Map<String, Object> metadata;
}
