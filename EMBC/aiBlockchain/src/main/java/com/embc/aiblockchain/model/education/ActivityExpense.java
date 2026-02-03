package com.embc.aiblockchain.model.education;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "activity_expenses")
public class ActivityExpense extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "activity_id", nullable = false)
    private ExtracurricularActivity activity;
    
    @Column(nullable = false)
    private String description;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;
    
    @Column(name = "expense_date", nullable = false)
    private LocalDate expenseDate = LocalDate.now();
    
    @Enumerated(EnumType.STRING)
    @Column(name = "expense_type", nullable = false)
    private ExpenseType expenseType;
    
    @Column(name = "payment_method")
    private String paymentMethod;
    
    @Column(name = "receipt_number")
    private String receiptNumber;
    
    @Column(name = "approved_by")
    private String approvedBy;
    
    @Column(name = "approved_at")
    private LocalDateTime approvedAt;
    
    @Column(columnDefinition = "TEXT")
    private String notes;
    
    @Column(name = "is_reimbursable")
    private boolean isReimbursable = false;
    
    @Column(name = "reimbursement_status")
    @Enumerated(EnumType.STRING)
    private ReimbursementStatus reimbursementStatus = ReimbursementStatus.NOT_APPLICABLE;
    
    @Column(name = "reimbursement_amount", precision = 10, scale = 2)
    private BigDecimal reimbursementAmount = BigDecimal.ZERO;
    
    @Column(name = "reimbursement_date")
    private LocalDate reimbursementDate;
    
    public enum ExpenseType {
        VENUE_RENTAL, EQUIPMENT, MATERIALS, TRANSPORTATION, 
        FOOD, ACCOMMODATION, PRINTING, ADVERTISING, PRIZES, 
        STAFF_COSTS, MISCELLANEOUS
    }
    
    public enum ReimbursementStatus {
        NOT_APPLICABLE, PENDING, APPROVED, REJECTED, PAID
    }
}
