package com.ecommerce.repository.store;

import com.ecommerce.model.store.ProductCategory;
import com.ecommerce.model.store.StoreType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Long> {
    
    List<ProductCategory> findByParentIsNull();
    
    List<ProductCategory> findByParentId(Long parentId);
    
    List<ProductCategory> findByStoreType(StoreType storeType);
    
    List<ProductCategory> findByStoreTypeAndParentIsNull(StoreType storeType);
    
    @Query("SELECT c FROM ProductCategory c WHERE " +
           "c.storeType = :storeType AND " +
           "(c.parent IS NULL OR c.parent.id = :parentId) AND " +
           "c.isActive = true")
    List<ProductCategory> findActiveCategoriesByStoreTypeAndParent(
            @Param("storeType") StoreType storeType,
            @Param("parentId") Long parentId
    );
    
    @Query("SELECT c FROM ProductCategory c WHERE " +
           "c.storeType = :storeType AND " +
           "LOWER(c.name) LIKE LOWER(concat('%', :query, '%')) AND " +
           "c.isActive = true")
    List<ProductCategory> searchActiveCategories(
            @Param("storeType") StoreType storeType,
            @Param("query") String query
    );
    
    @Query("SELECT c FROM ProductCategory c JOIN c.products p WHERE " +
           "p.store.id = :storeId AND " +
           "c.isActive = true")
    List<ProductCategory> findActiveCategoriesByStoreId(@Param("storeId") Long storeId);
    
    @Query("SELECT c FROM ProductCategory c WHERE " +
           "c.storeType = :storeType AND " +
           "c.isActive = true")
    List<ProductCategory> findActiveCategoriesByStoreType(@Param("storeType") StoreType storeType);
    
    @Query("SELECT c FROM ProductCategory c WHERE " +
           "c.storeType = :storeType AND " +
           "c.parent IS NULL AND " +
           "c.isActive = true")
    List<ProductCategory> findActiveRootCategoriesByStoreType(@Param("storeType") StoreType storeType);
    
    @Query("SELECT c FROM ProductCategory c WHERE " +
           "c.storeType = :storeType AND " +
           "c.parent.id = :parentId AND " +
           "c.isActive = true")
    List<ProductCategory> findActiveSubcategoriesByParentId(
            @Param("storeType") StoreType storeType,
            @Param("parentId") Long parentId
    );
    
    boolean existsByNameAndStoreType(String name, StoreType storeType);
    
    boolean existsByNameAndStoreTypeAndIdNot(String name, StoreType storeType, Long id);
    
    @Query("SELECT COUNT(c) > 0 FROM ProductCategory c JOIN c.products p WHERE c.id = :categoryId AND p.store.id = :storeId")
    boolean isCategoryInUseByStore(@Param("categoryId") Long categoryId, @Param("storeId") Long storeId);
}
