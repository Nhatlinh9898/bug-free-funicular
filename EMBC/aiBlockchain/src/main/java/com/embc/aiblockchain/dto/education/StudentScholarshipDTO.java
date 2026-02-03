package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class StudentScholarshipDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private ScholarshipInfoDTO scholarshipInfo;
    private PaymentDTO payment;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private Long studentId;
    private String studentName;
    private String studentIdNumber;
    private String semester;
    private String academicYear;
    private String scholarshipType;
    private String scholarshipStatus;
    private LocalDateTime scholarshipDate;
}

@Data
public class ScholarshipInfoDTO {
    private String scholarshipId;
    private String scholarshipName;
    private String scholarshipDescription;
    private String scholarshipCategory;
    private String scholarshipType;
    private Double scholarshipAmount;
    private String scholarshipCurrency;
    private String scholarshipProvider;
    private String scholarshipCriteria;
    private String scholarshipCriteriaUrl;
    private String scholarshipApplicationUrl;
    private LocalDateTime scholarshipStartDate;
    private LocalDateTime scholarshipEndDate;
    private Set<String> scholarshipRequirements;
    private Set<String> scholarshipDocuments;
}

@Data
public class PaymentDTO {
    private String paymentId;
    private String paymentType;
    private String paymentStatus;
    private Double amount;
    private String currency;
    private LocalDateTime paymentDate;
    private LocalDateTime dueDate;
    private String paymentMethod;
    private String paymentReference;
    private String paymentDescription;
    private Set<String> paymentDocuments;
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
    private String scholarshipType;
    private String scholarshipCategory;
    private String scholarshipStatus;
}
