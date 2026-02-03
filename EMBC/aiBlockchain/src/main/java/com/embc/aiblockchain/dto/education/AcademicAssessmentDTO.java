package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class AcademicAssessmentDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private AssessmentInfoDTO assessmentInfo;
    private EvaluationDTO evaluation;
    private FeedbackDTO feedback;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private Long studentId;
    private String studentName;
    private String studentIdNumber;
    private String semester;
    private String academicYear;
    private String assessmentType;
    private String assessmentStatus;
    private LocalDateTime assessmentDate;
}

@Data
public class AssessmentInfoDTO {
    private Set<AssessmentDetailDTO> assessments;
    private Integer totalAssessments;
    private Double averageScore;
    private String overallStatus;
    private String assessmentMethod;
}

@Data
public class AssessmentDetailDTO {
    private String assessmentId;
    private String assessmentTitle;
    private String assessmentType;
    private String assessmentMethod;
    private Double score;
    private String grade;
    private String gradeLetter;
    private String status;
    private String description;
}

@Data
public class EvaluationDTO {
    private Set<EvaluationDetailDTO> evaluations;
    private Integer totalEvaluations;
    private Double averageScore;
    private String overallStatus;
    private String evaluationMethod;
}

@Data
public class EvaluationDetailDTO {
    private String evaluationId;
    private String evaluationTitle;
    private String evaluationType;
    private String evaluationMethod;
    private Double score;
    private String grade;
    private String gradeLetter;
    private String status;
    private String description;
}

@Data
public class FeedbackDTO {
    private Set<FeedbackDetailDTO> feedbacks;
    private Integer totalFeedbacks;
    private String overallFeedback;
    private String strengths;
    private String areasForImprovement;
    private String recommendations;
}

@Data
public class FeedbackDetailDTO {
    private String feedbackId;
    private String feedbackType;
    private String feedbackMethod;
    private String feedback;
    private String strengths;
    private String areasForImprovement;
    private String recommendations;
    private LocalDateTime feedbackDate;
    private String feedbackProvider;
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
    private String assessmentType;
    private String assessmentCategory;
    private String assessmentStatus;
}
