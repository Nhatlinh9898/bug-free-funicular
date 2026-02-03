package com.embc.aiblockchain.dto.erp.response;

import com.embc.aiblockchain.model.erp.EmployeeContract;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Employee contract response")
public class EmployeeContractResponse {
    
    @Schema(description = "Contract ID", example = "1")
    private Long id;
    
    @Schema(description = "Contract number", example = "CTR-2023-001")
    private String contractNumber;
    
    @Schema(description = "Employee ID")
    private Long employeeId;
    
    @Schema(description = "Employee name")
    private String employeeName;
    
    @Schema(description = "Employee code")
    private String employeeCode;
    
    @Schema(description = "Department ID")
    private Long departmentId;
    
    @Schema(description = "Department name")
    private String departmentName;
    
    @Schema(description = "Position ID")
    private Long positionId;
    
    @Schema(description = "Position title")
    private String positionTitle;
    
    @Schema(description = "Contract type")
    private String contractType;
    
    @Schema(description = "Display name of the contract type")
    private String contractTypeDisplayName;
    
    @Schema(description = "Start date of the contract")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;
    
    @Schema(description = "End date of the contract, if applicable")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
    
    @Schema(description = "Base salary amount")
    private BigDecimal baseSalary;
    
    @Schema(description = "Formatted salary with currency")
    private String formattedSalary;
    
    @Schema(description = "Currency code (ISO 4217)")
    private String salaryCurrency;
    
    @Schema(description = "Number of working hours per week")
    private Integer workingHoursPerWeek;
    
    @Schema(description = "Probation period in days")
    private Integer probationPeriodDays;
    
    @Schema(description = "Notice period in days")
    private Integer noticePeriodDays;
    
    @Schema(description = "Job title for this contract")
    private String jobTitle;
    
    @Schema(description = "Job level/grade")
    private String jobLevel;
    
    @Schema(description = "Detailed job description")
    private String jobDescription;
    
    @Schema(description = "Benefits and allowances")
    private String benefits;
    
    @Schema(description = "Terms and conditions of the contract")
    private String termsAndConditions;
    
    @Schema(description = "Date when the contract was signed")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate signedDate;
    
    @Schema(description = "Name of the person who signed on behalf of the company")
    private String signedBy;
    
    @Schema(description = "Title of the person who signed on behalf of the company")
    private String signedTitle;
    
    @Schema(description = "Whether this is the current active contract")
    private boolean active;
    
    @Schema(description = "Contract status (UPCOMING, ACTIVE, EXPIRED, TERMINATED)")
    private String status;
    
    @Schema(description = "Contract template ID, if any")
    private Long contractTemplateId;
    
    @Schema(description = "Contract template name, if any")
    private String contractTemplateName;
    
    @Schema(description = "Contract file URL, if any")
    private String contractFileUrl;
    
    @Schema(description = "Additional notes about the contract")
    private String notes;
    
    @Schema(description = "Reason for contract creation/update")
    private String reason;
    
    @Schema(description = "Date and time when the contract was created")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @Schema(description = "Date and time when the contract was last updated")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    
    @Schema(description = "Name of the user who created this contract")
    private String createdBy;
    
    @Schema(description = "Name of the user who last updated this contract")
    private String updatedBy;
    
    // Additional calculated fields
    @Schema(description = "Days remaining until contract end (negative if expired)")
    private Long daysRemaining;
    
    @Schema(description = "Whether the contract is in probation period")
    private Boolean inProbationPeriod;
    
    @Schema(description = "Days remaining in probation period")
    private Long probationDaysRemaining;
    
    @Schema(description = "Contract duration in months")
    private Integer durationMonths;
    
    @Schema(description = "Contract duration in years")
    private Double durationYears;
    
    @Schema(description = "Formatted contract duration")
    private String formattedDuration;
}
