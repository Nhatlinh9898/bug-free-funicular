package com.ecommerce.service.restaurant;

import com.ecommerce.model.restaurant.MenuItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface MenuItemService {
    List<MenuItem> findAllByRestaurantId(Long restaurantId);
    Page<MenuItem> findAllByRestaurantId(Long restaurantId, Pageable pageable);
    List<MenuItem> findAvailableByRestaurantId(Long restaurantId);
    List<MenuItem> findByRestaurantIdAndCategory(Long restaurantId, MenuItem.Category category);
    List<MenuItem> searchInRestaurant(Long restaurantId, String query);
    List<MenuItem> filterMenuItems(Long restaurantId, MenuItem.Category category, 
                                  Double minPrice, Double maxPrice, 
                                  Boolean isVegetarian, Boolean isVegan, Boolean isSpicy);
    Optional<MenuItem> findById(Long id);
    MenuItem save(MenuItem menuItem);
    MenuItem update(MenuItem menuItem);
    void deleteById(Long id);
    boolean existsById(Long id);
    void updateAvailability(Long id, boolean isAvailable);
    void updateStock(Long id, int quantity);
}
