package com.ecommerce.repository.store;

import com.ecommerce.model.store.Product;
import com.ecommerce.model.store.Store;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    
    Page<Product> findByStore(Store store, Pageable pageable);
    
    Page<Product> findByStoreAndIsActive(Store store, boolean isActive, Pageable pageable);
    
    Page<Product> findByStoreAndNameContainingIgnoreCase(Store store, String name, Pageable pageable);
    
    @Query("SELECT p FROM Product p WHERE " +
           "p.store = :store AND " +
           "(p.isActive = true) AND " +
           "(p.price BETWEEN :minPrice AND :maxPrice) AND " +
           "(:categoryId IS NULL OR EXISTS (SELECT 1 FROM p.categories c WHERE c.id = :categoryId))")
    Page<Product> searchProducts(
            @Param("store") Store store,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("categoryId") Long categoryId,
            Pageable pageable
    );
    
    @Query("SELECT p FROM Product p WHERE " +
           "p.store = :store AND " +
           "(p.isActive = true) AND " +
           "(p.price BETWEEN :minPrice AND :maxPrice) AND " +
           "(LOWER(p.name) LIKE LOWER(concat('%', :query, '%')) OR " +
           " LOWER(p.description) LIKE LOWER(concat('%', :query, '%'))) AND " +
           "(:categoryId IS NULL OR EXISTS (SELECT 1 FROM p.categories c WHERE c.id = :categoryId))")
    Page<Product> searchProductsWithQuery(
            @Param("store") Store store,
            @Param("query") String query,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("categoryId") Long categoryId,
            Pageable pageable
    );
    
    @Query("SELECT p FROM Product p WHERE " +
           "p.store.storeType = :storeType AND " +
           "p.isActive = true AND " +
           "p.isFeatured = true")
    Page<Product> findFeaturedProductsByStoreType(
            @Param("storeType") String storeType,
            Pageable pageable
    );
    
    @Query("SELECT p FROM Product p WHERE " +
           "p.store.id = :storeId AND " +
           "p.isActive = true AND " +
           "p.isBestSeller = true")
    List<Product> findBestSellersByStoreId(@Param("storeId") Long storeId, Pageable pageable);
    
    @Query("SELECT p FROM Product p WHERE " +
           "p.store.id = :storeId AND " +
           "p.isActive = true AND " +
           "p.isNewArrival = true")
    List<Product> findNewArrivalsByStoreId(@Param("storeId") Long storeId, Pageable pageable);
    
    @Query("SELECT p FROM Product p WHERE " +
           "p.store.id = :storeId AND " +
           "p.isActive = true AND " +
           "p.isOnSale = true")
    List<Product> findOnSaleProductsByStoreId(@Param("storeId") Long storeId, Pageable pageable);
    
    @Query("SELECT p FROM Product p WHERE " +
           "p.store.id IN :storeIds AND " +
           "p.isActive = true")
    List<Product> findByStoreIds(@Param("storeIds") List<Long> storeIds, Pageable pageable);
    
    @Query("SELECT p FROM Product p WHERE " +
           "p.store.id = :storeId AND " +
           "p.isActive = true AND " +
           "p.stockQuantity > 0")
    List<Product> findInStockProductsByStoreId(@Param("storeId") Long storeId);
    
    @Query("SELECT COUNT(p) FROM Product p WHERE p.store.id = :storeId AND p.isActive = true")
    long countActiveProductsByStoreId(@Param("storeId") Long storeId);
}
