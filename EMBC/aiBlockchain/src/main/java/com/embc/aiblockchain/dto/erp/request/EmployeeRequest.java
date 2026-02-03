package com.embc.aiblockchain.dto.erp.request;

import com.embc.aiblockchain.model.erp.Employee;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "Employee creation/update request")
public class EmployeeRequest {
    
    @NotBlank(message = "Employee code is required")
    @Size(max = 20, message = "Employee code must not exceed 20 characters")
    @Schema(description = "Unique employee code", example = "EMP001")
    private String employeeCode;
    
    @NotNull(message = "User ID is required")
    @Schema(description = "ID of the associated user account", example = "101")
    private Long userId;
    
    @Schema(description = "ID of the department the employee belongs to", example = "1")
    private Long departmentId;
    
    @Schema(description = "ID of the employee's position", example = "1")
    private Long positionId;
    
    @Schema(description = "ID of the employee's manager, if any", example = "100")
    private Long managerId;
    
    @NotNull(message = "Hire date is required")
    @Schema(description = "Date when the employee was hired", example = "2023-01-15")
    private LocalDate hireDate;
    
    @Schema(description = "Date when the employee was terminated, if applicable", example = "2024-01-14")
    private LocalDate terminationDate;
    
    @Schema(description = "Employee's date of birth", example = "1990-05-15")
    private LocalDate birthDate;
    
    @Schema(description = "Employee's gender", example = "MALE")
    private Employee.Gender gender;
    
    @Size(max = 20, message = "ID number must not exceed 20 characters")
    @Schema(description = "National ID number", example = "001199000111")
    private String idNumber;
    
    @Schema(description = "Date when the ID was issued", example = "2010-05-20")
    private LocalDate idIssueDate;
    
    @Size(max = 100, message = "ID issue place must not exceed 100 characters")
    @Schema(description = "Place where the ID was issued", example = "Hanoi")
    private String idIssuePlace;
    
    @Size(max = 20, message = "Tax code must not exceed 20 characters")
    @Schema(description = "Tax identification number", example = "1234567890")
    private String taxCode;
    
    @Size(max = 20, message = "Social insurance number must not exceed 20 characters")
    @Schema(description = "Social insurance number", example = "SI123456789")
    private String socialInsuranceNumber;
    
    @Size(max = 20, message = "Health insurance number must not exceed 20 characters")
    @Schema(description = "Health insurance number", example = "HI123456789")
    private String healthInsuranceNumber;
    
    @Size(max = 30, message = "Bank account number must not exceed 30 characters")
    @Schema(description = "Bank account number for salary payment", example = "1234567890")
    private String bankAccountNumber;
    
    @Size(max = 100, message = "Bank name must not exceed 100 characters")
    @Schema(description = "Name of the bank", example = "Vietcombank")
    private String bankName;
    
    @Size(max = 200, message = "Bank branch must not exceed 200 characters")
    @Schema(description = "Branch of the bank", example = "Hoan Kiem, Hanoi")
    private String bankBranch;
    
    @Schema(description = "Base salary amount", example = "2000.00")
    private BigDecimal baseSalary;
    
    @Schema(description = "Current salary amount", example = "2500.00")
    private BigDecimal currentSalary;
    
    @Size(min = 3, max = 3, message = "Currency code must be 3 characters")
    @Schema(description = "Currency code (ISO 4217)", example = "VND")
    private String currency = "VND";
    
    @Schema(description = "Employee status", example = "OFFICIAL")
    private Employee.EmployeeStatus status = Employee.EmployeeStatus.PROBATION;
    
    @Size(max = 100, message = "Emergency contact name must not exceed 100 characters")
    @Schema(description = "Name of emergency contact person", example = "Jane Smith")
    private String emergencyContactName;
    
    @Size(max = 20, message = "Emergency contact phone must not exceed 20 characters")
    @Schema(description = "Phone number of emergency contact", example = "+84987654321")
    private String emergencyContactPhone;
    
    @Size(max = 50, message = "Emergency contact relationship must not exceed 50 characters")
    @Schema(description = "Relationship with emergency contact", example = "Spouse")
    private String emergencyContactRelationship;
    
    @Schema(description = "Additional notes about the employee")
    private String notes;
    
    @Schema(description = "Whether the employee is active", example = "true")
    private boolean active = true;
    
    // Additional fields for employee details
    @Schema(description = "Marital status", example = "SINGLE")
    private String maritalStatus;
    
    @Schema(description = "Number of dependents", example = "2")
    private Integer numberOfDependents;
    
    @Schema(description = "Personal email address", example = "personal@example.com")
    private String personalEmail;
    
    @Schema(description = "Work email address", example = "employee@company.com")
    private String workEmail;
    
    @Schema(description = "Mobile phone number", example = "+84987654321")
    private String mobilePhone;
    
    @Schema(description = "Home phone number", example = "02438555555")
    private String homePhone;
    
    @Schema(description = "Permanent address")
    private String permanentAddress;
    
    @Schema(description = "Temporary address")
    private String temporaryAddress;
    
    @Schema(description = "Highest education level", example = "BACHELORS")
    private String educationLevel;
    
    @Schema(description = "Name of the institution where highest education was obtained")
    private String institutionName;
    
    @Schema(description = "Year of graduation", example = "2012")
    private Integer graduationYear;
    
    @Schema(description = "Field of study")
    private String fieldOfStudy;
    
    @Schema(description = "Professional certifications, if any")
    private String certifications;
    
    @Schema(description = "Skills and competencies")
    private String skills;
    
    @Schema(description = "Work experience in years", example = "5")
    private Integer workExperienceYears;
    
    @Schema(description = "Previous employers, if any")
    private String previousEmployers;
    
    @Schema(description = "Languages spoken")
    private String languages;
    
    @Schema(description = "Blood type", example = "A+")
    private String bloodType;
    
    @Schema(description = "Allergies, if any")
    private String allergies;
    
    @Schema(description = "Chronic conditions, if any")
    private String chronicConditions;
    
    @Schema(description = "Emergency medical information")
    private String emergencyMedicalInfo;
}
