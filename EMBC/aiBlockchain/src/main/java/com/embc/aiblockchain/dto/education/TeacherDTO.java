package com.embc.aiblockchain.dto.education;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Past;
import java.time.LocalDate;
import java.util.Set;

@Getter
@Setter
public class TeacherDTO extends BaseDTO {
    @NotBlank(message = "Teacher code is required")
    private String teacherCode;
    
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
    private String identificationNumber;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate identificationIssueDate;
    
    private String identificationIssuePlace;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate hireDate;
    
    private String qualification;
    private String specialization;
    
    // For response only
    private Set<Long> courseIds;
}
