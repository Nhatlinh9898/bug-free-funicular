package com.ecommerce.model.hotel;

import com.ecommerce.model.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashSet;
import java.util.Set;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "hotels")
public class Hotel extends BaseEntity {
    @Column(nullable = false)
    private String name;
    
    private String description;
    
    @Column(nullable = false)
    private String address;
    
    private String city;
    private String country;
    private String postalCode;
    private String phoneNumber;
    private String email;
    private String website;
    private Integer starRating;
    
    @ElementCollection
    @CollectionTable(name = "hotel_amenities", joinColumns = @JoinColumn(name = "hotel_id"))
    @Column(name = "amenity")
    private Set<String> amenities = new HashSet<>();
    
    @OneToMany(mappedBy = "hotel", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<RoomType> roomTypes = new HashSet<>();
    
    @OneToMany(mappedBy = "hotel")
    private Set<HotelReservation> reservations = new HashSet<>();
    
    private String checkInTime;
    private String checkOutTime;
    
    @Column(columnDefinition = "TEXT")
    private String policies;
    
    private String imageUrls; // Comma-separated URLs
    private Double latitude;
    private Double longitude;
}
