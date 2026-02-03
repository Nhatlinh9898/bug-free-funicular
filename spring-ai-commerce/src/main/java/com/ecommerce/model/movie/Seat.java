package com.ecommerce.model.movie;

import com.ecommerce.model.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashSet;
import java.util.Set;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "seats")
public class Seat extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private ScreeningRoom room;
    
    @Column(nullable = false)
    private String seatNumber;
    
    @Column(nullable = false)
    private Integer rowNumber;
    
    @Column(nullable = false)
    private Integer columnNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatType seatType = SeatType.STANDARD;
    
    @OneToMany(mappedBy = "seat")
    private Set<ShowtimeSeat> showtimeSeats = new HashSet<>();
    
    public enum SeatType {
        STANDARD,
        VIP,
        COUPLE,
        WHEELCHAIR_ACCESSIBLE,
        BALCONY
    }
}
