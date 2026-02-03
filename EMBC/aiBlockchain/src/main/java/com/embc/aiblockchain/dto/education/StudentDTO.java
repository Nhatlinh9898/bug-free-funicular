package com.embc.aiblockchain.dto.education;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.*;
import java.time.LocalDate;

@Getter
@Setter
public class StudentDTO extends BaseDTO {
    @NotBlank(message = "Student code is required")
    private String studentCode;
    
    @NotBlank(message = "First name is required")
    private String firstName;
    
    @NotBlank(message = "Last name is required")
    private String lastName;
    
    @Past(message = "Date of birth must be in the past")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateOfBirth;
    
    private String gender;
    
    @Email(message = "Email should be valid")
    private String email;
    
    private String phone;
    private String address;
    
    @NotBlank(message = "Identification number is required")
    private String identificationNumber;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate identificationIssueDate;
    
    private String identificationIssuePlace;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate enrollmentDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate graduationDate;
    
    private Long classId;
    private Long majorId;
    
    // For response only
    private String className;
    private String majorName;
}
