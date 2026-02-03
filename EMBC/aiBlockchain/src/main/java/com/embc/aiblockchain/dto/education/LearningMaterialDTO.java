package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Set;

@Data
public class LearningMaterialDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private ContentInfoDTO content;
    private AccessControlDTO accessControl;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private String title;
    private String description;
    private String type;
    private String format;
    private LocalDateTime publishedDate;
    private String status;
    private String version;
    private Set<String> tags;
    private String difficultyLevel;
    private Integer estimatedTime;
    private String language;
}

@Data
public class ContentInfoDTO {
    private String contentUrl;
    private String contentType;
    private Long fileSize;
    private String fileExtension;
    private String previewUrl;
    private String thumbnailUrl;
    private String copyrightInfo;
    private String license;
    private Set<String> learningObjectives;
    private Set<String> prerequisites;
    private Set<String> relatedMaterials;
}

@Data
public class AccessControlDTO {
    private String accessType;
    private Set<String> allowedRoles;
    private Set<String> allowedGroups;
    private LocalDateTime accessStartDate;
    private LocalDateTime accessEndDate;
    private Integer maxViews;
    private Boolean requiresAuthentication;
    private Boolean requiresAuthorization;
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
    private String source;
    private String publisher;
    private String lastModified;
}
