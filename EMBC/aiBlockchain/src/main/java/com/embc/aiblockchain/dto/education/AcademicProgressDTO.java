package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class AcademicProgressDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private CourseProgressDTO courseProgress;
    private GradeProgressDTO gradeProgress;
    private AcademicStandingDTO academicStanding;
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
    private LocalDateTime startDate;
    private LocalDateTime endDate;
}

@Data
public class CourseProgressDTO {
    private Integer totalCredits;
    private Integer completedCredits;
    private Integer remainingCredits;
    private Integer numberOfCourses;
    private Integer completedCourses;
    private Integer remainingCourses;
    private Double completionRate;
    private Set<CourseDTO> currentCourses;
    private Set<CourseDTO> completedCourses;
    private Set<CourseDTO> failedCourses;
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
    private Double grade;
    private String gradeLetter;
}

@Data
public class GradeProgressDTO {
    private Double overallGPA;
    private Double majorGPA;
    private Double cumulativeGPA;
    private Double semesterGPA;
    private Double currentTermGPA;
    private Set<GradeComponentDTO> gradeComponents;
}

@Data
public class GradeComponentDTO {
    private String component;
    private Double maxScore;
    private Double obtainedScore;
    private Double weight;
    private String grade;
    private String gradeLetter;
    private String feedback;
}

@Data
public class AcademicStandingDTO {
    private String academicStanding;
    private String academicStatus;
    private String academicProgress;
    private String academicPerformance;
    private String academicStandingReason;
    private LocalDateTime standingStartDate;
    private LocalDateTime standingEndDate;
    private String standingUpdatedBy;
    private LocalDateTime standingUpdatedDate;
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
    private String progressType;
    private String progressCategory;
}
