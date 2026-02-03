package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class AcademicRecordDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private AcademicProgressDTO progress;
    private AchievementDTO achievements;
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
public class AcademicProgressDTO {
    private Double overallGPA;
    private Double majorGPA;
    private Double cumulativeGPA;
    private Integer totalCredits;
    private Integer completedCredits;
    private Integer remainingCredits;
    private Integer numberOfCourses;
    private Integer completedCourses;
    private Integer remainingCourses;
    private String academicStanding;
    private String academicStatus;
    private Set<String> currentCourses;
    private Set<String> completedCourses;
    private Set<String> failedCourses;
}

@Data
public class AchievementDTO {
    private Set<AwardDTO> awards;
    private Set<HonorDTO> honors;
    private Set<DistinctionDTO> distinctions;
    private Set<ScholarshipDTO> scholarships;
    private Set<PublicationDTO> publications;
    private Set<ProjectDTO> projects;
}

@Data
public class AwardDTO {
    private String name;
    private String description;
    private LocalDateTime dateReceived;
    private String awardingBody;
    private String category;
    private String type;
    private String level;
}

@Data
public class HonorDTO {
    private String name;
    private String description;
    private LocalDateTime dateReceived;
    private String awardingBody;
    private String category;
    private String type;
    private Double gpaRequirement;
}

@Data
public class DistinctionDTO {
    private String name;
    private String description;
    private LocalDateTime dateReceived;
    private String awardingBody;
    private String category;
    private String type;
    private String criteria;
}

@Data
public class ScholarshipDTO {
    private String name;
    private String description;
    private Double amount;
    private String type;
    private String category;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String status;
}

@Data
public class PublicationDTO {
    private String title;
    private String description;
    private String publicationType;
    private String journal;
    private String volume;
    private String issue;
    private String pages;
    private LocalDateTime publicationDate;
    private String doi;
}

@Data
public class ProjectDTO {
    private String title;
    private String description;
    private String type;
    private String category;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String status;
    private String supervisor;
    private String teamMembers;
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
    private String verificationCode;
    private String verificationUrl;
}
