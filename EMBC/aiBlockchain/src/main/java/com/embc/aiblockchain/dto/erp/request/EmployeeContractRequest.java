package com.embc.aiblockchain.dto.erp.request;

import com.embc.aiblockchain.model.erp.EmployeeContract;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "Employee contract creation/update request")
public class EmployeeContractRequest {
    
    @NotBlank(message = "Contract number is required")
    @Size(max = 50, message = "Contract number must not exceed 50 characters")
    @Schema(description = "Unique contract number", example = "CTR-2023-001")
    private String contractNumber;
    
    @NotNull(message = "Employee ID is required")
    @Schema(description = "ID of the employee this contract belongs to", example = "1")
    private Long employeeId;
    
    @NotNull(message = "Contract type is required")
    @Schema(description = "Type of the contract", example = "FULL_TIME")
    private EmployeeContract.ContractType contractType;
    
    @NotNull(message = "Start date is required")
    @Schema(description = "Start date of the contract", example = "2023-01-01")
    private LocalDate startDate;
    
    @Schema(description = "End date of the contract, if applicable", example = "2023-12-31")
    private LocalDate endDate;
    
    @NotNull(message = "Base salary is required")
    @Positive(message = "Base salary must be positive")
    @Schema(description = "Base salary amount", example = "2000.00")
    private BigDecimal baseSalary;
    
    @NotBlank(message = "Salary currency is required")
    @Size(min = 3, max = 3, message = "Currency code must be 3 characters")
    @Schema(description = "Currency code (ISO 4217)", example = "VND")
    private String salaryCurrency = "VND";
    
    @PositiveOrZero(message = "Working hours per week must be positive or zero")
    @Schema(description = "Number of working hours per week", example = "40")
    private Integer workingHoursPerWeek = 40;
    
    @PositiveOrZero(message = "Probation period must be positive or zero")
    @Schema(description = "Probation period in days", example = "60")
    private Integer probationPeriodDays = 60;
    
    @PositiveOrZero(message = "Notice period must be positive or zero")
    @Schema(description = "Notice period in days", example = "30")
    private Integer noticePeriodDays = 30;
    
    @Size(max = 100, message = "Job title must not exceed 100 characters")
    @Schema(description = "Job title for this contract", example = "Senior Software Engineer")
    private String jobTitle;
    
    @Schema(description = "Detailed job description")
    private String jobDescription;
    
    @Schema(description = "Benefits and allowances")
    private String benefits;
    
    @Schema(description = "Terms and conditions of the contract")
    private String termsAndConditions;
    
    @Schema(description = "Date when the contract was signed", example = "2022-12-15")
    private LocalDate signedDate;
    
    @Size(max = 100, message = "Signatory name must not exceed 100 characters")
    @Schema(description = "Name of the person who signed on behalf of the company", example = "John Smith")
    private String signedBy;
    
    @Size(max = 100, message = "Signatory title must not exceed 100 characters")
    @Schema(description = "Title of the person who signed on behalf of the company", example = "HR Manager")
    private String signedTitle;
    
    @Schema(description = "Whether this is the current active contract", example = "true")
    private boolean active = true;
    
    @Schema(description = "Contract template ID, if any")
    private Long contractTemplateId;
    
    @Schema(description = "Contract file URL, if any")
    private String contractFileUrl;
    
    @Schema(description = "Additional notes about the contract")
    private String notes;
    
    @Schema(description = "Reason for contract creation/update")
    private String reason;
}
