package com.ecommerce.repository;

import com.ecommerce.model.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, String> {
    
    Optional<Cart> findByUserId(String userId);
    
    @Query("SELECT c FROM Cart c WHERE c.checkedOut = false")
    List<Cart> findActiveCarts();
    
    @Query("SELECT c FROM Cart c WHERE c.total > :amount")
    List<Cart> findHighValueCarts(@Param("amount") double amount);
    
    @Query("SELECT c FROM Cart c WHERE c.recommendedItems.size > 0")
    List<Cart> findCartsWithRecommendations();
    
    @Query("SELECT c FROM Cart c WHERE c.userId IN :userIds")
    List<Cart> findCartsByUsers(@Param("userIds") List<String> userIds);
    
    @Query("SELECT c FROM Cart c WHERE c.items.size > 0 ORDER BY c.lastUpdated DESC")
    List<Cart> findRecentCarts();
    
    @Query("SELECT c FROM Cart c WHERE c.blockchainId IS NOT NULL")
    List<Cart> findBlockchainCarts();
    
    @Query("SELECT c FROM Cart c WHERE c.total > 0 AND c.checkedOut = false")
    List<Cart> findAbandonedCarts();
}
