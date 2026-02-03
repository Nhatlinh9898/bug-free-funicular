package com.ecommerce.repository.store;

import com.ecommerce.model.store.Store;
import com.ecommerce.model.store.StoreType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StoreRepository extends JpaRepository<Store, Long> {
    
    Page<Store> findByStoreType(StoreType storeType, Pageable pageable);
    
    Page<Store> findByNameContainingIgnoreCase(String name, Pageable pageable);
    
    @Query("SELECT s FROM Store s WHERE " +
           "(:name IS NULL OR LOWER(s.name) LIKE LOWER(concat('%', :name, '%'))) AND " +
           "(:storeType IS NULL OR s.storeType = :storeType) AND " +
           "(s.isActive = true) AND " +
           "(s.latitude BETWEEN :minLat AND :maxLat) AND " +
           "(s.longitude BETWEEN :minLng AND :maxLng)")
    Page<Store> searchStores(
            @Param("name") String name,
            @Param("storeType") StoreType storeType,
            @Param("minLat") double minLat,
            @Param("maxLat") double maxLat,
            @Param("minLng") double minLng,
            @Param("maxLng") double maxLng,
            Pageable pageable
    );
    
    @Query("SELECT s FROM Store s WHERE " +
           "(s.storeType = :storeType) AND " +
           "(s.isActive = true) AND " +
           "(s.latitude BETWEEN :minLat AND :maxLat) AND " +
           "(s.longitude BETWEEN :minLng AND :maxLng)")
    List<Store> findNearbyStores(
            @Param("storeType") StoreType storeType,
            @Param("minLat") double minLat,
            @Param("maxLat") double maxLat,
            @Param("minLng") double minLng,
            @Param("maxLng") double maxLng
    );
    
    @Query("SELECT s FROM Store s WHERE " +
           "(s.owner.id = :ownerId) AND " +
           "(:isActive IS NULL OR s.isActive = :isActive)")
    Page<Store> findByOwnerId(
            @Param("ownerId") Long ownerId,
            @Param("isActive") Boolean isActive,
            Pageable pageable
    );
    
    boolean existsByIdAndOwnerId(Long storeId, Long ownerId);
    
    @Query("SELECT DISTINCT s.storeType FROM Store s WHERE s.isActive = true")
    List<StoreType> findActiveStoreTypes();
}
