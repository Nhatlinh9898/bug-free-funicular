package com.embc.aiblockchain.model.inventory;

import lombok.Data;
import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "inventory_items")
public class InventoryItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String sku;
    
    @Column(nullable = false)
    private String name;
    
    private String description;
    
    @Column(nullable = false)
    private String category;
    
    @Column(name = "unit_of_measure", nullable = false)
    private String unitOfMeasure;
    
    @Column(name = "unit_price", nullable = false, precision = 19, scale = 4)
    private BigDecimal unitPrice;
    
    @Column(name = "current_quantity", nullable = false)
    private Integer currentQuantity = 0;
    
    @Column(name = "minimum_quantity")
    private Integer minimumQuantity = 10; // Default minimum quantity
    
    @Column(name = "reorder_level")
    private Integer reorderLevel = 20; // Default reorder level
    
    private String location;
    
    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Version
    private Long version;
    
    @PrePersist
    @PreUpdate
    public void prePersist() {
        this.lastUpdated = LocalDateTime.now();
    }
}
