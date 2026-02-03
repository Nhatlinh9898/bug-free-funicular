package com.ecommerce.model.movie;

import com.ecommerce.model.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "showtime_seats")
public class ShowtimeSeat extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "showtime_id", nullable = false)
    private MovieShowtime showtime;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatStatus status = SeatStatus.AVAILABLE;
    
    @OneToOne(mappedBy = "seat")
    private MovieTicket ticket;
    
    public enum SeatStatus {
        AVAILABLE,
        RESERVED,
        OCCUPIED,
        OUT_OF_ORDER
    }
}
