package com.ecommerce.model.movie;

import com.ecommerce.model.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "movie_showtimes")
public class MovieShowtime extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "theater_id", nullable = false)
    private MovieTheater theater;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private ScreeningRoom room;
    
    @Column(nullable = false)
    private LocalDateTime startTime;
    
    @Column(nullable = false)
    private LocalDateTime endTime;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShowtimeType showtimeType = ShowtimeType.STANDARD;
    
    @Column(nullable = false)
    private Double price;
    
    @OneToMany(mappedBy = "showtime", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ShowtimeSeat> seats = new HashSet<>();
    
    @OneToMany(mappedBy = "showtime")
    private Set<MovieTicket> tickets = new HashSet<>();
    
    private boolean isActive = true;
    
    public enum ShowtimeType {
        STANDARD,
        _3D,
        IMAX,
        DOLBY_ATMOS,
        _4DX,
        SCREEN_X,
        EARLY_BIRD,
        MIDNIGHT
    }
}
