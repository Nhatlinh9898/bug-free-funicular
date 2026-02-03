package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Set;

@Data
public class GradeDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private ScoreDTO score;
    private GradeScaleDTO gradeScale;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private Long studentId;
    private String studentName;
    private Long courseId;
    private String courseTitle;
    private Long assessmentId;
    private String assessmentTitle;
    private LocalDateTime gradedDate;
    private String grader;
    private String status;
    private String semester;
    private String academicYear;
}

@Data
public class ScoreDTO {
    private Double totalScore;
    private Double obtainedScore;
    private Double percentage;
    private String grade;
    private String gradeLetter;
    private String gradeDescription;
    private Set<ScoreDetailDTO> scoreDetails;
}

@Data
public class ScoreDetailDTO {
    private String component;
    private Double maxScore;
    private Double obtainedScore;
    private Double weight;
    private String feedback;
    private String graderComments;
}

@Data
public class GradeScaleDTO {
    private String scaleType;
    private String scaleDescription;
    private Double minScore;
    private Double maxScore;
    private Set<GradeRangeDTO> gradeRanges;
}

@Data
public class GradeRangeDTO {
    private String grade;
    private String gradeLetter;
    private Double minPercentage;
    private Double maxPercentage;
    private String description;
    private String gpaEquivalent;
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
}
