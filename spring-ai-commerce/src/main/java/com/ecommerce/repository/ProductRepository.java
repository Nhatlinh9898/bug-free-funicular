package com.ecommerce.repository;

import com.ecommerce.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, String> {
    
    Optional<Product> findBySku(String sku);
    
    List<Product> findByCategory(String category);
    
    List<Product> findByBrand(String brand);
    
    @Query("SELECT p FROM Product p WHERE p.name LIKE %:query% OR p.description LIKE %:query% OR p.tags IN :tags")
    Page<Product> searchProducts(@Param("query") String query, @Param("tags") List<String> tags, Pageable pageable);
    
    @Query("SELECT p FROM Product p WHERE p.stock > 0 ORDER BY p.demandScore DESC")
    List<Product> findHighDemandProducts();
    
    @Query("SELECT p FROM Product p WHERE p.averageRating > :rating ORDER BY p.ratingCount DESC")
    List<Product> findHighRatedProducts(@Param("rating") double rating);
    
    @Query("SELECT p FROM Product p WHERE p.blockchainId IS NOT NULL")
    List<Product> findBlockchainProducts();
    
    @Query("SELECT p FROM Product p WHERE p.stock <= p.alertThreshold")
    List<Product> findLowStockProducts();
    
    @Query("SELECT p FROM Product p WHERE p.salesHistory.size > 0 ORDER BY p.conversionRate DESC")
    List<Product> findBestSellingProducts();
    
    @Query("SELECT p FROM Product p WHERE p.relatedProducts.size > 0")
    List<Product> findRelatedProducts(String productId);
}
