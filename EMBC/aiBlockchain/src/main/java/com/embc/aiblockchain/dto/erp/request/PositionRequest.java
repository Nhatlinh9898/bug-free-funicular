package com.embc.aiblockchain.dto.erp.request;

import com.embc.aiblockchain.model.erp.Position;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "Position creation/update request")
public class PositionRequest {
    
    @NotBlank(message = "Position code is required")
    @Size(max = 20, message = "Position code must not exceed 20 characters")
    @Schema(description = "Unique position code", example = "DEV")
    private String code;
    
    @NotBlank(message = "Position title is required")
    @Size(max = 100, message = "Position title must not exceed 100 characters")
    @Schema(description = "Position title", example = "Senior Software Engineer")
    private String title;
    
    @Schema(description = "Position description", example = "Responsible for developing and maintaining software applications")
    private String description;
    
    @NotNull(message = "Department ID is required")
    @Schema(description = "ID of the department this position belongs to", example = "1")
    private Long departmentId;
    
    @Schema(description = "ID of the position this position reports to, if any", example = "2")
    private Long reportsToPositionId;
    
    @Schema(description = "Minimum salary for this position", example = "2000.00")
    @PositiveOrZero(message = "Minimum salary must be positive or zero")
    private BigDecimal minSalary;
    
    @Schema(description = "Maximum salary for this position", example = "5000.00")
    @PositiveOrZero(message = "Maximum salary must be positive or zero")
    private BigDecimal maxSalary;
    
    @Schema(description = "Position level", example = "SENIOR")
    private Position.PositionLevel level;
    
    @Schema(description = "Whether the position is active", example = "true")
    private boolean active = true;
    
    @Schema(description = "Job requirements", example = "Bachelor's degree in Computer Science or related field")
    private String requirements;
    
    @Schema(description = "Key responsibilities", example = "Develop and maintain software applications")
    private String responsibilities;
    
    @Schema(description = "Skills and qualifications", example = "Java, Spring Boot, SQL")
    private String skills;
    
    @Schema(description = "Career path for this position")
    private String careerPath;
    
    @Schema(description = "Key performance indicators for this position")
    private String keyPerformanceIndicators;
    
    @Schema(description = "Required experience in years", example = "5")
    private Integer requiredExperienceYears;
    
    @Schema(description = "Required education level", example = "BACHELORS")
    private String requiredEducationLevel;
}
