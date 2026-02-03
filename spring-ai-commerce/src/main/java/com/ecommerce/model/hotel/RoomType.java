package com.ecommerce.model.hotel;

import com.ecommerce.model.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "room_types")
public class RoomType extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hotel_id", nullable = false)
    private Hotel hotel;
    
    @Column(nullable = false)
    private String name;
    
    private String description;
    
    @Column(nullable = false)
    private Integer maxOccupancy;
    
    @Column(nullable = false)
    private Integer sizeSqm;
    
    @Column(nullable = false)
    private BigDecimal basePricePerNight;
    
    @ElementCollection
    @CollectionTable(name = "room_type_amenities", joinColumns = @JoinColumn(name = "room_type_id"))
    @Column(name = "amenity")
    private Set<String> amenities = new HashSet<>();
    
    private String imageUrls; // Comma-separated URLs
    
    @OneToMany(mappedBy = "roomType", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Room> rooms = new HashSet<>();
    
    @OneToMany(mappedBy = "roomType")
    private Set<RoomRate> rates = new HashSet<>();
    
    private Integer totalRooms;
    private Integer availableRooms;
}
