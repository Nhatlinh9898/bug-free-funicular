package com.ecommerce.model.restaurant;

import com.ecommerce.model.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashSet;
import java.util.Set;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "restaurants")
public class Restaurant extends BaseEntity {
    @Column(nullable = false)
    private String name;
    
    private String description;
    
    @Column(nullable = false)
    private String address;
    
    private String phoneNumber;
    private String email;
    private String website;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CuisineType cuisineType;
    
    private String openingHours;
    private Double averageRating = 0.0;
    private Integer reviewCount = 0;
    
    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<MenuItem> menuItems = new HashSet<>();
    
    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL)
    private Set<Table> tables = new HashSet<>();
    
    @OneToMany(mappedBy = "restaurant")
    private Set<Reservation> reservations = new HashSet<>();
    
    public enum CuisineType {
        VIETNAMESE,
        CHINESE,
        JAPANESE,
        KOREAN,
        ITALIAN,
        FRENCH,
        MEXICAN,
        THAI,
        INDIAN,
        AMERICAN,
        FAST_FOOD,
        VEGETARIAN,
        VEGAN,
        SEAFOOD,
        STEAKHOUSE,
        BUFFET,
        CAFE,
        DESSERT,
        FUSION,
        OTHER
    }
}
