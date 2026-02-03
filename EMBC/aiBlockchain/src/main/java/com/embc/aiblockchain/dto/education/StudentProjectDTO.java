package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class StudentProjectDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private ProjectInfoDTO projectInfo;
    private EvaluationDTO evaluation;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private Long studentId;
    private String studentName;
    private String studentIdNumber;
    private String semester;
    private String academicYear;
    private String projectType;
    private String projectStatus;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
}

@Data
public class ProjectInfoDTO {
    private String projectId;
    private String projectName;
    private String projectDescription;
    private String projectCategory;
    private String projectType;
    private String projectScope;
    private String projectObjective;
    private String projectOutcome;
    private String projectMethodology;
    private String projectTechnology;
    private Set<String> projectKeywords;
    private Set<String> projectTeam;
    private Set<String> projectAdvisors;
    private Set<String> projectCollaborators;
}

@Data
public class EvaluationDTO {
    private Double overallScore;
    private String overallGrade;
    private String overallFeedback;
    private Set<EvaluationDetailDTO> evaluations;
}

@Data
public class EvaluationDetailDTO {
    private String evaluationId;
    private String evaluationType;
    private String evaluationMethod;
    private Double score;
    private String grade;
    private String feedback;
    private String strengths;
    private String areasForImprovement;
    private LocalDateTime evaluationDate;
    private String evaluator;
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
    private String projectType;
    private String projectCategory;
    private String projectStatus;
}
