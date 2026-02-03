package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class StudentActivityDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private AcademicActivityDTO academicActivity;
    private CoCurricularActivityDTO coCurricularActivity;
    private SocialActivityDTO socialActivity;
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
    private LocalDateTime activityDate;
}

@Data
public class AcademicActivityDTO {
    private Set<AcademicActivityDetailDTO> academicActivities;
    private Integer totalAcademicActivities;
    private Integer completedAcademicActivities;
    private Double academicActivityHours;
    private String academicActivityStatus;
}

@Data
public class AcademicActivityDetailDTO {
    private String activityCode;
    private String activityName;
    private String activityType;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer durationHours;
    private String status;
    private String description;
    private String location;
}

@Data
public class CoCurricularActivityDTO {
    private Set<CoCurricularActivityDetailDTO> coCurricularActivities;
    private Integer totalCoCurricularActivities;
    private Integer completedCoCurricularActivities;
    private Double coCurricularActivityHours;
    private String coCurricularActivityStatus;
}

@Data
public class CoCurricularActivityDetailDTO {
    private String activityCode;
    private String activityName;
    private String activityType;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer durationHours;
    private String status;
    private String description;
    private String location;
    private String organization;
}

@Data
public class SocialActivityDTO {
    private Set<SocialActivityDetailDTO> socialActivities;
    private Integer totalSocialActivities;
    private Integer completedSocialActivities;
    private Double socialActivityHours;
    private String socialActivityStatus;
}

@Data
public class SocialActivityDetailDTO {
    private String activityCode;
    private String activityName;
    private String activityType;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer durationHours;
    private String status;
    private String description;
    private String location;
    private String organization;
    private String communityImpact;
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
    private String activityType;
    private String activityCategory;
    private String activityStatus;
}
