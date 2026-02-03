package com.embc.aiblockchain.dto.education;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Data Transfer Object for tracking student responses to individual exam questions.
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Detailed response to a single question in an exam attempt")
public class ExamQuestionResponseDTO extends BaseDTO {
    
    @Schema(
        description = "ID of the exam attempt this response belongs to",
        example = "1",
        required = true,
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @NotNull(message = "Exam attempt ID is required")
    private Long examAttemptId;
    
    @Schema(
        description = "ID of the question being answered",
        example = "1",
        required = true
    )
    @NotNull(message = "Question ID is required")
    private Long questionId;
    
    @Schema(
        description = "The question text (read-only)",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    private String questionText;
    
    @Schema(
        description = "Type of the question (read-only)",
        accessMode = Schema.AccessMode.READ_ONLY,
        example = "MULTIPLE_CHOICE"
    )
    private String questionType;
    
    @Schema(
        description = "Maximum points possible for this question",
        example = "10.0"
    )
    private Double pointsPossible;
    
    @Schema(
        description = "Points awarded for this response",
        example = "8.5"
    )
    private Double pointsAwarded;
    
    @Schema(
        description = "The student's answer(s) to the question",
        example = "[\"Paris\"]"
    )
    private List<String> response;
    
    @Schema(
        description = "Map of question part IDs to responses (for complex questions)"
    )
    private Map<String, String> detailedResponse;
    
    @Schema(
        description = "Whether the response was correct",
        example = "true"
    )
    private Boolean isCorrect;
    
    @Schema(
        description = "Feedback for the student's response"
    )
    private String feedback;
    
    @Schema(
        description = "Whether the question was flagged for review by the student",
        example = "false"
    )
    private boolean flagged = false;
    
    @Schema(
        description = "Time spent on this question in seconds",
        example = "120"
    )
    private Integer timeSpentSeconds;
    
    @Schema(
        description = "Order of this question in the exam (read-only)",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    private Integer questionOrder;
    
    @Schema(
        description = "Whether the question was answered",
        example = "true"
    )
    private boolean answered = false;
    
    @Schema(
        description = "Timestamp when the question was first viewed",
        type = "string",
        format = "date-time"
    )
    private LocalDateTime viewedAt;
    
    @Schema(
        description = "Timestamp when the question was last answered/updated",
        type = "string",
        format = "date-time"
    )
    private LocalDateTime answeredAt;
    
    @Schema(
        description = "Whether the question was automatically graded",
        example = "true"
    )
    private boolean autoGraded = true;
    
    @Schema(
        description = "ID of the instructor who manually graded this response"
    )
    private Long gradedBy;
    
    @Schema(
        description = "Timestamp when the response was graded",
        type = "string",
        format = "date-time"
    )
    private LocalDateTime gradedAt;
    
    @Schema(
        description = "Additional metadata about the response"
    )
    private Map<String, Object> metadata;
    
    @ArraySchema(
        arraySchema = @Schema(description = "Rubric items applied to this response"),
        schema = @Schema(implementation = RubricAssessmentDTO.class)
    )
    private List<RubricAssessmentDTO> rubricAssessments;
}
