package com.embc.aiblockchain.model.finance;

import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "account_code", nullable = false, unique = true, length = 20)
    private String accountCode;
    
    @Column(nullable = false)
    private String name;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false)
    private AccountType accountType;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Account parentAccount;
    
    @Column(precision = 19, scale = 4)
    private BigDecimal balance = BigDecimal.ZERO;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(length = 500)
    private String description;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    public enum AccountType {
        // Tài sản
        CURRENT_ASSET,      // Tài sản ngắn hạn
        FIXED_ASSET,        // Tài sản cố định
        INTANGIBLE_ASSET,   // Tài sản vô hình
        PREPAID_EXPENSE,    // Chi phí trả trước
        
        // Nợ phải trả
        CURRENT_LIABILITY,  // Nợ ngắn hạn
        LONG_TERM_LIABILITY,// Nợ dài hạn
        
        // Vốn chủ sở hữu
        EQUITY,             // Vốn chủ sở hữu
        RETAINED_EARNINGS,  // Lợi nhuận giữ lại
        
        // Doanh thu
        REVENUE,            // Doanh thu
        OTHER_INCOME,       // Thu nhập khác
        
        // Chi phí
        COST_OF_GOODS_SOLD, // Giá vốn hàng bán
        OPERATING_EXPENSE,  // Chi phí hoạt động
        FINANCIAL_EXPENSE,  // Chi phí tài chính
        TAX_EXPENSE,        // Chi phí thuế
        OTHER_EXPENSE       // Chi phí khác
    }
}
