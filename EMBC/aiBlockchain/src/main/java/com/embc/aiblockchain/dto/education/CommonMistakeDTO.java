package com.embc.aiblockchain.dto.education;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Data Transfer Object representing a common mistake made by students.
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Represents a common mistake made by students on a question")
public class CommonMistakeDTO {
    
    @Schema(
        description = "The incorrect answer or pattern identified as a common mistake",
        example = "London"
    )
    private String incorrectAnswer;
    
    @Schema(
        description = "Number of students who made this mistake",
        example = "8"
    )
    private Integer frequency;
    
    @Schema(
        description = "Percentage of students who made this mistake",
        example = "36.4"
    )
    private Double percentage;
    
    @Schema(
        description = "Description of why this is a common mistake"
    )
    private String description;
    
    @Schema(
        description = "Suggested remediation or explanation to help students understand the mistake"
    )
    private String remediation;
    
    @Schema(
        description = "Whether this mistake indicates a conceptual misunderstanding",
        example = "true"
    )
    private boolean conceptualError = false;
    
    @Schema(
        description = "Whether this mistake is a simple calculation error",
        example = "false"
    )
    private boolean calculationError = false;
    
    @Schema(
        description = "Whether this mistake is due to misreading the question",
        example = "false"
    )
    private boolean readingError = false;
    
    @Schema(
        description = "Whether this mistake is due to a procedural error",
        example = "false"
    )
    private boolean proceduralError = false;
    
    @Schema(
        description = "List of student IDs who made this mistake (for instructor reference)"
    )
    private java.util.Set<Long> studentIds;
}
