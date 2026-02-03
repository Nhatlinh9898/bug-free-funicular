package com.embc.aiblockchain.dto.erp.response;

import com.embc.aiblockchain.model.erp.Employee;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Employee response")
public class EmployeeResponse {
    
    @Schema(description = "Employee ID", example = "1")
    private Long id;
    
    @Schema(description = "Employee code", example = "EMP001")
    private String employeeCode;
    
    @Schema(description = "User ID of the associated account")
    private Long userId;
    
    @Schema(description = "Username of the employee")
    private String username;
    
    @Schema(description = "Employee's full name")
    private String fullName;
    
    @Schema(description = "Employee's first name")
    private String firstName;
    
    @Schema(description = "Employee's last name")
    private String lastName;
    
    @Schema(description = "Employee's email")
    private String email;
    
    @Schema(description = "Employee's phone number")
    private String phoneNumber;
    
    @Schema(description = "Department ID the employee belongs to")
    private Long departmentId;
    
    @Schema(description = "Department name")
    private String departmentName;
    
    @Schema(description = "Department code")
    private String departmentCode;
    
    @Schema(description = "Position ID")
    private Long positionId;
    
    @Schema(description = "Position title")
    private String positionTitle;
    
    @Schema(description = "Position code")
    private String positionCode;
    
    @Schema(description = "Manager's employee ID, if any")
    private Long managerId;
    
    @Schema(description = "Manager's full name, if any")
    private String managerName;
    
    @Schema(description = "Date when the employee was hired")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate hireDate;
    
    @Schema(description = "Date when the employee was terminated, if applicable")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate terminationDate;
    
    @Schema(description = "Employee's date of birth")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;
    
    @Schema(description = "Employee's age")
    private Integer age;
    
    @Schema(description = "Employee's gender")
    private String gender;
    
    @Schema(description = "National ID number")
    private String idNumber;
    
    @Schema(description = "Date when the ID was issued")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate idIssueDate;
    
    @Schema(description = "Place where the ID was issued")
    private String idIssuePlace;
    
    @Schema(description = "Tax identification number")
    private String taxCode;
    
    @Schema(description = "Social insurance number")
    private String socialInsuranceNumber;
    
    @Schema(description = "Health insurance number")
    private String healthInsuranceNumber;
    
    @Schema(description = "Bank account number for salary payment")
    private String bankAccountNumber;
    
    @Schema(description = "Name of the bank")
    private String bankName;
    
    @Schema(description = "Branch of the bank")
    private String bankBranch;
    
    @Schema(description = "Base salary amount")
    private BigDecimal baseSalary;
    
    @Schema(description = "Current salary amount")
    private BigDecimal currentSalary;
    
    @Schema(description = "Currency code (ISO 4217)")
    private String currency;
    
    @Schema(description = "Formatted salary with currency")
    private String formattedSalary;
    
    @Schema(description = "Employee status")
    private String status;
    
    @Schema(description = "Display name of the employee status")
    private String statusDisplayName;
    
    @Schema(description = "Name of emergency contact person")
    private String emergencyContactName;
    
    @Schema(description = "Phone number of emergency contact")
    private String emergencyContactPhone;
    
    @Schema(description = "Relationship with emergency contact")
    private String emergencyContactRelationship;
    
    @Schema(description = "Additional notes about the employee")
    private String notes;
    
    @Schema(description = "Whether the employee is active")
    private boolean active;
    
    @Schema(description = "Years of service")
    private Integer yearsOfService;
    
    @Schema(description = "Months of service")
    private Integer monthsOfService;
    
    @Schema(description = "Employee's avatar URL")
    private String avatarUrl;
    
    @Schema(description = "Date and time when the employee was created")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @Schema(description = "Date and time when the employee was last updated")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    
    @Schema(description = "Name of the user who created this employee record")
    private String createdBy;
    
    @Schema(description = "Name of the user who last updated this employee record")
    private String updatedBy;
    
    // Additional fields
    @Schema(description = "Marital status")
    private String maritalStatus;
    
    @Schema(description = "Number of dependents")
    private Integer numberOfDependents;
    
    @Schema(description = "Personal email address")
    private String personalEmail;
    
    @Schema(description = "Work email address")
    private String workEmail;
    
    @Schema(description = "Mobile phone number")
    private String mobilePhone;
    
    @Schema(description = "Home phone number")
    private String homePhone;
    
    @Schema(description = "Permanent address")
    private String permanentAddress;
    
    @Schema(description = "Temporary address")
    private String temporaryAddress;
    
    @Schema(description = "Highest education level")
    private String educationLevel;
    
    @Schema(description = "Name of the institution where highest education was obtained")
    private String institutionName;
    
    @Schema(description = "Year of graduation")
    private Integer graduationYear;
    
    @Schema(description = "Field of study")
    private String fieldOfStudy;
    
    @Schema(description = "Professional certifications, if any")
    private String certifications;
    
    @Schema(description = "Skills and competencies")
    private String skills;
    
    @Schema(description = "Work experience in years")
    private Integer workExperienceYears;
    
    @Schema(description = "Previous employers, if any")
    private String previousEmployers;
    
    @Schema(description = "Languages spoken")
    private String languages;
    
    @Schema(description = "Blood type")
    private String bloodType;
    
    @Schema(description = "Allergies, if any")
    private String allergies;
    
    @Schema(description = "Chronic conditions, if any")
    private String chronicConditions;
    
    @Schema(description = "Emergency medical information")
    private String emergencyMedicalInfo;
}
