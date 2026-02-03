package com.embc.aiblockchain.dto.erp.request;

import com.embc.aiblockchain.model.erp.EmployeeSalary;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "Employee salary creation/update request")
public class EmployeeSalaryRequest {
    
    @NotBlank(message = "Salary code is required")
    @Size(max = 50, message = "Salary code must not exceed 50 characters")
    @Schema(description = "Unique salary code", example = "SAL-2023-001")
    private String salaryCode;
    
    @NotNull(message = "Employee ID is required")
    @Schema(description = "ID of the employee this salary belongs to", example = "1")
    private Long employeeId;
    
    @NotNull(message = "Effective date is required")
    @Schema(description = "Date when this salary becomes effective", example = "2023-01-01")
    private LocalDate effectiveDate;
    
    @NotNull(message = "Base salary is required")
    @Positive(message = "Base salary must be positive")
    @Schema(description = "Base salary amount", example = "2000.00")
    private BigDecimal baseSalary;
    
    @NotBlank(message = "Currency is required")
    @Size(min = 3, max = 3, message = "Currency code must be 3 characters")
    @Schema(description = "Currency code (ISO 4217)", example = "VND")
    private String currency = "VND";
    
    @Schema(description = "Pay frequency", example = "MONTHLY")
    private EmployeeSalary.PayFrequency payFrequency = EmployeeSalary.PayFrequency.MONTHLY;
    
    @Size(max = 30, message = "Bank account number must not exceed 30 characters")
    @Schema(description = "Bank account number for salary payment")
    private String bankAccountNumber;
    
    @Size(max = 100, message = "Bank name must not exceed 100 characters")
    @Schema(description = "Name of the bank")
    private String bankName;
    
    @Size(max = 200, message = "Bank branch must not exceed 200 characters")
    @Schema(description = "Branch of the bank")
    private String bankBranch;
    
    // Allowances
    @Schema(description = "First allowance amount")
    private BigDecimal allowance1;
    
    @Size(max = 100, message = "Allowance 1 name must not exceed 100 characters")
    @Schema(description = "Name of the first allowance")
    private String allowance1Name;
    
    @Schema(description = "Second allowance amount")
    private BigDecimal allowance2;
    
    @Size(max = 100, message = "Allowance 2 name must not exceed 100 characters")
    @Schema(description = "Name of the second allowance")
    private String allowance2Name;
    
    @Schema(description = "Third allowance amount")
    private BigDecimal allowance3;
    
    @Size(max = 100, message = "Allowance 3 name must not exceed 100 characters")
    @Schema(description = "Name of the third allowance")
    private String allowance3Name;
    
    // Insurance rates
    @Schema(description = "Social insurance rate (percentage)", example = "8.00")
    private BigDecimal socialInsuranceRate = new BigDecimal("8.00");
    
    @Schema(description = "Health insurance rate (percentage)", example = "1.50")
    private BigDecimal healthInsuranceRate = new BigDecimal("1.50");
    
    @Schema(description = "Unemployment insurance rate (percentage)", example = "1.00")
    private BigDecimal unemploymentInsuranceRate = new BigDecimal("1.00");
    
    @Schema(description = "Personal income tax rate (percentage)", example = "10.00")
    private BigDecimal personalTaxRate = new BigDecimal("10.00");
    
    @Schema(description = "Whether this is the current active salary", example = "true")
    private boolean active = true;
    
    @Schema(description = "Additional notes about the salary")
    private String notes;
    
    @Schema(description = "Reason for salary change")
    private String reason;
    
    @Schema(description = "Approval status (PENDING, APPROVED, REJECTED)")
    private String approvalStatus = "PENDING";
    
    @Schema(description = "ID of the approver, if any")
    private Long approvedById;
    
    @Schema(description = "Approval/rejection notes")
    private String approvalNotes;
    
    @Schema(description = "Date when the salary was approved/rejected")
    private LocalDate approvalDate;
}
