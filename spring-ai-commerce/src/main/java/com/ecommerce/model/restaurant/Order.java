package com.ecommerce.model.restaurant;

import com.ecommerce.model.BaseEntity;
import com.ecommerce.model.user.User;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "orders")
public class Order extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id")
    private Reservation reservation;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id")
    private Table table;
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<OrderItem> items = new HashSet<>();
    
    @Column(nullable = false)
    private LocalDateTime orderTime = LocalDateTime.now();
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.RECEIVED;
    
    private String specialInstructions;
    
    @Column(nullable = false)
    private BigDecimal subtotal = BigDecimal.ZERO;
    
    @Column(nullable = false)
    private BigDecimal tax = BigDecimal.ZERO;
    
    @Column(nullable = false)
    private BigDecimal serviceCharge = BigDecimal.ZERO;
    
    @Column(nullable = false)
    private BigDecimal total = BigDecimal.ZERO;
    
    private String paymentMethod;
    private String paymentStatus;
    
    public enum OrderStatus {
        RECEIVED,
        CONFIRMED,
        PREPARING,
        READY_FOR_SERVING,
        SERVED,
        COMPLETED,
        CANCELLED
    }
}
