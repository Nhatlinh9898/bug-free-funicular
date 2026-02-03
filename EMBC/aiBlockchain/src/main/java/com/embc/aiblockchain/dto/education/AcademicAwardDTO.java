package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class AcademicAwardDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private AwardInfoDTO awardInfo;
    private AchievementDTO achievement;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private Long studentId;
    private String studentName;
    private String studentIdNumber;
    private String semester;
    private String academicYear;
    private String awardType;
    private String awardStatus;
    private LocalDateTime awardDate;
}

@Data
public class AwardInfoDTO {
    private String awardId;
    private String awardName;
    private String awardDescription;
    private String awardCategory;
    private String awardLevel;
    private String awardingBody;
    private String awardCriteria;
    private String awardCriteriaUrl;
    private String awardLogo;
    private String awardCertificate;
    private LocalDateTime awardDate;
    private LocalDateTime awardExpiryDate;
}

@Data
public class AchievementDTO {
    private String achievementId;
    private String achievementName;
    private String achievementDescription;
    private String achievementCategory;
    private String achievementLevel;
    private String achievementCriteria;
    private String achievementCriteriaUrl;
    private String achievementLogo;
    private String achievementCertificate;
    private LocalDateTime achievementDate;
    private LocalDateTime achievementExpiryDate;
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
    private String awardType;
    private String awardCategory;
    private String awardStatus;
}
