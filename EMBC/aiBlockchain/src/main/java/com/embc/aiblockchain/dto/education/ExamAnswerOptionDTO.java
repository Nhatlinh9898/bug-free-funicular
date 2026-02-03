package com.embc.aiblockchain.dto.education;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * Data Transfer Object for Exam Answer Options.
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Represents an answer option for an exam question")
public class ExamAnswerOptionDTO extends BaseDTO {
    
    @Schema(
        description = "The display text of the answer option",
        example = "Paris",
        required = true
    )
    @NotBlank(message = "Option text is required")
    private String optionText;
    
    @Schema(
        description = "Whether this option is the correct answer",
        example = "true",
        defaultValue = "false"
    )
    private boolean isCorrect = false;
    
    @Schema(
        description = "Order of this option in the list of options",
        example = "1",
        minimum = "1"
    )
    private Integer optionOrder = 1;
    
    @Schema(
        description = "Feedback to show when this option is selected",
        example = "Correct! Paris is the capital of France."
    )
    private String feedback;
    
    @Schema(
        description = "Matching value for matching type questions"
    )
    private String matchValue;
    
    @Schema(
        description = "Whether this option should be pre-selected",
        example = "false",
        defaultValue = "false"
    )
    private boolean selected = false;
    
    @Schema(
        description = "Whether this option should be visible to students",
        example = "true",
        defaultValue = "true"
    )
    private boolean visible = true;
}
