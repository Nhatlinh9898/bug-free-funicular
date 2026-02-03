package com.embc.aiblockchain.dto.erp.response;

import com.embc.aiblockchain.model.erp.EmployeeSalary;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Employee salary response")
public class EmployeeSalaryResponse {
    
    @Schema(description = "Salary ID", example = "1")
    private Long id;
    
    @Schema(description = "Salary code", example = "SAL-2023-001")
    private String salaryCode;
    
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
    
    @Schema(description = "Date when this salary becomes effective")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveDate;
    
    @Schema(description = "Base salary amount")
    private BigDecimal baseSalary;
    
    @Schema(description = "Formatted base salary with currency")
    private String formattedBaseSalary;
    
    @Schema(description = "Currency code (ISO 4217)")
    private String currency;
    
    @Schema(description = "Pay frequency")
    private String payFrequency;
    
    @Schema(description = "Display name of the pay frequency")
    private String payFrequencyDisplayName;
    
    // Allowances
    @Schema(description = "First allowance amount")
    private BigDecimal allowance1;
    
    @Schema(description = "Name of the first allowance")
    private String allowance1Name;
    
    @Schema(description = "Formatted first allowance with currency")
    private String formattedAllowance1;
    
    @Schema(description = "Second allowance amount")
    private BigDecimal allowance2;
    
    @Schema(description = "Name of the second allowance")
    private String allowance2Name;
    
    @Schema(description = "Formatted second allowance with currency")
    private String formattedAllowance2;
    
    @Schema(description = "Third allowance amount")
    private BigDecimal allowance3;
    
    @Schema(description = "Name of the third allowance")
    private String allowance3Name;
    
    @Schema(description = "Formatted third allowance with currency")
    private String formattedAllowance3;
    
    // Totals
    @Schema(description = "Total of all allowances")
    private BigDecimal totalAllowances;
    
    @Schema(description = "Formatted total allowances with currency")
    private String formattedTotalAllowances;
    
    @Schema(description = "Gross salary (base + allowances)")
    private BigDecimal grossSalary;
    
    @Schema(description = "Formatted gross salary with currency")
    private String formattedGrossSalary;
    
    // Insurance
    @Schema(description = "Social insurance rate (percentage)")
    private BigDecimal socialInsuranceRate;
    
    @Schema(description = "Social insurance amount")
    private BigDecimal socialInsuranceAmount;
    
    @Schema(description = "Formatted social insurance amount with currency")
    private String formattedSocialInsuranceAmount;
    
    @Schema(description = "Health insurance rate (percentage)")
    private BigDecimal healthInsuranceRate;
    
    @Schema(description = "Health insurance amount")
    private BigDecimal healthInsuranceAmount;
    
    @Schema(description = "Formatted health insurance amount with currency")
    private String formattedHealthInsuranceAmount;
    
    @Schema(description = "Unemployment insurance rate (percentage)")
    private BigDecimal unemploymentInsuranceRate;
    
    @Schema(description = "Unemployment insurance amount")
    private BigDecimal unemploymentInsuranceAmount;
    
    @Schema(description = "Formatted unemployment insurance amount with currency")
    private String formattedUnemploymentInsuranceAmount;
    
    @Schema(description = "Total insurance amount")
    private BigDecimal totalInsurance;
    
    @Schema(description = "Formatted total insurance amount with currency")
    private String formattedTotalInsurance;
    
    // Tax
    @Schema(description = "Personal income tax rate (percentage)")
    private BigDecimal personalTaxRate;
    
    @Schema(description = "Personal income tax amount")
    private BigDecimal personalIncomeTax;
    
    @Schema(description = "Formatted personal income tax amount with currency")
    private String formattedPersonalIncomeTax;
    
    // Net salary
    @Schema(description = "Net salary (gross - insurance - tax)")
    private BigDecimal netSalary;
    
    @Schema(description = "Formatted net salary with currency")
    private String formattedNetSalary;
    
    // Bank details
    @Schema(description = "Bank account number for salary payment")
    private String bankAccountNumber;
    
    @Schema(description = "Name of the bank")
    private String bankName;
    
    @Schema(description = "Branch of the bank")
    private String bankBranch;
    
    // Status and metadata
    @Schema(description = "Whether this is the current active salary")
    private boolean active;
    
    @Schema(description = "Additional notes about the salary")
    private String notes;
    
    @Schema(description = "Reason for salary change")
    private String reason;
    
    @Schema(description = "Approval status (PENDING, APPROVED, REJECTED)")
    private String approvalStatus;
    
    @Schema(description = "Display name of the approval status")
    private String approvalStatusDisplayName;
    
    @Schema(description = "ID of the approver, if any")
    private Long approvedById;
    
    @Schema(description = "Name of the approver, if any")
    private String approvedByName;
    
    @Schema(description = "Approval/rejection notes")
    private String approvalNotes;
    
    @Schema(description = "Date when the salary was approved/rejected")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate approvalDate;
    
    @Schema(description = "Date and time when the salary was created")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @Schema(description = "Date and time when the salary was last updated")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    
    @Schema(description = "Name of the user who created this salary record")
    private String createdBy;
    
    @Schema(description = "Name of the user who last updated this salary record")
    private String updatedBy;
    
    // Previous salary comparison
    @Schema(description = "Previous base salary amount, if any")
    private BigDecimal previousBaseSalary;
    
    @Schema(description = "Formatted previous base salary with currency, if any")
    private String formattedPreviousBaseSalary;
    
    @Schema(description = "Difference in base salary from previous, if any")
    private BigDecimal baseSalaryDifference;
    
    @Schema(description = "Formatted difference in base salary with currency, if any")
    private String formattedBaseSalaryDifference;
    
    @Schema(description = "Percentage change in base salary from previous, if any")
    private BigDecimal baseSalaryPercentageChange;
    
    @Schema(description = "Previous effective date, if any")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate previousEffectiveDate;
    
    // Additional calculated fields
    @Schema(description = "Year of the salary period")
    private Integer salaryYear;
    
    @Schema(description = "Month of the salary period (1-12)")
    private Integer salaryMonth;
    
    @Schema(description = "Formatted salary period (e.g., 'January 2023')")
    private String formattedSalaryPeriod;
    
    @Schema(description = "Number of working days in the period")
    private Integer workingDaysInPeriod;
    
    @Schema(description = "Number of paid days for the employee")
    private Integer paidDays;
    
    @Schema(description = "Daily rate based on base salary")
    private BigDecimal dailyRate;
    
    @Schema(description = "Formatted daily rate with currency")
    private String formattedDailyRate;
    
    @Schema(description = "Hourly rate based on base salary")
    private BigDecimal hourlyRate;
    
    @Schema(description = "Formatted hourly rate with currency")
    private String formattedHourlyRate;
}
