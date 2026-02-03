package com.embc.aiblockchain.dto.education;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * Data Transfer Object for Exam Question entities.
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Represents a question in an exam")
public class ExamQuestionDTO extends BaseDTO {
    
    @Schema(
        description = "The exam ID this question belongs to",
        example = "1",
        required = true
    )
    @NotNull(message = "Exam ID is required")
    private Long examId;
    
    @Schema(
        description = "The question text in Markdown format",
        example = "What is the capital of France?",
        required = true
    )
    @NotBlank(message = "Question text is required")
    private String questionText;
    
    @Schema(
        description = "Type of the question",
        example = "MULTIPLE_CHOICE",
        allowableValues = {
            "MULTIPLE_CHOICE", "TRUE_FALSE", "SHORT_ANSWER", 
            "ESSAY", "MATCHING", "FILL_IN_THE_BLANK", "RATING_SCALE"
        },
        required = true
    )
    @NotBlank(message = "Question type is required")
    private String questionType;
    
    @Schema(
        description = "Maximum points possible for this question",
        example = "10.0",
        minimum = "0.1",
        defaultValue = "1.0"
    )
    private Double points = 1.0;
    
    @Schema(
        description = "Order of the question in the exam",
        example = "1",
        minimum = "1"
    )
    private Integer questionOrder = 1;
    
    @Schema(
        description = "Whether this question is required to be answered",
        example = "true",
        defaultValue = "true"
    )
    private boolean required = true;
    
    @Schema(
        description = "Additional options specific to the question type"
    )
    private Map<String, Object> options;
    
    @ArraySchema(
        arraySchema = @Schema(description = "List of possible answers/choices for the question"),
        schema = @Schema(implementation = ExamAnswerOptionDTO.class)
    )
    private List<ExamAnswerOptionDTO> answerOptions;
    
    @Schema(
        description = "The correct answer(s) for the question"
    )
    private Object correctAnswer;
    
    @Schema(
        description = "Explanation of the correct answer",
        example = "Paris is the capital and most populous city of France."
    )
    private String explanation;
    
    @Schema(
        description = "Category or topic of the question",
        example = "Geography"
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
        description = "Whether the question has been verified by an admin",
        example = "false",
        defaultValue = "false"
    )
    private boolean verified = false;
    
    @Schema(
        description = "ID of the user who created this question",
        example = "1",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    private Long createdBy;
    
    @Schema(
        description = "Usage count - how many times this question has been used in exams",
        example = "5",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    private Integer usageCount = 0;
    
    @Schema(
        description = "Average score percentage for this question across all attempts",
        example = "75.5",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    private Double averageScore;
    
    @Schema(
        description = "ID of the original question if this is a copy (for question banks)",
        example = "42"
    )
    private Long originalQuestionId;
    
    @Schema(
        description = "Version number of the question (for versioning)",
        example = "2",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    private Integer version = 1;
}
