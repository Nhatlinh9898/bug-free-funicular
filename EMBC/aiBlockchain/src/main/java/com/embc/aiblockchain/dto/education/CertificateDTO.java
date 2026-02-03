package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Set;

@Data
public class CertificateDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private AchievementDTO achievement;
    private VerificationDTO verification;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private String certificateNumber;
    private String title;
    private String description;
    private String type;
    private LocalDateTime issueDate;
    private LocalDateTime expirationDate;
    private String status;
    private String templateId;
    private String templateVersion;
    private String certificateUrl;
    private String thumbnailUrl;
}

@Data
public class AchievementDTO {
    private String achievementType;
    private String achievementName;
    private String achievementDescription;
    private String programName;
    private String programCode;
    private String programType;
    private Double creditsEarned;
    private Double totalCredits;
    private Double gpa;
    private String grade;
    private Set<String> completedCourses;
    private Set<String> completedModules;
    private Set<String> completedAssessments;
    private Set<String> completedRequirements;
}

@Data
public class VerificationDTO {
    private String verificationCode;
    private String verificationUrl;
    private String qrCode;
    private String blockchainAddress;
    private String blockchainTransactionId;
    private LocalDateTime verificationDate;
    private String verifiedBy;
    private String verificationStatus;
    private String verificationMessage;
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
    private String issuerId;
    private String issuerName;
    private String issuerLogo;
    private String issuerContact;
}
