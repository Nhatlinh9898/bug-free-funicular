package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class StudentResearchDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private ResearchInfoDTO researchInfo;
    private PublicationDTO publication;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private Long studentId;
    private String studentName;
    private String studentIdNumber;
    private String semester;
    private String academicYear;
    private String researchType;
    private String researchStatus;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
}

@Data
public class ResearchInfoDTO {
    private String researchId;
    private String title;
    private String description;
    private String category;
    private String field;
    private String methodology;
    private String objectives;
    private String outcomes;
    private String budget;
    private String fundingSource;
    private Set<String> collaborators;
    private Set<String> advisors;
    private Set<String> keywords;
}

@Data
public class PublicationDTO {
    private Set<PublicationDetailDTO> publications;
    private Integer totalPublications;
    private Double impactFactor;
    private String publicationStatus;
    private String publicationType;
}

@Data
public class PublicationDetailDTO {
    private String publicationId;
    private String title;
    private String journal;
    private String conference;
    private String volume;
    private String issue;
    private String pages;
    private String doi;
    private String isbn;
    private String issn;
    private LocalDateTime publicationDate;
    private Set<String> authors;
    private String impactFactor;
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
    private String researchType;
    private String researchCategory;
    private String researchStatus;
}
