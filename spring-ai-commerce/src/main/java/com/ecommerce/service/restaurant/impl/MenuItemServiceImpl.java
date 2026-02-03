package com.ecommerce.service.restaurant.impl;

import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.restaurant.MenuItem;
import com.ecommerce.repository.restaurant.MenuItemRepository;
import com.ecommerce.service.restaurant.MenuItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MenuItemServiceImpl implements MenuItemService {

    private final MenuItemRepository menuItemRepository;

    @Autowired
    public MenuItemServiceImpl(MenuItemRepository menuItemRepository) {
        this.menuItemRepository = menuItemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuItem> findAllByRestaurantId(Long restaurantId) {
        return menuItemRepository.findByRestaurantId(restaurantId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MenuItem> findAllByRestaurantId(Long restaurantId, Pageable pageable) {
        return menuItemRepository.findByRestaurantId(restaurantId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuItem> findAvailableByRestaurantId(Long restaurantId) {
        return menuItemRepository.findAvailableByRestaurantId(restaurantId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuItem> findByRestaurantIdAndCategory(Long restaurantId, MenuItem.Category category) {
        return menuItemRepository.findByRestaurantIdAndCategory(restaurantId, category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuItem> searchInRestaurant(Long restaurantId, String query) {
        return menuItemRepository.searchInRestaurant(restaurantId, query);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuItem> filterMenuItems(Long restaurantId, MenuItem.Category category, 
                                        Double minPrice, Double maxPrice, 
                                        Boolean isVegetarian, Boolean isVegan, Boolean isSpicy) {
        return menuItemRepository.filterMenuItems(
            restaurantId, category, minPrice, maxPrice, 
            isVegetarian, isVegan, isSpicy
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MenuItem> findById(Long id) {
        return menuItemRepository.findById(id);
    }

    @Override
    @Transactional
    public MenuItem save(MenuItem menuItem) {
        return menuItemRepository.save(menuItem);
    }

    @Override
    @Transactional
    public MenuItem update(MenuItem menuItem) {
        if (!menuItemRepository.existsById(menuItem.getId())) {
            throw new ResourceNotFoundException("Menu item not found with id: " + menuItem.getId());
        }
        return menuItemRepository.save(menuItem);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!menuItemRepository.existsById(id)) {
            throw new ResourceNotFoundException("Menu item not found with id: " + id);
        }
        menuItemRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return menuItemRepository.existsById(id);
    }

    @Override
    @Transactional
    public void updateAvailability(Long id, boolean isAvailable) {
        MenuItem menuItem = menuItemRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + id));
        menuItem.setAvailable(isAvailable);
        menuItemRepository.save(menuItem);
    }

    @Override
    @Transactional
    public void updateStock(Long id, int quantity) {
        MenuItem menuItem = menuItemRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + id));
        if (menuItem.getStock() != null) {
            int newStock = menuItem.getStock() + quantity;
            if (newStock < 0) {
                throw new IllegalStateException("Insufficient stock for menu item: " + id);
            }
            menuItem.setStock(newStock);
            menuItemRepository.save(menuItem);
        }
    }
}
