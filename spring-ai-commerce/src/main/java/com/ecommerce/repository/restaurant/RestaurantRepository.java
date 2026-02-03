package com.ecommerce.repository.restaurant;

import com.ecommerce.model.restaurant.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    List<Restaurant> findByNameContainingIgnoreCase(String name);
    
    @Query("SELECT r FROM Restaurant r WHERE LOWER(r.cuisineType) = LOWER(:cuisineType)")
    List<Restaurant> findByCuisineType(@Param("cuisineType") String cuisineType);
    
    @Query("SELECT r FROM Restaurant r WHERE r.averageRating >= :minRating")
    List<Restaurant> findByMinimumRating(@Param("minRating") double minRating);
    
    @Query("SELECT DISTINCT r FROM Restaurant r JOIN r.menuItems mi WHERE LOWER(mi.name) LIKE LOWER(concat('%', :itemName, '%'))")
    List<Restaurant> findByMenuItemNameContaining(@Param("itemName") String itemName);
    
    @Query("SELECT r FROM Restaurant r WHERE r.id IN (SELECT t.restaurant.id FROM Table t WHERE t.status = 'AVAILABLE')")
    List<Restaurant> findWithAvailableTables();
}
