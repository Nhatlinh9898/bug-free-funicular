package com.embc.aiblockchain.model.education;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "activity_registrations")
public class ActivityRegistration extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "activity_id", nullable = false)
    private ExtracurricularActivity activity;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;
    
    @Column(name = "registration_date", nullable = false)
    private LocalDateTime registrationDate = LocalDateTime.now();
    
    @Enumerated(EnumType.STRING)
    private RegistrationStatus status = RegistrationStatus.PENDING;
    
    @Column(name = "payment_status")
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;
    
    @Column(name = "amount_paid", precision = 10, scale = 2)
    private BigDecimal amountPaid = BigDecimal.ZERO;
    
    @Column(name = "payment_date")
    private LocalDateTime paymentDate;
    
    @Column(name = "payment_reference")
    private String paymentReference;
    
    @Column(name = "parent_consent")
    private Boolean parentConsent = false;
    
    @Column(name = "parent_consent_date")
    private LocalDateTime parentConsentDate;
    
    @Column(name = "parent_consent_by")
    private String parentConsentBy;
    
    @Column(columnDefinition = "TEXT")
    private String notes;
    
    @Column(name = "checked_in")
    private Boolean checkedIn = false;
    
    @Column(name = "check_in_time")
    private LocalDateTime checkInTime;
    
    @Column(name = "checked_out")
    private Boolean checkedOut = false;
    
    @Column(name = "check_out_time")
    private LocalDateTime checkOutTime;
    
    @Column(columnDefinition = "TEXT")
    private String feedback;
    
    @Column(name = "feedback_rating")
    private Integer feedbackRating;
    
    public enum RegistrationStatus {
        PENDING, APPROVED, REJECTED, CANCELLED, COMPLETED
    }
    
    public enum PaymentStatus {
        PENDING, PARTIAL, PAID, REFUNDED, CANCELLED
    }
}
