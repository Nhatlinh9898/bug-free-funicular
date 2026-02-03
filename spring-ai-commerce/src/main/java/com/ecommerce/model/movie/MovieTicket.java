package com.ecommerce.model.movie;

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
@Table(name = "movie_tickets")
public class MovieTicket extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "showtime_id", nullable = false)
    private MovieShowtime showtime;
    
    @OneToOne
    @JoinColumn(name = "seat_id", nullable = false)
    private ShowtimeSeat seat;
    
    @Column(nullable = false, unique = true)
    private String ticketNumber;
    
    @Column(nullable = false)
    private BigDecimal price;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketType ticketType = TicketType.STANDARD;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketStatus status = TicketStatus.PENDING;
    
    private LocalDateTime bookingTime = LocalDateTime.now();
    private String qrCodeUrl;
    private String barcodeNumber;
    
    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Payment> payments = new HashSet<>();
    
    public enum TicketType {
        ADULT,
        CHILD,
        SENIOR,
        STUDENT,
        VIP,
        COUPLE
    }
    
    public enum TicketStatus {
        PENDING,
        CONFIRMED,
        USED,
        CANCELLED,
        REFUNDED,
        EXPIRED
    }
}
