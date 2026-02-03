package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Set;

@Data
public class AssessmentDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private AssessmentTypeDTO type;
    private ScoringDTO scoring;
    private FeedbackDTO feedback;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private String title;
    private String description;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String status;
    private String assessmentType;
    private Integer maxAttempts;
    private Integer timeLimitMinutes;
    private Double passingScore;
    private String difficultyLevel;
    private Set<String> tags;
}

@Data
public class AssessmentTypeDTO {
    private String type;
    private String category;
    private String format;
    private String purpose;
    private String methodology;
    private String evaluationCriteria;
    private String gradingScale;
    private String feedbackType;
    private String deliveryMethod;
}

@Data
public class ScoringDTO {
    private Double totalScore;
    private Double obtainedScore;
    private Double percentage;
    private String grade;
    private String gradeLetter;
    private String feedback;
    private Set<ScoreDetailDTO> scoreDetails;
}

@Data
public class ScoreDetailDTO {
    private String questionId;
    private String questionText;
    private Double maxScore;
    private Double obtainedScore;
    private String feedback;
    private String correctAnswer;
    private String studentAnswer;
}

@Data
public class FeedbackDTO {
    private String overallFeedback;
    private String instructorFeedback;
    private String peerFeedback;
    private String selfAssessment;
    private Set<String> strengths;
    private Set<String> areasForImprovement;
    private Set<String> recommendations;
    private LocalDateTime feedbackDate;
    private String feedbackProvider;
}

@Data
public class MetadataDTO {
    private String createdBy;
    private LocalDateTime createdAt;
    private String updatedBy;
    private LocalDateTime updatedAt;
    private String version;
    private String externalId;
    private String externalSource;
    private String auditTrail;
}
