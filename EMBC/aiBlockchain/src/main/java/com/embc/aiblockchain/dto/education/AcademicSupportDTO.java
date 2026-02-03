package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class AcademicSupportDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private AcademicResourceDTO academicResources;
    private AcademicCounselingDTO academicCounseling;
    private AcademicSupportServiceDTO academicSupportServices;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private Long studentId;
    private String studentName;
    private String studentIdNumber;
    private String semester;
    private String academicYear;
    private String supportType;
    private String supportStatus;
    private LocalDateTime supportDate;
}

@Data
public class AcademicResourceDTO {
    private Set<AcademicResourceDetailDTO> resources;
    private Integer totalResources;
    private Integer accessedResources;
    private Double resourceHours;
    private String resourceStatus;
}

@Data
public class AcademicResourceDetailDTO {
    private String resourceCode;
    private String resourceName;
    private String resourceType;
    private String resourceFormat;
    private String resourceLocation;
    private String resourceAccess;
    private String resourceStatus;
    private LocalDateTime lastAccessed;
}

@Data
public class AcademicCounselingDTO {
    private Set<AcademicCounselingDetailDTO> counselingSessions;
    private Integer totalSessions;
    private Integer completedSessions;
    private Double counselingHours;
    private String counselingStatus;
}

@Data
public class AcademicCounselingDetailDTO {
    private String sessionCode;
    private String sessionType;
    private LocalDateTime sessionDate;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String counselor;
    private String topic;
    private String status;
    private String notes;
}

@Data
public class AcademicSupportServiceDTO {
    private Set<AcademicSupportServiceDetailDTO> supportServices;
    private Integer totalServices;
    private Integer accessedServices;
    private Double serviceHours;
    private String serviceStatus;
}

@Data
public class AcademicSupportServiceDetailDTO {
    private String serviceCode;
    private String serviceName;
    private String serviceType;
    private String serviceCategory;
    private String serviceDescription;
    private String serviceStatus;
    private LocalDateTime lastAccessed;
    private String provider;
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
    private String supportType;
    private String supportCategory;
    private String supportStatus;
}
