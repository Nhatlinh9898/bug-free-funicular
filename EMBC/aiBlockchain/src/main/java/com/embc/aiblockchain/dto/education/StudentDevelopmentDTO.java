package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class StudentDevelopmentDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private AcademicDevelopmentDTO academicDevelopment;
    private ProfessionalDevelopmentDTO professionalDevelopment;
    private PersonalDevelopmentDTO personalDevelopment;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private Long studentId;
    private String studentName;
    private String studentIdNumber;
    private String semester;
    private String academicYear;
    private String developmentType;
    private String developmentStatus;
    private LocalDateTime developmentDate;
}

@Data
public class AcademicDevelopmentDTO {
    private Set<AcademicDevelopmentDetailDTO> developments;
    private Integer totalDevelopments;
    private String overallStatus;
    private String developmentPlan;
    private String progress;
}

@Data
public class AcademicDevelopmentDetailDTO {
    private String developmentId;
    private String developmentType;
    private String developmentMethod;
    private String status;
    private String description;
    private String goals;
    private String achievements;
    private String challenges;
}

@Data
public class ProfessionalDevelopmentDTO {
    private Set<ProfessionalDevelopmentDetailDTO> developments;
    private Integer totalDevelopments;
    private String overallStatus;
    private String developmentPlan;
    private String progress;
}

@Data
public class ProfessionalDevelopmentDetailDTO {
    private String developmentId;
    private String developmentType;
    private String developmentMethod;
    private String status;
    private String description;
    private String goals;
    private String achievements;
    private String challenges;
}

@Data
public class PersonalDevelopmentDTO {
    private Set<PersonalDevelopmentDetailDTO> developments;
    private Integer totalDevelopments;
    private String overallStatus;
    private String developmentPlan;
    private String progress;
}

@Data
public class PersonalDevelopmentDetailDTO {
    private String developmentId;
    private String developmentType;
    private String developmentMethod;
    private String status;
    private String description;
    private String goals;
    private String achievements;
    private String challenges;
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
    private String developmentType;
    private String developmentCategory;
    private String developmentStatus;
}
