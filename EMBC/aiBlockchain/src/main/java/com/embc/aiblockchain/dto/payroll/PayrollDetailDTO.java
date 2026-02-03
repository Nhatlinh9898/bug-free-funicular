package com.embc.aiblockchain.dto.payroll;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PayrollDetailDTO {
    private Long id;
    private Long payrollPeriodId;
    private String payrollPeriodName;
    private Long employeeId;
    private String employeeName;
    private String employeeCode;
    private String department;
    private String position;
    private BigDecimal basicSalary;
    private BigDecimal actualWorkDays;
    private BigDecimal totalWorkDays;
    private BigDecimal overtimeHours;
    private BigDecimal overtimePay;
    private BigDecimal allowance;
    private BigDecimal bonus;
    private Integer lateMinutes;
    private BigDecimal lateDeduction;
    private BigDecimal taxAmount;
    private BigDecimal insuranceAmount;
    private BigDecimal otherDeductions;
    private BigDecimal otherBenefits;
    private BigDecimal netSalary;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate paymentDate;
    
    private String paymentMethod;
    private String status;
    private String notes;
    private String createdByName;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    
    // Additional fields for UI display
    private BigDecimal attendanceBonus;
    private BigDecimal totalEarnings;
    private BigDecimal totalDeductions;
}
