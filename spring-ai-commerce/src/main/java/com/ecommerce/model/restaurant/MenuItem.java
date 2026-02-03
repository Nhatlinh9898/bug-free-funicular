package com.ecommerce.model.restaurant;

import com.ecommerce.model.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "menu_items")
public class MenuItem extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;
    
    @Column(nullable = false)
    private String name;
    
    private String description;
    
    @Column(nullable = false)
    private BigDecimal price;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;
    
    private String imageUrl;
    private boolean isVegetarian = false;
    private boolean isVegan = false;
    private boolean isSpicy = false;
    private boolean isAvailable = true;
    
    public enum Category {
        APPETIZER,
        MAIN_COURSE,
        SIDE_DISH,
        DESSERT,
        BEVERAGE,
        ALCOHOLIC_DRINK,
        SALAD,
        SOUP,
        PASTA,
        PIZZA,
        BURGER,
        SANDWICH,
        RICE_DISH,
        NOODLE,
        SEAFOOD,
        MEAT_DISH,
        VEGETABLE_DISH,
        KIDS_MENU,
        CHEFS_SPECIAL,
        SEASONAL_SPECIAL
    }
}
