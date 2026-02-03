package com.embc.aiblockchain.repository;

import com.embc.aiblockchain.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    // Find all active products
    Page<Product> findByActiveTrue(Pageable pageable);
    
    // Find products by category
    Page<Product> findByCategoryAndActiveTrue(String category, Pageable pageable);
    
    // Find featured products
    List<Product> findByFeaturedTrueAndActiveTrue(Pageable pageable);
    
    // Search products by name or description
    @Query("SELECT p FROM Product p WHERE " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%'))) " +
           "AND p.active = true")
    Page<Product> search(@Param("query") String query, Pageable pageable);
    
    // Find products in price range
    Page<Product> findByPriceBetweenAndActiveTrue(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);
    
    // Find products by multiple categories
    Page<Product> findByCategoryInAndActiveTrue(List<String> categories, Pageable pageable);
    
    // Find products with discount
    Page<Product> findByDiscountGreaterThanAndActiveTrue(Integer minDiscount, Pageable pageable);
    
    // Find products by brand
    Page<Product> findByBrandAndActiveTrue(String brand, Pageable pageable);
    
    // Find products by SKU
    Optional<Product> findBySku(String sku);
    
    // Check if a product with the given SKU exists
    boolean existsBySku(String sku);
    
    // Find products with low stock (less than or equal to the threshold)
    List<Product> findByStockQuantityLessThanEqualAndActiveTrue(Integer threshold);
    
    // Find products by multiple IDs
    List<Product> findByIdIn(List<Long> ids);
}
