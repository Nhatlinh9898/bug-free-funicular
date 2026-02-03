package com.ecommerce.model.restaurant;

import com.ecommerce.model.BaseEntity;
import com.ecommerce.model.user.User;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashSet;
import java.util.Set;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "restaurant_tables")
public class Table extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;
    
    @Column(nullable = false)
    private String tableNumber;
    
    @Column(nullable = false)
    private Integer capacity;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TableStatus status = TableStatus.AVAILABLE;
    
    private String location; // e.g., "Indoor", "Outdoor", "Bar"
    
    @OneToMany(mappedBy = "table")
    private Set<Reservation> reservations = new HashSet<>();
    
    public enum TableStatus {
        AVAILABLE,
        OCCUPIED,
        RESERVED,
        MAINTENANCE,
        UNAVAILABLE
    }
}
