package com.ecommerce.service.store.impl;

import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.exception.UnauthorizedAccessException;
import com.ecommerce.model.store.Store;
import com.ecommerce.model.store.StoreType;
import com.ecommerce.model.store.PaymentMethod;
import com.ecommerce.model.user.User;
import com.ecommerce.repository.store.StoreRepository;
import com.ecommerce.repository.user.UserRepository;
import com.ecommerce.service.store.StoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class StoreServiceImpl implements StoreService {
    
    private final StoreRepository storeRepository;
    private final UserRepository userRepository;
    
    private static final double EARTH_RADIUS_KM = 6371.0;
    
    @Override
    @Transactional
    public Store createStore(Store store, Long ownerId) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + ownerId));
        
        store.setOwner(owner);
        store.setActive(false);
        store.setFeatured(false);
        
        // Set default values if not provided
        if (store.getDeliveryFee() == null) store.setDeliveryFee(0.0);
        if (store.getMinOrderAmount() == null) store.setMinOrderAmount(0.0);
        if (store.getDeliveryTime() == null) store.setDeliveryTime(30);
        
        return storeRepository.save(store);
    }
    
    @Override
    @Transactional
    public Store updateStore(Long storeId, Store store, Long ownerId) {
        Store existingStore = getStoreAndValidateOwnership(storeId, ownerId);
        
        // Update only allowed fields
        existingStore.setName(store.getName());
        existingStore.setDescription(store.getDescription());
        existingStore.setAddress(store.getAddress());
        existingStore.setPhoneNumber(store.getPhoneNumber());
        existingStore.setEmail(store.getEmail());
        existingStore.setWebsite(store.getWebsite());
        existingStore.setLatitude(store.getLatitude());
        existingStore.setLongitude(store.getLongitude());
        
        return storeRepository.save(existingStore);
    }
    
    @Override
    @Transactional
    public void deleteStore(Long storeId, Long ownerId) {
        Store store = getStoreAndValidateOwnership(storeId, ownerId);
        // Soft delete or hard delete based on requirements
        storeRepository.delete(store);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Store getStoreById(Long storeId) {
        return storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found with id: " + storeId));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Store getStoreByOwnerId(Long ownerId) {
        return storeRepository.findByOwnerId(ownerId, null, Pageable.unpaged())
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("No store found for owner with id: " + ownerId));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Store> getAllStores(Pageable pageable) {
        return storeRepository.findAll(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Store> getStoresByType(StoreType storeType, Pageable pageable) {
        return storeRepository.findByStoreType(storeType, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Store> searchStores(String query, StoreType storeType, Double latitude, 
                                  Double longitude, Double radius, Pageable pageable) {
        if (latitude != null && longitude != null && radius != null) {
            // Calculate bounding box for faster querying
            double[] bbox = calculateBoundingBox(latitude, longitude, radius);
            return storeRepository.searchStores(
                    query, 
                    storeType, 
                    bbox[0], bbox[1], bbox[2], bbox[3], 
                    pageable
            );
        } else {
            // Search without location filtering
            return storeRepository.findByNameContainingIgnoreCase(query, pageable);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Store> findNearbyStores(StoreType storeType, Double latitude, Double longitude, Double radius) {
        double[] bbox = calculateBoundingBox(latitude, longitude, radius);
        return storeRepository.findNearbyStores(
                storeType, 
                bbox[0], bbox[1], bbox[2], bbox[3]
        );
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Store> getStoresByOwner(Long ownerId, Boolean isActive, Pageable pageable) {
        return storeRepository.findByOwnerId(ownerId, isActive, pageable);
    }
    
    @Override
    @Transactional
    public Store activateStore(Long storeId, Long ownerId) {
        Store store = getStoreAndValidateOwnership(storeId, ownerId);
        store.setActive(true);
        return storeRepository.save(store);
    }
    
    @Override
    @Transactional
    public Store deactivateStore(Long storeId, Long ownerId) {
        Store store = getStoreAndValidateOwnership(storeId, ownerId);
        store.setActive(false);
        return storeRepository.save(store);
    }
    
    @Override
    @Transactional
    public Store featureStore(Long storeId, boolean featured) {
        Store store = getStoreById(storeId);
        store.setFeatured(featured);
        return storeRepository.save(store);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isStoreOwner(Long storeId, Long userId) {
        return storeRepository.existsByIdAndOwnerId(storeId, userId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<StoreType> getActiveStoreTypes() {
        return storeRepository.findActiveStoreTypes();
    }
    
    @Override
    @Transactional
    public Store updateStoreStatus(Long storeId, boolean active, Long ownerId) {
        Store store = getStoreAndValidateOwnership(storeId, ownerId);
        store.setActive(active);
        return storeRepository.save(store);
    }
    
    @Override
    @Transactional
    public Store updateStoreOpeningHours(Long storeId, String openingTime, String closingTime, 
                                       List<String> holidays, Long ownerId) {
        Store store = getStoreAndValidateOwnership(storeId, ownerId);
        
        if (openingTime != null) {
            store.setOpeningTime(LocalTime.parse(openingTime));
        }
        
        if (closingTime != null) {
            store.setClosingTime(LocalTime.parse(closingTime));
        }
        
        if (holidays != null) {
            store.getHolidays().clear();
            store.getHolidays().addAll(holidays);
        }
        
        return storeRepository.save(store);
    }
    
    @Override
    @Transactional
    public Store updateStorePaymentMethods(Long storeId, List<String> paymentMethods, Long ownerId) {
        Store store = getStoreAndValidateOwnership(storeId, ownerId);
        
        if (paymentMethods != null) {
            store.getPaymentMethods().clear();
            paymentMethods.stream()
                    .map(PaymentMethod::valueOf)
                    .forEach(store.getPaymentMethods()::add);
        }
        
        return storeRepository.save(store);
    }
    
    @Override
    @Transactional
    public Store updateStoreImages(Long storeId, String logoUrl, String bannerUrl, 
                                 List<String> galleryImages, Long ownerId) {
        Store store = getStoreAndValidateOwnership(storeId, ownerId);
        
        if (logoUrl != null) {
            store.setLogoUrl(logoUrl);
        }
        
        if (bannerUrl != null) {
            store.setBannerUrl(bannerUrl);
        }
        
        if (galleryImages != null) {
            store.getImageUrls().clear();
            store.getImageUrls().addAll(galleryImages);
        }
        
        return storeRepository.save(store);
    }
    
    @Override
    @Transactional
    public Store updateStoreDeliverySettings(Long storeId, Boolean hasDelivery, Boolean hasTakeaway, 
                                           Boolean hasDineIn, Integer deliveryTime, Double deliveryFee,
                                           Double minOrderAmount, Long ownerId) {
        Store store = getStoreAndValidateOwnership(storeId, ownerId);
        
        if (hasDelivery != null) store.setHasDelivery(hasDelivery);
        if (hasTakeaway != null) store.setHasTakeaway(hasTakeaway);
        if (hasDineIn != null) store.setHasDineIn(hasDineIn);
        if (deliveryTime != null) store.setDeliveryTime(deliveryTime);
        if (deliveryFee != null) store.setDeliveryFee(deliveryFee);
        if (minOrderAmount != null) store.setMinOrderAmount(minOrderAmount);
        
        return storeRepository.save(store);
    }
    
    @Override
    @Transactional
    public Store addStoreTag(Long storeId, String tag, Long ownerId) {
        Store store = getStoreAndValidateOwnership(storeId, ownerId);
        store.getTags().add(tag);
        return storeRepository.save(store);
    }
    
    @Override
    @Transactional
    public Store removeStoreTag(Long storeId, String tag, Long ownerId) {
        Store store = getStoreAndValidateOwnership(storeId, ownerId);
        store.getTags().remove(tag);
        return storeRepository.save(store);
    }
    
    // Helper methods
    private Store getStoreAndValidateOwnership(Long storeId, Long ownerId) {
        Store store = getStoreById(storeId);
        if (!isStoreOwner(storeId, ownerId)) {
            throw new UnauthorizedAccessException("You are not authorized to modify this store");
        }
        return store;
    }
    
    private double[] calculateBoundingBox(double latitude, double longitude, double radiusKm) {
        // Convert radius from kilometers to radians
        double radiusRad = radiusKm / EARTH_RADIUS_KM;
        
        // Convert latitude and longitude to radians
        double latRad = Math.toRadians(latitude);
        double lonRad = Math.toRadians(longitude);
        
        // Calculate latitude bounds
        double minLat = latRad - radiusRad;
        double maxLat = latRad + radiusRad;
        
        // Calculate longitude bounds (considering the poles)
        double deltaLon = Math.asin(Math.sin(radiusRad) / Math.cos(latRad));
        double minLon = lonRad - deltaLon;
        double maxLon = lonRad + deltaLon;
        
        // Convert back to degrees
        return new double[]{
            Math.toDegrees(minLat),
            Math.toDegrees(maxLat),
            Math.toDegrees(minLon),
            Math.toDegrees(maxLon)
        };
    }
}
