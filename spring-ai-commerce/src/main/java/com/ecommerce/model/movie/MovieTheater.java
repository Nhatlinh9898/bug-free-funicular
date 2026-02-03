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
@Table(name = "movie_theaters")
public class MovieTheater extends BaseEntity {
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private String address;
    
    private String city;
    private String state;
    private String postalCode;
    private String country;
    private String phoneNumber;
    private String email;
    private String website;
    
    @ElementCollection
    @CollectionTable(name = "theater_amenities", joinColumns = @JoinColumn(name = "theater_id"))
    @Column(name = "amenity")
    private Set<String> amenities = new HashSet<>();
    
    @OneToMany(mappedBy = "theater", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ScreeningRoom> screeningRooms = new HashSet<>();
    
    @OneToMany(mappedBy = "theater")
    private Set<MovieShowtime> showtimes = new HashSet<>();
    
    private String openingHours;
    private String imageUrl;
    private Double latitude;
    private Double longitude;
}
