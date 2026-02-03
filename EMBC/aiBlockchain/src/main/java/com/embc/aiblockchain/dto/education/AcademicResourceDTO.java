package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class AcademicResourceDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private ResourceInfoDTO resourceInfo;
    private AccessInfoDTO accessInfo;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private Long resourceId;
    private String resourceCode;
    private String resourceName;
    private String resourceType;
    private String resourceCategory;
    private String status;
    private LocalDateTime createdDate;
}

@Data
public class ResourceInfoDTO {
    private String description;
    private String format;
    private String language;
    private String copyright;
    private String license;
    private String publisher;
    private LocalDateTime publicationDate;
    private Set<String> authors;
    private Set<String> tags;
    private Set<String> subjects;
}

@Data
public class AccessInfoDTO {
    private String accessType;
    private String accessLevel;
    private LocalDateTime accessStartDate;
    private LocalDateTime accessEndDate;
    private Integer maxViews;
    private Integer maxDownloads;
    private Set<String> allowedRoles;
    private Set<String> allowedGroups;
    private String accessCode;
    private String accessInstructions;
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
    private String resourceType;
    private String resourceCategory;
    private String resourceStatus;
}
