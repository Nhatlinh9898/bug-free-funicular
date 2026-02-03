package com.ecommerce.model.store;

import com.ecommerce.model.common.BaseEntity;
import com.ecommerce.model.user.User;
import lombok.*;

import javax.persistence.*;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "stores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Store extends BaseEntity {
    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StoreType storeType;

    @Column(nullable = false)
    private String address;

    private String phoneNumber;
    private String email;
    private String website;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Column(name = "opening_time")
    private LocalTime openingTime;

    @Column(name = "closing_time")
    private LocalTime closingTime;

    private String logoUrl;
    private String bannerUrl;
    private Float rating;
    private Integer reviewCount;
    private Boolean isActive;
    private Boolean isFeatured;
    private Boolean hasDelivery;
    private Boolean hasTakeaway;
    private Boolean hasDineIn;
    private Integer deliveryTime; // in minutes
    private Double deliveryFee;
    private Double minOrderAmount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    @ElementCollection
    @CollectionTable(name = "store_tags", joinColumns = @JoinColumn(name = "store_id"))
    @Column(name = "tag")
    private Set<String> tags = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "store_payment_methods", joinColumns = @JoinColumn(name = "store_id"))
    @Enumerated(EnumType.STRING)
    private Set<PaymentMethod> paymentMethods = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "store_images", joinColumns = @JoinColumn(name = "store_id"))
    @Column(name = "image_url")
    private Set<String> imageUrls = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "store_holidays", joinColumns = @JoinColumn(name = "store_id"))
    @Column(name = "holiday_date")
    private Set<String> holidays = new HashSet<>();
}
