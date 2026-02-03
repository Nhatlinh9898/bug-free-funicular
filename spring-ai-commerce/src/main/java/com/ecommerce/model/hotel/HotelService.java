package com.ecommerce.model.hotel;

import com.ecommerce.model.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "hotel_services")
public class HotelService extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hotel_id", nullable = false)
    private Hotel hotel;
    
    @Column(nullable = false)
    private String name;
    
    private String description;
    
    @Column(nullable = false)
    private BigDecimal price;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ServiceType serviceType;
    
    private boolean isAvailable = true;
    private String imageUrl;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id")
    private HotelReservation reservation;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_reservation_id")
    private RoomReservation roomReservation;
    
    private Integer quantity = 1;
    private BigDecimal totalAmount;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ServiceStatus status = ServiceStatus.REQUESTED;
    
    private LocalDateTime requestedTime = LocalDateTime.now();
    private LocalDateTime fulfilledTime;
    private String notes;
    
    public enum ServiceType {
        ROOM_SERVICE,
        LAUNDRY,
        SPA,
        TRANSPORTATION,
        TOUR,
        RENTAL,
        OTHER
    }
    
    public enum ServiceStatus {
        REQUESTED,
        IN_PROGRESS,
        COMPLETED,
        CANCELLED,
        DECLINED
    }
}
