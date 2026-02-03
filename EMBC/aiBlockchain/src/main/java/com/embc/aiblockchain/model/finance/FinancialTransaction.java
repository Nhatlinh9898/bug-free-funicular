package com.embc.aiblockchain.model.finance;

import com.embc.aiblockchain.model.User;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "financial_transactions")
public class FinancialTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;
    
    @Column(name = "posting_date", nullable = false)
    private LocalDate postingDate;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType transactionType;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private Account account;
    
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;
    
    @Column(name = "reference_number")
    private String referenceNumber;
    
    @Column(length = 500)
    private String description;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "is_reconciled")
    private Boolean isReconciled = false;
    
    @PrePersist
    protected void onCreate() {
        if (this.transactionDate == null) {
            this.transactionDate = LocalDate.now();
        }
        if (this.postingDate == null) {
            this.postingDate = LocalDate.now();
        }
        this.createdAt = LocalDateTime.now();
    }
    
    public enum TransactionType {
        // Thu
        REVENUE,            // Doanh thu bán hàng
        INTEREST_INCOME,    // Tiền lãi
        OTHER_INCOME,       // Thu nhập khác
        
        // Chi
        COST_OF_GOODS_SOLD, // Giá vốn hàng bán
        SALARY_EXPENSE,     // Chi phí lương
        RENT_EXPENSE,       // Chi phí thuê mặt bằng
        UTILITY_EXPENSE,    // Chi phí điện nước
        TAX_EXPENSE,        // Thuế
        INTEREST_EXPENSE,   // Chi phí lãi vay
        OTHER_EXPENSE,      // Chi phí khác
        
        // Tài sản
        ASSET_PURCHASE,     // Mua tài sản
        ASSET_DEPRECIATION, // Khấu hao tài sản
        
        // Nợ phải trả
        LOAN_RECEIVED,      // Vay ngân hàng
        LOAN_REPAYMENT,     // Trả nợ vay
        
        // Vốn chủ sở hữu
        CAPITAL_CONTRIBUTION,// Góp vốn
        DIVIDEND_PAID,       // Chi trả cổ tức
        
        // Điều chỉnh
        ADJUSTMENT          // Điều chỉnh kế toán
    }
}
