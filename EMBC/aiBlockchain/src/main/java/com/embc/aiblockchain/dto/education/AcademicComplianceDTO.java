package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class AcademicComplianceDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private ComplianceInfoDTO complianceInfo;
    private AuditDTO audit;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private Long studentId;
    private String studentName;
    private String studentIdNumber;
    private String semester;
    private String academicYear;
    private String complianceType;
    private String complianceStatus;
    private LocalDateTime complianceDate;
}

@Data
public class ComplianceInfoDTO {
    private String complianceId;
    private String complianceName;
    private String complianceDescription;
    private String complianceCategory;
    private String complianceLevel;
    private String complianceCriteria;
    private String complianceCriteriaUrl;
    private String compliancePolicy;
    private String compliancePolicyUrl;
    private String complianceStandard;
    private String complianceStandardUrl;
    private LocalDateTime complianceStartDate;
    private LocalDateTime complianceEndDate;
    private Set<String> complianceRequirements;
    private Set<String> complianceDocuments;
}

@Data
public class AuditDTO {
    private String auditId;
    private String auditName;
    private String auditDescription;
    private String auditType;
    private String auditStatus;
    private LocalDateTime auditDate;
    private LocalDateTime auditDueDate;
    private String auditResult;
    private String auditFindings;
    private String auditRecommendations;
    private Set<String> auditDocuments;
    private Set<String> auditParticipants;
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
    private String complianceType;
    private String complianceCategory;
    private String complianceStatus;
}
