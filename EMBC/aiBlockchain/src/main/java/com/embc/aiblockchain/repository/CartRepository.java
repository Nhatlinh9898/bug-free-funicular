package com.embc.aiblockchain.repository;

import com.embc.aiblockchain.model.Cart;
import com.embc.aiblockchain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {
    
    /**
     * Find a cart by user ID
     */
    @Query("SELECT c FROM Cart c LEFT JOIN FETCH c.items WHERE c.user.id = :userId")
    Optional<Cart> findByUserId(@Param("userId") Long userId);
    
    /**
     * Find a cart by user ID with cart items and products
     */
    @Query("SELECT DISTINCT c FROM Cart c " +
           "LEFT JOIN FETCH c.items ci " +
           "LEFT JOIN FETCH ci.product " +
           "WHERE c.user.id = :userId")
    Optional<Cart> findByUserIdWithItemsAndProducts(@Param("userId") Long userId);
    
    /**
     * Check if a cart exists for the given user
     */
    boolean existsByUser(User user);
    
    /**
     * Find a cart by user
     */
    Optional<Cart> findByUser(User user);
    
    /**
     * Delete a cart by user ID
     */
    void deleteByUserId(Long userId);
}
