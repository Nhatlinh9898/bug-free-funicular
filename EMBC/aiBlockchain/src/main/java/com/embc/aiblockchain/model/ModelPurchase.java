package com.embc.aiblockchain.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import javax.persistence.*;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.PastOrPresent;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "model_purchases",
    indexes = {
        @Index(name = "idx_purchase_transaction_hash", columnList = "transaction_hash", unique = true),
        @Index(name = "idx_purchase_model_buyer", columnList = "model_id, buyer_id"),
        @Index(name = "idx_purchase_buyer", columnList = "buyer_id")
    }
)
public class ModelPurchase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Size(max = 66) // Standard Ethereum transaction hash length
    @Column(name = "transaction_hash", nullable = false, unique = true, length = 66)
    private String transactionHash;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    @Digits(integer = 19, fraction = 8)
    @Column(nullable = false, precision = 19, scale = 8)
    private BigDecimal price;

    @PastOrPresent
    @Column(name = "purchase_date", nullable = false, updatable = false)
    private LocalDateTime purchaseDate = LocalDateTime.now();

    @JsonBackReference("model-purchases")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "model_id", nullable = false, foreignKey = @ForeignKey(name = "fk_purchase_model"))
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private AIModel model;

    @JsonBackReference("user-purchases")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id", nullable = false, foreignKey = @ForeignKey(name = "fk_purchase_buyer"))
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User buyer;

    @Enumerated(EnumType.STRING)
    @Column(name = "license_type", length = 20, nullable = false)
    private LicenseType licenseType = LicenseType.STANDARD;
    
    @Column(name = "expiry_date")
    private LocalDateTime expiryDate;
    
    @Column(name = "is_active", nullable = false)
    private boolean active = true;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    @PrePersist
    protected void onCreate() {
        this.purchaseDate = LocalDateTime.now();
        this.createdAt = this.purchaseDate;
        this.updatedAt = this.purchaseDate;
        
        // Set default expiry date based on license type
        if (this.expiryDate == null) {
            switch (this.licenseType) {
                case STANDARD:
                    this.expiryDate = this.purchaseDate.plusYears(1);
                    break;
                case EXTENDED:
                    this.expiryDate = this.purchaseDate.plusYears(3);
                    break;
                case LIFETIME:
                    // No expiry for lifetime license
                    break;
                default:
                    this.expiryDate = this.purchaseDate.plusYears(1);
            }
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    public boolean isExpired() {
        if (this.licenseType == LicenseType.LIFETIME) {
            return false;
        }
        return this.expiryDate != null && this.expiryDate.isBefore(LocalDateTime.now());
    }

    public enum LicenseType {
        STANDARD(1),    // 1 year license
        EXTENDED(3),    // 3 years license
        LIFETIME(-1);   // Lifetime access
        
        private final int years;
        
        LicenseType(int years) {
            this.years = years;
        }
        
        public int getYears() {
            return years;
        }
    }
}
