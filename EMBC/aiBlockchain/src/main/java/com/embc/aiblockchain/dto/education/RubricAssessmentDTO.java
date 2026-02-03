package com.embc.aiblockchain.dto.education;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Rubric Assessments.
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Represents an assessment of a response using a rubric criterion")
public class RubricAssessmentDTO extends BaseDTO {
    
    @Schema(
        description = "ID of the rubric criterion being assessed",
        example = "1",
        required = true
    )
    @NotNull(message = "Criterion ID is required")
    private Long criterionId;
    
    @Schema(
        description = "Description of the criterion (read-only)",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    private String criterionDescription;
    
    @Schema(
        description = "ID of the selected rating level",
        example = "3",
        required = true
    )
    @NotNull(message = "Rating ID is required")
    private Long ratingId;
    
    @Schema(
        description = "Points for the selected rating level (read-only)",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    private Double points;
    
    @Schema(
        description = "Description of the selected rating level (read-only)",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    private String ratingDescription;
    
    @Schema(
        description = "Comments about this specific criterion assessment"
    )
    private String comments;
    
    @Schema(
        description = "Whether this assessment is part of the final grade",
        example = "true",
        defaultValue = "true"
    )
    private boolean countsTowardScore = true;
    
    @Schema(
        description = "ID of the user who created this assessment"
    )
    private Long createdBy;
    
    @Schema(
        description = "Timestamp when this assessment was created",
        type = "string",
        format = "date-time"
    )
    private LocalDateTime createdAt;
    
    @Schema(
        description = "ID of the user who last updated this assessment"
    )
    private Long updatedBy;
    
    @Schema(
        description = "Timestamp when this assessment was last updated",
        type = "string",
        format = "date-time"
    )
    private LocalDateTime updatedAt;
}
