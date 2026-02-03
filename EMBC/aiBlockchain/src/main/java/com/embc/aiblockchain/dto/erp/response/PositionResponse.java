package com.embc.aiblockchain.dto.erp.response;

import com.embc.aiblockchain.model.erp.Position;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Position response")
public class PositionResponse {
    
    @Schema(description = "Position ID", example = "1")
    private Long id;
    
    @Schema(description = "Position code", example = "DEV")
    private String code;
    
    @Schema(description = "Position title", example = "Senior Software Engineer")
    private String title;
    
    @Schema(description = "Position description", example = "Responsible for developing and maintaining software applications")
    private String description;
    
    @Schema(description = "Department ID this position belongs to", example = "1")
    private Long departmentId;
    
    @Schema(description = "Department name", example = "Information Technology")
    private String departmentName;
    
    @Schema(description = "Department code", example = "IT")
    private String departmentCode;
    
    @Schema(description = "ID of the position this position reports to, if any", example = "2")
    private Long reportsToPositionId;
    
    @Schema(description = "Title of the position this position reports to, if any", example = "Development Manager")
    private String reportsToPositionTitle;
    
    @Schema(description = "Minimum salary for this position", example = "2000.00")
    private BigDecimal minSalary;
    
    @Schema(description = "Maximum salary for this position", example = "5000.00")
    private BigDecimal maxSalary;
    
    @Schema(description = "Position level", example = "SENIOR")
    private String level;
    
    @Schema(description = "Display name of the position level", example = "Senior")
    private String levelDisplayName;
    
    @Schema(description = "Whether the position is active", example = "true")
    private boolean active;
    
    @Schema(description = "Number of employees in this position")
    private Integer employeeCount;
    
    @Schema(description = "Number of direct reports")
    private Integer directReportCount;
    
    @Schema(description = "Job requirements", example = "Bachelor's degree in Computer Science or related field")
    private String requirements;
    
    @Schema(description = "Key responsibilities", example = "Develop and maintain software applications")
    private String responsibilities;
    
    @Schema(description = "Skills and qualifications", example = "Java, Spring Boot, SQL")
    private String skills;
    
    @Schema(description = "Date and time when the position was created")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @Schema(description = "Date and time when the position was last updated")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    
    @Schema(description = "Name of the user who created this position")
    private String createdBy;
    
    @Schema(description = "Name of the user who last updated this position")
    private String updatedBy;
}
