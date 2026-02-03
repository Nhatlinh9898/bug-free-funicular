package com.embc.aiblockchain.model.inventory;

import com.embc.aiblockchain.model.User;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "inventory_transactions")
public class InventoryTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private InventoryItem item;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType transactionType;
    
    @Column(nullable = false)
    private Integer quantity;
    
    @Column(name = "unit_price", precision = 19, scale = 4)
    private BigDecimal unitPrice;
    
    @Column(name = "total_value", precision = 19, scale = 4)
    private BigDecimal totalValue;
    
    @Column(name = "reference_number")
    private String referenceNumber; // PO number, invoice number, etc.
    
    @Column(name = "transaction_date", nullable = false)
    private LocalDateTime transactionDate;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "performed_by")
    private User performedBy;
    
    private String notes;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        this.transactionDate = LocalDateTime.now();
        this.createdAt = LocalDateTime.now();
    }
    
    public enum TransactionType {
        PURCHASE,       // Nhập kho từ nhà cung cấp
        SALE,           // Xuất kho bán hàng
        RETURN,         // Trả hàng từ khách
        ADJUSTMENT,     // Điều chỉnh kho
        LOSS,           // Hàng hư hỏng, mất mát
        TRANSFER_IN,    // Nhập kho từ chuyển khoản
        TRANSFER_OUT,   // Xuất kho để chuyển đi
        PRODUCTION_IN,  // Nhập kho thành phẩm
        PRODUCTION_OUT  // Xuất kho nguyên liệu sản xuất
    }
}
