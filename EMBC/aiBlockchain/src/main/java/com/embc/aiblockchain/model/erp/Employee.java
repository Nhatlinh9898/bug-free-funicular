package com.embc.aiblockchain.model.erp;

import com.embc.aiblockchain.model.User;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Đại diện cho một nhân viên trong công ty
 */
@Data
@NoArgsConstructor
@Entity
@Table(name = "employees")
public class Employee {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "employee_code", nullable = false, unique = true)
    private String employeeCode;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    @EqualsAndHashCode.Exclude
    private Department department;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "position_id")
    @EqualsAndHashCode.Exclude
    private Position position;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    @EqualsAndHashCode.Exclude
    private Employee manager;
    
    @OneToMany(mappedBy = "manager")
    @EqualsAndHashCode.Exclude
    private List<Employee> subordinates = new ArrayList<>();
    
    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;
    
    @Column(name = "termination_date")
    private LocalDate terminationDate;
    
    @Column(name = "birth_date")
    private LocalDate birthDate;
    
    private String gender;
    
    @Column(name = "id_number")
    private String idNumber;
    
    @Column(name = "id_issue_date")
    private LocalDate idIssueDate;
    
    @Column(name = "id_issue_place")
    private String idIssuePlace;
    
    @Column(name = "tax_code")
    private String taxCode;
    
    @Column(name = "social_insurance_number")
    private String socialInsuranceNumber;
    
    @Column(name = "health_insurance_number")
    private String healthInsuranceNumber;
    
    @Column(name = "bank_account_number")
    private String bankAccountNumber;
    
    @Column(name = "bank_name")
    private String bankName;
    
    @Column(name = "bank_branch")
    private String bankBranch;
    
    @Column(name = "base_salary", precision = 19, scale = 2)
    private BigDecimal baseSalary;
    
    @Column(name = "current_salary", precision = 19, scale = 2)
    private BigDecimal currentSalary;
    
    @Column(name = "currency", length = 3)
    private String currency = "VND";
    
    @Enumerated(EnumType.STRING)
    @Column(name = "employee_status", nullable = false)
    private EmployeeStatus status = EmployeeStatus.PROBATION;
    
    @Column(name = "emergency_contact_name")
    private String emergencyContactName;
    
    @Column(name = "emergency_contact_phone")
    private String emergencyContactPhone;
    
    @Column(name = "emergency_contact_relationship")
    private String emergencyContactRelationship;
    
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    
    @Column(name = "is_active", nullable = false, columnDefinition = "boolean default true")
    private boolean active = true;
    
    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    @EqualsAndHashCode.Exclude
    private List<EmployeeContract> contracts = new ArrayList<>();
    
    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    @EqualsAndHashCode.Exclude
    private List<EmployeeSalary> salaries = new ArrayList<>();
    
    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    @EqualsAndHashCode.Exclude
    private List<EmployeeLeave> leaves = new ArrayList<>();
    
    @PrePersist
    protected void onCreate() {
        createdAt = java.time.LocalDateTime.now();
        updatedAt = java.time.LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = java.time.LocalDateTime.now();
    }
    
    // Helper methods
    public void addContract(EmployeeContract contract) {
        contracts.add(contract);
        contract.setEmployee(this);
    }
    
    public void removeContract(EmployeeContract contract) {
        contracts.remove(contract);
        contract.setEmployee(null);
    }
    
    public void addSalary(EmployeeSalary salary) {
        salaries.add(salary);
        salary.setEmployee(this);
    }
    
    public void removeSalary(EmployeeSalary salary) {
        salaries.remove(salary);
        salary.setEmployee(null);
    }
    
    public void addLeave(EmployeeLeave leave) {
        leaves.add(leave);
        leave.setEmployee(this);
    }
    
    public void removeLeave(EmployeeLeave leave) {
        leaves.remove(leave);
        leave.setEmployee(null);
    }
    
    // Enums
    public enum EmployeeStatus {
        PROBATION,      // Thử việc
        OFFICIAL,       // Chính thức
        LONG_LEAVE,     // Nghỉ dài hạn
        SUSPENDED,      // Tạm đình chỉ
        TERMINATED,     // Đã nghỉ việc
        RETIRED         // Về hưu
    }
    
    public enum Gender {
        MALE, FEMALE, OTHER
    }
}
