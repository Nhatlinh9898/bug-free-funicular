package com.embc.aiblockchain.model.erp;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Đại diện cho lương và phúc lợi của nhân viên
 */
@Data
@NoArgsConstructor
@Entity
@Table(name = "employee_salaries")
public class EmployeeSalary {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    @EqualsAndHashCode.Exclude
    private Employee employee;
    
    @Column(name = "salary_code", nullable = false)
    private String salaryCode;
    
    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;
    
    @Column(name = "base_salary", precision = 19, scale = 2, nullable = false)
    private BigDecimal baseSalary;
    
    @Column(name = "currency", length = 3, nullable = false)
    private String currency = "VND";
    
    @Column(name = "pay_frequency", nullable = false)
    @Enumerated(EnumType.STRING)
    private PayFrequency payFrequency = PayFrequency.MONTHLY;
    
    @Column(name = "bank_account_number")
    private String bankAccountNumber;
    
    @Column(name = "bank_name")
    private String bankName;
    
    @Column(name = "bank_branch")
    private String bankBranch;
    
    // Các khoản phụ cấp
    @Column(name = "allowance_1", precision = 19, scale = 2)
    private BigDecimal allowance1;
    
    @Column(name = "allowance_1_name")
    private String allowance1Name;
    
    @Column(name = "allowance_2", precision = 19, scale = 2)
    private BigDecimal allowance2;
    
    @Column(name = "allowance_2_name")
    private String allowance2Name;
    
    @Column(name = "allowance_3", precision = 19, scale = 2)
    private BigDecimal allowance3;
    
    @Column(name = "allowance_3_name")
    private String allowance3Name;
    
    // Các khoản bảo hiểm và thuế
    @Column(name = "social_insurance_rate")
    private BigDecimal socialInsuranceRate = new BigDecimal("8"); // %
    
    @Column(name = "health_insurance_rate")
    private BigDecimal healthInsuranceRate = new BigDecimal("1.5"); // %
    
    @Column(name = "unemployment_insurance_rate")
    private BigDecimal unemploymentInsuranceRate = new BigDecimal("1"); // %
    
    @Column(name = "personal_tax_rate")
    private BigDecimal personalTaxRate = new BigDecimal("10"); // %
    
    @Column(name = "is_active", nullable = false, columnDefinition = "boolean default true")
    private boolean active = true;
    
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    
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
    
    // Các phương thức tính toán
    public BigDecimal getTotalAllowances() {
        BigDecimal total = BigDecimal.ZERO;
        if (allowance1 != null) total = total.add(allowance1);
        if (allowance2 != null) total = total.add(allowance2);
        if (allowance3 != null) total = total.add(allowance3);
        return total;
    }
    
    public BigDecimal getGrossSalary() {
        return baseSalary.add(getTotalAllowances());
    }
    
    public BigDecimal getSocialInsuranceAmount() {
        return getGrossSalary().multiply(socialInsuranceRate).divide(new BigDecimal("100"));
    }
    
    public BigDecimal getHealthInsuranceAmount() {
        return getGrossSalary().multiply(healthInsuranceRate).divide(new BigDecimal("100"));
    }
    
    public BigDecimal getUnemploymentInsuranceAmount() {
        return getGrossSalary().multiply(unemploymentInsuranceRate).divide(new BigDecimal("100"));
    }
    
    public BigDecimal getTotalInsurance() {
        return getSocialInsuranceAmount()
                .add(getHealthInsuranceAmount())
                .add(getUnemploymentInsuranceAmount());
    }
    
    public BigDecimal getTaxableIncome() {
        return getGrossSalary().subtract(getTotalInsurance()).subtract(new BigDecimal("11000000")); // Trừ bảo hiểm và giảm trừ bản thân
    }
    
    public BigDecimal getPersonalIncomeTax() {
        BigDecimal taxableIncome = getTaxableIncome();
        if (taxableIncome.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return taxableIncome.multiply(personalTaxRate).divide(new BigDecimal("100"));
    }
    
    public BigDecimal getNetSalary() {
        return getGrossSalary().subtract(getTotalInsurance()).subtract(getPersonalIncomeTax());
    }
    
    // Enums
    public enum PayFrequency {
        DAILY,          // Hàng ngày
        WEEKLY,         // Hàng tuần
        BIWEEKLY,       // 2 tuần một lần
        MONTHLY,        // Hàng tháng
        BIMONTHLY,      // 2 tháng một lần
        QUARTERLY,      // Hàng quý
        SEMI_ANNUAL,    // Nửa năm một lần
        ANNUAL          // Hàng năm
    }
}
