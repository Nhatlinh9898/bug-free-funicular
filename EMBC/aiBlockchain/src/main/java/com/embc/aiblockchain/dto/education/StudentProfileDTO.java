package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class StudentProfileDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private AcademicInfoDTO academicInfo;
    private ContactInfoDTO contactInfo;
    private PersonalInfoDTO personalInfo;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private Long studentId;
    private String studentNumber;
    private String studentName;
    private String status;
    private String program;
    private String programType;
    private String academicYear;
    private String semester;
    private String admissionDate;
    private String expectedGraduationDate;
}

@Data
public class AcademicInfoDTO {
    private String degree;
    private String major;
    private String minor;
    private String concentration;
    private Double overallGPA;
    private Double majorGPA;
    private Integer totalCredits;
    private Integer completedCredits;
    private String academicStanding;
    private String academicStatus;
    private Set<String> currentCourses;
    private Set<String> completedCourses;
    private Set<String> failedCourses;
}

@Data
public class ContactInfoDTO {
    private String email;
    private String phone;
    private String mobile;
    private String address;
    private String city;
    private String state;
    private String postalCode;
    private String country;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String emergencyContactRelation;
}

@Data
public class PersonalInfoDTO {
    private String dateOfBirth;
    private String placeOfBirth;
    private String nationality;
    private String gender;
    private String ethnicity;
    private String religion;
    private String maritalStatus;
    private String socialSecurityNumber;
    private String passportNumber;
    private String idCardNumber;
    private String medicalConditions;
    private String allergies;
    private String dietaryRestrictions;
}

@Data
public class MetadataDTO {
    private String createdBy;
    private LocalDateTime createdAt;
    private String updatedBy;
    private LocalDateTime updatedAt;
    private String externalId;
    private String externalSource;
    private String auditTrail;
    private String version;
    private String studentType;
    private String studentCategory;
    private String studentStatus;
    private String studentClassification;
}
