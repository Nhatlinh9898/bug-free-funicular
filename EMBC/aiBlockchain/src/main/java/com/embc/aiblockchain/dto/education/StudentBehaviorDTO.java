package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class StudentBehaviorDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private BehaviorInfoDTO behaviorInfo;
    private DisciplineDTO discipline;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private Long studentId;
    private String studentName;
    private String studentIdNumber;
    private String semester;
    private String academicYear;
    private String behaviorType;
    private String behaviorStatus;
    private LocalDateTime behaviorDate;
}

@Data
public class BehaviorInfoDTO {
    private String behaviorId;
    private String behaviorName;
    private String behaviorDescription;
    private String behaviorCategory;
    private String behaviorType;
    private String behaviorStatus;
    private String behaviorLocation;
    private String behaviorWitnesses;
    private String behaviorEvidence;
    private LocalDateTime behaviorStartDate;
    private LocalDateTime behaviorEndDate;
    private Set<String> behaviorParticipants;
    private Set<String> behaviorDocuments;
}

@Data
public class DisciplineDTO {
    private String disciplineId;
    private String disciplineName;
    private String disciplineDescription;
    private String disciplineType;
    private String disciplineStatus;
    private String disciplineAction;
    private String disciplineReason;
    private LocalDateTime disciplineDate;
    private LocalDateTime disciplineEndDate;
    private Set<String> disciplineDocuments;
    private Set<String> disciplineParticipants;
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
    private String behaviorType;
    private String behaviorCategory;
    private String behaviorStatus;
}
