package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class TranscriptDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private AcademicInfoDTO academicInfo;
    private CourseInfoDTO courseInfo;
    private GradeInfoDTO gradeInfo;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private Long studentId;
    private String studentName;
    private String studentIdNumber;
    private String program;
    private String programType;
    private String academicYear;
    private String semester;
    private String status;
    private LocalDateTime issuedDate;
    private String type;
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
    private String graduationStatus;
}

@Data
public class CourseInfoDTO {
    private List<CourseDTO> courses;
    private Double totalCredits;
    private Double completedCredits;
    private Integer numberOfCourses;
    private Integer numberOfCompletedCourses;
    private Double averageGrade;
}

@Data
public class CourseDTO {
    private String courseCode;
    private String courseTitle;
    private Integer credits;
    private String grade;
    private Double gpa;
    private String status;
    private String semester;
    private String academicYear;
    private String instructor;
}

@Data
public class GradeInfoDTO {
    private Double overallGPA;
    private Double majorGPA;
    private Double cumulativeGPA;
    private Double semesterGPA;
    private Set<String> honors;
    private Set<String> awards;
    private Set<String> distinctions;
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
    private String issuer;
    private String verificationCode;
    private String verificationUrl;
}
