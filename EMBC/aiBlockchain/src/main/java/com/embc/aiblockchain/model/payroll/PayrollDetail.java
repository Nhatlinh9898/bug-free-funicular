package com.embc.aiblockchain.model.payroll;

import com.embc.aiblockchain.model.User;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "payroll_details")
public class PayrollDetail {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payroll_period_id", nullable = false)
    private PayrollPeriod payrollPeriod;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private User employee;
    
    @Column(name = "basic_salary", nullable = false, precision = 15, scale = 2)
    private BigDecimal basicSalary;
    
    @Column(name = "actual_work_days", nullable = false, precision = 5, scale = 2)
    private BigDecimal actualWorkDays;
    
    @Column(name = "total_work_days", nullable = false, precision = 5, scale = 2)
    private BigDecimal totalWorkDays;
    
    @Column(name = "overtime_hours", precision = 5, scale = 2)
    private BigDecimal overtimeHours = BigDecimal.ZERO;
    
    @Column(name = "overtime_pay", precision = 15, scale = 2)
    private BigDecimal overtimePay = BigDecimal.ZERO;
    
    @Column(precision = 15, scale = 2)
    private BigDecimal allowance = BigDecimal.ZERO;
    
    @Column(precision = 15, scale = 2)
    private BigDecimal bonus = BigDecimal.ZERO;
    
    @Column(name = "late_minutes")
    private Integer lateMinutes = 0;
    
    @Column(name = "late_deduction", precision = 15, scale = 2)
    private BigDecimal lateDeduction = BigDecimal.ZERO;
    
    @Column(name = "tax_amount", precision = 15, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;
    
    @Column(name = "insurance_amount", precision = 15, scale = 2)
    private BigDecimal insuranceAmount = BigDecimal.ZERO;
    
    @Column(name = "other_deductions", precision = 15, scale = 2)
    private BigDecimal otherDeductions = BigDecimal.ZERO;
    
    @Column(name = "other_benefits", precision = 15, scale = 2)
    private BigDecimal otherBenefits = BigDecimal.ZERO;
    
    @Column(name = "net_salary", nullable = false, precision = 15, scale = 2)
    private BigDecimal netSalary;
    
    @Column(name = "payment_date")
    private LocalDate paymentDate;
    
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PayrollStatus status = PayrollStatus.DRAFT;
    
    private String notes;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;
    
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum PayrollStatus {
        DRAFT, CONFIRMED, PAID, CANCELLED
    }
}
