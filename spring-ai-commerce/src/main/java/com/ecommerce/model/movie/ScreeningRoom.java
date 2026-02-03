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
@Table(name = "screening_rooms")
public class ScreeningRoom extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "theater_id", nullable = false)
    private MovieTheater theater;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private Integer capacity;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoomType roomType;
    
    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Seat> seats = new HashSet<>();
    
    @OneToMany(mappedBy = "room")
    private Set<MovieShowtime> showtimes = new HashSet<>();
    
    private boolean has3DCapability = false;
    private boolean hasDolbyAtmos = false;
    private boolean hasWheelchairAccess = true;
    
    public enum RoomType {
        STANDARD,
        IMAX,
        VIP,
        DOLBY_CINEMA,
        SCREEN_X,
        _4DX
    }
}
