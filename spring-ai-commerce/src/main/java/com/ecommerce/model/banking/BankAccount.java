package com.ecommerce.model.banking;

import com.ecommerce.model.BaseEntity;
import com.ecommerce.model.user.User;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "bank_accounts")
public class BankAccount extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(unique = true, nullable = false)
    private String accountNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountType accountType;
    
    @Column(nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;
    
    @Column(nullable = false, length = 3)
    private String currency = "USD";
    
    @Column(name = "is_active")
    private boolean isActive = true;
    
    public enum AccountType {
        SAVINGS,
        CHECKING,
        CREDIT,
        LOAN,
        INVESTMENT
    }
}
