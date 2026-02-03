package com.embc.aiblockchain.model.erp;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Đại diện cho hợp đồng lao động của nhân viên
 */
@Data
@NoArgsConstructor
@Entity
@Table(name = "employee_contracts")
public class EmployeeContract {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    @EqualsAndHashCode.Exclude
    private Employee employee;
    
    @Column(name = "contract_number", nullable = false)
    private String contractNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "contract_type", nullable = false)
    private ContractType contractType;
    
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    
    @Column(name = "end_date")
    private LocalDate endDate;
    
    @Column(name = "base_salary", precision = 19, scale = 2, nullable = false)
    private BigDecimal baseSalary;
    
    @Column(name = "salary_currency", length = 3, nullable = false)
    private String salaryCurrency = "VND";
    
    @Column(name = "working_hours_per_week")
    private Integer workingHoursPerWeek = 40;
    
    @Column(name = "probation_period_days")
    private Integer probationPeriodDays = 60;
    
    @Column(name = "notice_period_days")
    private Integer noticePeriodDays = 30;
    
    @Column(name = "job_title")
    private String jobTitle;
    
    @Column(name = "job_description", columnDefinition = "TEXT")
    private String jobDescription;
    
    @Column(name = "benefits", columnDefinition = "TEXT")
    private String benefits;
    
    @Column(name = "terms_and_conditions", columnDefinition = "TEXT")
    private String termsAndConditions;
    
    @Column(name = "signed_date")
    private LocalDate signedDate;
    
    @Column(name = "signed_by")
    private String signedBy;
    
    @Column(name = "signed_title")
    private String signedTitle;
    
    @Column(name = "is_active", nullable = false, columnDefinition = "boolean default true")
    private boolean active = true;
    
    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = java.time.LocalDateTime.now();
        updatedAt = java.time.LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = java.time.LocalDateTime.now();
    }
    
    // Enums
    public enum ContractType {
        PROBATION,          // Hợp đồng thử việc
        DEFINITE_TERM,      // Hợp đồng xác định thời hạn
        INDEFINITE_TERM,    // Hợp đồng không xác định thời hạn
        SEASONAL,           // Hợp đồng thời vụ
        INTERNSHIP,         // Hợp đồng thực tập
        APPRENTICESHIP      // Hợp đồng học việc
    }
}
