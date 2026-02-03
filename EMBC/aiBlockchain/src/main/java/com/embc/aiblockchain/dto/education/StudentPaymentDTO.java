package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class StudentPaymentDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private PaymentInfoDTO paymentInfo;
    private FinancialInfoDTO financialInfo;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private Long studentId;
    private String studentName;
    private String studentIdNumber;
    private String semester;
    private String academicYear;
    private String paymentType;
    private String paymentStatus;
    private LocalDateTime paymentDate;
}

@Data
public class PaymentInfoDTO {
    private String paymentNumber;
    private String paymentMethod;
    private String paymentStatus;
    private Double amount;
    private String currency;
    private LocalDateTime paymentDate;
    private LocalDateTime dueDate;
    private String referenceNumber;
    private String paymentDescription;
    private Set<PaymentDetailDTO> paymentDetails;
}

@Data
public class PaymentDetailDTO {
    private String type;
    private Double amount;
    private String description;
    private String category;
    private String status;
    private LocalDateTime date;
    private String reference;
}

@Data
public class FinancialInfoDTO {
    private Double totalTuition;
    private Double paidAmount;
    private Double remainingAmount;
    private Double scholarshipAmount;
    private Double loanAmount;
    private Double grantAmount;
    private Double discountAmount;
    private Double lateFee;
    private Double processingFee;
    private Double otherFees;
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
    private String paymentMode;
    private String paymentFormat;
    private String paymentType;
}
