package com.ecommerce.service.store;

import com.ecommerce.model.store.Store;
import com.ecommerce.model.store.StoreType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface StoreService {
    
    Store createStore(Store store, Long ownerId);
    
    Store updateStore(Long storeId, Store store, Long ownerId);
    
    void deleteStore(Long storeId, Long ownerId);
    
    Store getStoreById(Long storeId);
    
    Store getStoreByOwnerId(Long ownerId);
    
    Page<Store> getAllStores(Pageable pageable);
    
    Page<Store> getStoresByType(StoreType storeType, Pageable pageable);
    
    Page<Store> searchStores(String query, StoreType storeType, Double latitude, Double longitude, Double radius, Pageable pageable);
    
    List<Store> findNearbyStores(StoreType storeType, Double latitude, Double longitude, Double radius);
    
    Page<Store> getStoresByOwner(Long ownerId, Boolean isActive, Pageable pageable);
    
    Store activateStore(Long storeId, Long ownerId);
    
    Store deactivateStore(Long storeId, Long ownerId);
    
    Store featureStore(Long storeId, boolean featured);
    
    boolean isStoreOwner(Long storeId, Long userId);
    
    List<StoreType> getActiveStoreTypes();
    
    Store updateStoreStatus(Long storeId, boolean active, Long ownerId);
    
    Store updateStoreOpeningHours(Long storeId, String openingTime, String closingTime, List<String> holidays, Long ownerId);
    
    Store updateStorePaymentMethods(Long storeId, List<String> paymentMethods, Long ownerId);
    
    Store updateStoreImages(Long storeId, String logoUrl, String bannerUrl, List<String> galleryImages, Long ownerId);
    
    Store updateStoreDeliverySettings(
            Long storeId,
            Boolean hasDelivery,
            Boolean hasTakeaway,
            Boolean hasDineIn,
            Integer deliveryTime,
            Double deliveryFee,
            Double minOrderAmount,
            Long ownerId
    );
    
    Store addStoreTag(Long storeId, String tag, Long ownerId);
    
    Store removeStoreTag(Long storeId, String tag, Long ownerId);
}
