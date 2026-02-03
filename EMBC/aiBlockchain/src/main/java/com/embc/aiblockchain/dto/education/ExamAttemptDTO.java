package com.embc.aiblockchain.dto.education;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Data Transfer Object for Exam Attempt entities.
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Represents a student's attempt at taking an exam")
public class ExamAttemptDTO extends BaseDTO {
    
    @Schema(
        description = "ID of the exam being attempted",
        example = "1",
        required = true
    )
    @NotNull(message = "Exam ID is required")
    private Long examId;
    
    @Schema(
        description = "ID of the student attempting the exam",
        example = "42",
        required = true
    )
    @NotNull(message = "Student ID is required")
    private Long studentId;
    
    @Schema(
        description = "Name of the student (read-only)",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    private String studentName;
    
    @Schema(
        description = "Student number or ID (read-only)",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    private String studentNumber;
    
    @Schema(
        description = "Start time of the attempt",
        example = "2023-06-15T09:00:00",
        type = "string",
        format = "date-time"
    )
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime startTime;
    
    @Schema(
        description = "End time of the attempt",
        example = "2023-06-15T10:30:00",
        type = "string",
        format = "date-time"
    )
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime endTime;
    
    @Schema(
        description = "Time when the attempt was submitted",
        example = "2023-06-15T10:30:00",
        type = "string",
        format = "date-time"
    )
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime submittedAt;
    
    @Schema(
        description = "Status of the attempt",
        example = "COMPLETED",
        allowableValues = {"IN_PROGRESS", "SUBMITTED", "AUTO_SUBMITTED", "GRADED", "REVIEWED"}
    )
    private String status;
    
    @Schema(
        description = "Total score achieved in the attempt",
        example = "85.5"
    )
    private Double score;
    
    @Schema(
        description = "Score as a percentage",
        example = "85.5",
        maximum = "100.0"
    )
    private Double scorePercentage;
    
    @Schema(
        description = "Whether the attempt was a pass",
        example = "true"
    )
    private Boolean passed;
    
    @Schema(
        description = "Time spent on the attempt in seconds",
        example = "5400"
    )
    private Integer timeSpentSeconds;
    
    @Schema(
        description = "IP address from which the attempt was made"
    )
    private String ipAddress;
    
    @Schema(
        description = "User agent/browser information"
    )
    private String userAgent;
    
    @Schema(
        description = "Whether the attempt was taken in a proctored environment",
        example = "false",
        defaultValue = "false"
    )
    private boolean proctored = false;
    
    @Schema(
        description = "Proctoring data (screenshots, logs, etc.)"
    )
    private String proctoringData;
    
    @Schema(
        description = "Map of question IDs to student answers"
    )
    private Map<Long, String> answers;
    
    @ArraySchema(
        arraySchema = @Schema(description = "Detailed information about each question in the attempt"),
        schema = @Schema(implementation = ExamQuestionResponseDTO.class)
    )
    private Set<ExamQuestionResponseDTO> questionResponses;
    
    @Schema(
        description = "Feedback provided by the instructor"
    )
    private String instructorFeedback;
    
    @Schema(
        description = "Whether the attempt has been reviewed by an instructor",
        example = "false",
        defaultValue = "false"
    )
    private boolean reviewed = false;
    
    @Schema(
        description = "ID of the instructor who reviewed the attempt"
    )
    private Long reviewedBy;
    
    @Schema(
        description = "Date and time when the attempt was reviewed",
        type = "string",
        format = "date-time"
    )
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime reviewedAt;
    
    @Schema(
        description = "Additional metadata about the attempt"
    )
    private Map<String, Object> metadata;
}
