package com.embc.aiblockchain.dto.education;

import lombok.Data;

@Data
public class EnrollmentDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private CourseInfoDTO courseInfo;
    private EnrollmentStatusDTO enrollmentStatus;
    private PaymentInfoDTO paymentInfo;
    private AcademicInfoDTO academicInfo;
    private ProgressInfoDTO progressInfo;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private Long userId;
    private String username;
    private LocalDateTime enrollmentDate;
    private String enrollmentType;
    private String enrollmentMode;
    private String attendanceStatus;
    private Integer attendancePercentage;
    private LocalDateTime lastActivityDate;
}

@Data
public class CourseInfoDTO {
    private Long courseId;
    private String courseTitle;
    private String courseCode;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime completionDate;
    private Integer creditsEarned;
    private Integer totalCredits;
}

@Data
public class EnrollmentStatusDTO {
    private String status;
    private Double progressPercentage;
    private Double grade;
    private String gradeLetter;
    private Set<String> completedModules;
    private Set<String> completedLessons;
    private Set<String> pendingModules;
    private Set<String> pendingLessons;
    private Set<String> failedModules;
    private Set<String> failedLessons;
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
public class AcademicInfoDTO {
    private String academicTerm;
    private String academicYear;
    private String academicProgram;
    private String academicLevel;
    private String academicTrack;
    private String academicFocus;
    private String academicSpecialization;
    private String academicConcentration;
    private String academicMinor;
    private String academicElectives;
    private String academicRequirements;
    private String academicCredits;
    private String academicGPA;
    private String academicCGPA;
}

@Data
public class ProgressInfoDTO {
    private String instructorName;
    private String instructorEmail;
    private String instructorId;
    private String cohortName;
    private String cohortCode;
    private String section;
    private String classroom;
    private String campus;
    private String location;
    private String notes;
    private String instructorNotes;
    private String advisorNotes;
    private String studentNotes;
}

@Data
public class MetadataDTO {
    private String externalId;
    private String externalSource;
    private String externalUrl;
    private String ipAddress;
    private String userAgent;
    private String deviceInfo;
    private String locationInfo;
    private String timezone;
    private String language;
    private String currency;
    private String auditTrail;
}
