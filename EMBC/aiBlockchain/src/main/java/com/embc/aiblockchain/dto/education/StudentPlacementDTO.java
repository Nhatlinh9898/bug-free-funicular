package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class StudentPlacementDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private PlacementInfoDTO placementInfo;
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
    private String placementType;
    private String placementStatus;
    private LocalDateTime placementDate;
}

@Data
public class PlacementInfoDTO {
    private String placementId;
    private String company;
    private String department;
    private String position;
    private String location;
    private String salary;
    private String benefits;
    private String responsibilities;
    private String requirements;
    private String hiringManager;
    private String hiringManagerEmail;
    private String hiringManagerPhone;
    private String contractType;
    private String contractDuration;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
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
    private String placementType;
    private String placementCategory;
    private String placementStatus;
}
