package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class CourseRegistrationDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private RegistrationInfoDTO registrationInfo;
    private CourseInfoDTO courseInfo;
    private PaymentInfoDTO paymentInfo;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private Long studentId;
    private String studentName;
    private String studentIdNumber;
    private String semester;
    private String academicYear;
    private String status;
    private LocalDateTime registrationDate;
    private String registrationType;
}

@Data
public class RegistrationInfoDTO {
    private String registrationNumber;
    private String registrationType;
    private String registrationStatus;
    private LocalDateTime registrationStartDate;
    private LocalDateTime registrationEndDate;
    private Integer maxCredits;
    private Integer minCredits;
    private Set<String> prerequisites;
    private Set<String> corequisites;
    private Set<String> restrictions;
}

@Data
public class CourseInfoDTO {
    private List<CourseDTO> courses;
    private Integer totalCredits;
    private Integer numberOfCourses;
    private Double totalTuition;
    private String registrationCode;
}

@Data
public class CourseDTO {
    private Long courseId;
    private String courseCode;
    private String courseTitle;
    private Integer credits;
    private String status;
    private String semester;
    private String academicYear;
    private String instructor;
    private String section;
    private String schedule;
    private String room;
}

@Data
public class PaymentInfoDTO {
    private String paymentStatus;
    private Double tuitionAmount;
    private Double paidAmount;
    private Double remainingAmount;
    private String paymentMethod;
    private LocalDateTime paymentDueDate;
    private String paymentReference;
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
    private String registrationMode;
    private String registrationFormat;
    private String registrationType;
}
