package com.embc.aiblockchain.dto.education;

import com.embc.aiblockchain.model.education.Exam;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * Data Transfer Object for Exam entities.
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Represents an exam in the system")
public class ExamDTO extends BaseDTO {
    @Schema(description = "Unique code for the exam", example = "MATH-101-MIDTERM-2023", required = true)
    @NotBlank(message = "Exam code is required")
    @Size(max = 50, message = "Exam code must be less than 50 characters")
    private String code;
    
    @Schema(description = "Name of the exam", example = "Midterm Mathematics Exam", required = true)
    @NotBlank(message = "Exam name is required")
    private String name;
    
    @Schema(description = "Detailed description of the exam", example = "This exam covers chapters 1-5 of the textbook")
    private String description;
    
    @Schema(description = "ID of the course this exam belongs to", example = "1", required = true)
    @NotNull(message = "Course ID is required")
    private Long courseId;
    @Schema(description = "Name of the course (read-only)", accessMode = Schema.AccessMode.READ_ONLY)
    private String courseName;
    
    @Schema(description = "Code of the course (read-only)", accessMode = Schema.AccessMode.READ_ONLY)
    private String courseCode;
    
    @Schema(
        description = "Date and time when the exam starts",
        example = "2023-06-15 09:00",
        required = true,
        type = "string",
        format = "date-time"
    )
    @NotNull(message = "Start time is required")
    @FutureOrPresent(message = "Start time must be in the future or present")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime startTime;
    
    @Schema(
        description = "Date and time when the exam ends",
        example = "2023-06-15 11:00",
        required = true,
        type = "string",
        format = "date-time"
    )
    @NotNull(message = "End time is required")
    @Future(message = "End time must be in the future")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime endTime;
    
    @Schema(
        description = "Duration of the exam in minutes",
        example = "120",
        minimum = "1"
    )
    @Min(value = 1, message = "Duration must be at least 1 minute")
    private Integer durationMinutes;
    
    @Schema(
        description = "Minimum score required to pass the exam (0-100)",
        example = "60",
        minimum = "0",
        maximum = "100",
        defaultValue = "50"
    )
    @Min(value = 0, message = "Passing score must be 0 or greater")
    private Integer passingScore = 50;
    
    @Schema(
        description = "Maximum number of attempts allowed (0 for unlimited)",
        example = "3",
        minimum = "0",
        defaultValue = "1"
    )
    @Min(value = 0, message = "Max attempts must be 0 or greater")
    private Integer maxAttempts = 1;
    
    @Schema(description = "Instructions for taking the exam", example = "Answer all questions. No calculators allowed.")
    private String instructions;
    @Schema(
        description = "Current status of the exam",
        example = "PUBLISHED",
        allowableValues = {"DRAFT", "PUBLISHED", "IN_PROGRESS", "COMPLETED", "CANCELLED"}
    )
    private String status;
    
    @Schema(description = "Whether the exam is timed", defaultValue = "true")
    private boolean isTimed = true;
    
    @Schema(description = "Whether to shuffle questions for each attempt", defaultValue = "false")
    private boolean shuffleQuestions = false;
    
    @Schema(description = "Whether to show results to students after submission", defaultValue = "true")
    private boolean showResults = true;
    
    @Schema(description = "Whether to allow students to review their answers after submission", defaultValue = "true")
    private boolean allowReview = true;
    
    @Schema(description = "Whether a password is required to take the exam", defaultValue = "false")
    private boolean requirePassword = false;
    
    @Schema(description = "Password required to access the exam (only set if requirePassword is true)", writeOnly = true)
    private String password;
    
    @ArraySchema(schema = @Schema(implementation = ExamQuestionDTO.class))
    private Set<ExamQuestionDTO> questions;
    
    @ArraySchema(schema = @Schema(implementation = ExamAttemptDTO.class))
    private Set<ExamAttemptDTO> attempts;
    
    @Schema(description = "Number of questions in the exam (read-only)", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer questionCount;
    
    @Schema(description = "Number of students registered for the exam (read-only)", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer studentCount;
    
    @Schema(description = "Total number of attempts made (read-only)", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer attemptCount;
    
    @Schema(description = "Average score across all attempts (read-only)", accessMode = Schema.AccessMode.READ_ONLY)
    private Double averageScore;
    
    @ArraySchema(schema = @Schema(description = "IDs of questions included in the exam (for create/update)", type = "integer"))
    private Set<Long> questionIds;
    
    @Schema(description = "ID of the class this exam is assigned to (for create/update)", example = "1")
    private Long classId;
}
