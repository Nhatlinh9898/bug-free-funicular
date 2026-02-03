package com.ecommerce.repository.restaurant;

import com.ecommerce.model.restaurant.MenuItem;
import com.ecommerce.model.restaurant.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    List<MenuItem> findByRestaurantId(Long restaurantId);
    List<MenuItem> findByRestaurantIdAndCategory(Long restaurantId, MenuItem.Category category);
    
    @Query("SELECT mi FROM MenuItem mi WHERE mi.restaurant.id = :restaurantId AND mi.isAvailable = true")
    List<MenuItem> findAvailableByRestaurantId(@Param("restaurantId") Long restaurantId);
    
    @Query("SELECT mi FROM MenuItem mi WHERE mi.restaurant.id = :restaurantId AND LOWER(mi.name) LIKE LOWER(concat('%', :query, '%'))")
    List<MenuItem> searchInRestaurant(
            @Param("restaurantId") Long restaurantId,
            @Param("query") String query
    );
    
    @Query("SELECT mi FROM MenuItem mi WHERE " +
           "mi.restaurant.id = :restaurantId AND " +
           "(:category IS NULL OR mi.category = :category) AND " +
           "(:minPrice IS NULL OR mi.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR mi.price <= :maxPrice) AND " +
           "(:isVegetarian IS NULL OR mi.isVegetarian = :isVegetarian) AND " +
           "(:isVegan IS NULL OR mi.isVegan = :isVegan) AND " +
           "(:isSpicy IS NULL OR mi.isSpicy = :isSpicy)")
    List<MenuItem> filterMenuItems(
            @Param("restaurantId") Long restaurantId,
            @Param("category") MenuItem.Category category,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            @Param("isVegetarian") Boolean isVegetarian,
            @Param("isVegan") Boolean isVegan,
            @Param("isSpicy") Boolean isSpicy
    );
}
